package com.zyc.zdh.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.NameValuePair;
import org.apache.http.client.CookieStore;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.*;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.client.IdleConnectionEvictor;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.impl.cookie.BasicClientCookie;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.pool.PoolStats;
import org.apache.http.util.EntityUtils;
import org.slf4j.MDC;

import java.io.IOException;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 优化的HTTP工具类，支持连接池和自动重试机制,日志等
 */
public class HttpUtil {

    // 使用配置类管理参数
    private static final HttpPoolConfig config = HttpPoolConfig.getInstance();

    private static PoolingHttpClientConnectionManager connectionManager;
    private static IdleConnectionEvictor idleConnectionEvictor;
    private static CloseableHttpClient httpClient;
    private CloseableHttpClient httpClientCustom;
    private Map<String, String> cookieCustom = new HashMap<>();
    private Map<String, String> headersCustom = new HashMap<>();

    public static String CONTENT_TYPE="Content-Type";

    /** 响应结果日志开关, 关闭后响应体以"响应日志关闭"占位(敏感接口防泄漏) */
    private boolean enableResultLog = true;
    /** 请求体日志最大长度, 超出截断, 防止大报文刷爆日志 */
    private static final int BODY_LOG_MAX_LENGTH = 20480;

    /**
     * 请求体日志临时存储(ThreadLocal): 调用链入口(postJSON/postForm)将原始参数set进来,
     * postRequest日志块读取(读后即清, 防止线程复用残留), 避免原始参数通过方法签名层层透传,
     * 日志全程不读取entity, 避免流式entity被消耗导致发送空body
     */
    private static final ThreadLocal<String> BODY_LOG_HOLDER = new ThreadLocal<>();

    /**
     * 表单参数转日志字符串(k1=v1&k2=v2形式), 供请求体日志直接使用原始参数
     */
    private static String formToLogString(List<NameValuePair> parametersBody) {
        if (parametersBody == null || parametersBody.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (NameValuePair pair : parametersBody) {
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(pair.getName()).append("=").append(pair.getValue());
        }
        return sb.toString();
    }

    /**
     * 截断超长内容用于日志输出, 防止大报文刷爆日志
     */
    private static String truncateForLog(String content) {
        if (content != null && content.length() > BODY_LOG_MAX_LENGTH) {
            return content.substring(0, BODY_LOG_MAX_LENGTH) + "...(截断, 总长" + content.length() + "字符)";
        }
        return content;
    }

    public HttpUtil() {

    }

    public HttpUtil(boolean enableResultLog) {
        this.enableResultLog = enableResultLog;
    }

    public HttpUtil(Map<String, String> headersCustom, Map<String, String> cookieCustom, boolean enableResultLog) {
        this.headersCustom = headersCustom;
        this.cookieCustom = cookieCustom;
        this.enableResultLog = enableResultLog;
    }

    public HttpUtil(CloseableHttpClient httpClientCustom, Map<String, String> headersCustom, Map<String, String> cookieCustom) {
        this.httpClientCustom = httpClientCustom;
        this.headersCustom = headersCustom;
        this.cookieCustom = cookieCustom;
    }

    public HttpUtil(CloseableHttpClient httpClientCustom, Map<String, String> headersCustom, Map<String, String> cookieCustom, boolean enableResultLog) {
        this.httpClientCustom = httpClientCustom;
        this.headersCustom = headersCustom;
        this.cookieCustom = cookieCustom;
        this.enableResultLog = enableResultLog;
    }

    static {
        initHttpClient();
    }

    /**
     * 初始化连接池和HttpClient
     */
    private static synchronized void initHttpClient() {
        if (connectionManager == null) {
            connectionManager = new PoolingHttpClientConnectionManager();
            // 设置整个连接池最大连接数
            connectionManager.setMaxTotal(config.getMaxTotal());
            // 设置每个路由的最大连接数
            connectionManager.setDefaultMaxPerRoute(config.getMaxPerRoute());

            // 修复:原写法只在初始化时清理一次,空闲/过期连接永不回收,
            // 服务端单方面断开的陈旧连接会被再次租用导致 NoHttpResponseException
            // 改为后台守护线程定期清理过期与超时空闲连接
            idleConnectionEvictor = new IdleConnectionEvictor(connectionManager,
                    config.getEvictIdleTime(), TimeUnit.MILLISECONDS,
                    config.getEvictIdleTime(), TimeUnit.MILLISECONDS);
            idleConnectionEvictor.start();
        }

        if (httpClient == null) {
            // 配置重试策略
            HttpRequestRetryStrategy retryStrategy = new HttpRequestRetryStrategy(
                config.getRetryCount(), config.getRetryInterval());

            httpClient = HttpClients.custom()
                    .setConnectionManager(connectionManager)
                    .setConnectionManagerShared(true)  // 核心修复
                    // 后台定时清理过期与空闲连接, 防止对端已关闭的半开连接被复用导致NoHttpResponseException
                    .evictExpiredConnections()
                    .evictIdleConnections(config.getEvictIdleTime(), TimeUnit.MILLISECONDS)
                    .setRetryHandler(retryStrategy)
                    .setDefaultRequestConfig(RequestConfig.custom()
                            .setConnectTimeout(config.getConnectionTimeout())
                            .setSocketTimeout(config.getSocketTimeout())
                            .setConnectionRequestTimeout(config.getConnectionRequestTimeout()) // 从连接池获取连接的超时时间
                            .build())
                    .build();
        }
    }

    /**
     * 获取连接池统计信息
     */
    public static String getPoolStats() {
        if (connectionManager == null) {
            return "Connection pool not initialized";
        }
        PoolStats stats = connectionManager.getTotalStats();
        // 修复:原实现 Total 位置误用了两次 getAvailable(), Total = Leased + Available
        return String.format("Total: %d, Available: %d, Leased: %d, Pending: %d, Max: %d",
                stats.getLeased() + stats.getAvailable(),
                stats.getAvailable(),
                stats.getLeased(),
                stats.getPending(),
                stats.getMax());
    }

    /**
     * 发送GET请求（支持重试）
     * 默认不重试
     */
    public String getRequest(String path, List<NameValuePair> parametersBody) throws Exception {
        return getRequest(path, parametersBody, null, null);
    }

    /**
     * 发送POST请求（表单形式）
     * 默认不重试
     */
    public String postForm(String path, List<NameValuePair> parametersBody) throws Exception {
        // 兜底:无参表单提交时parametersBody为null
        if (parametersBody == null) {
            parametersBody = new ArrayList<>();
        }
        HttpEntity entity = new UrlEncodedFormEntity(parametersBody, StandardCharsets.UTF_8);
        // 请求体日志:存原始表单参数, postRequest日志块读取, 不消费entity
        BODY_LOG_HOLDER.set(formToLogString(parametersBody));
        try {
            Map<String, String> header = new HashMap<>();
            if(!headersCustom.containsKey(CONTENT_TYPE)){
                header.put(CONTENT_TYPE, "application/x-www-form-urlencoded");
            }
            return postRequest(path, entity, header, null);
        } finally {
            BODY_LOG_HOLDER.remove();
        }
    }

    /**
     * 发送POST请求（表单形式）
     * 默认不重试
     */
    public String postForm(String path, List<NameValuePair> parametersBody, Map<String, String> header,
                           Map<String, String> cookie) throws Exception {
        // 兜底:无参表单提交时parametersBody为null
        if (parametersBody == null) {
            parametersBody = new ArrayList<>();
        }
        HttpEntity entity = new UrlEncodedFormEntity(parametersBody, StandardCharsets.UTF_8);
        // 兜底:调用方传入null header时直接NPE
        if (header == null) {
            header = new HashMap<>();
        }
        if(!header.containsKey(CONTENT_TYPE) && !headersCustom.containsKey(CONTENT_TYPE)){
            header.put(CONTENT_TYPE, "application/x-www-form-urlencoded");
        }
        // 请求体日志:存原始表单参数, postRequest日志块读取, 不消费entity
        BODY_LOG_HOLDER.set(formToLogString(parametersBody));
        try {
            return postRequest(path, entity, header, cookie);
        } finally {
            BODY_LOG_HOLDER.remove();
        }
    }

    /**
     * 发送POST请求（JSON形式）
     * 默认不重试
     */
    public String postJSON(String path, String json) throws Exception {
        StringEntity entity = new StringEntity(json, StandardCharsets.UTF_8);
        // 请求体日志:存原始JSON, postRequest日志块读取, 不消费entity
        BODY_LOG_HOLDER.set(json);
        try {
            Map<String, String> header = new HashMap<>();
            if(!headersCustom.containsKey(CONTENT_TYPE)){
                header.put(CONTENT_TYPE, "application/json");
            }
            return postRequest(path, entity,  header, null);
        } finally {
            BODY_LOG_HOLDER.remove();
        }
    }

    /**
     * 默认不重试
     * @param path
     * @param json
     * @param header
     * @param cookie
     * @return
     * @throws Exception
     */
    public String postJSON(String path, String json, Map<String, String> header,
                                 Map<String, String> cookie) throws Exception {
        StringEntity entity = new StringEntity(json, StandardCharsets.UTF_8);
        // 请求体日志:存原始JSON, postRequest日志块读取, 不消费entity
        BODY_LOG_HOLDER.set(json);
        try {
            if (header == null) {
                header = new HashMap<>();
            }
            if(!header.containsKey(CONTENT_TYPE) && !headersCustom.containsKey(CONTENT_TYPE)){
                header.put(CONTENT_TYPE, "application/json");
            }
            return postRequest(path, entity, header, cookie);
        } finally {
            BODY_LOG_HOLDER.remove();
        }
    }

    /**
     * 默认不重试
     * @param path
     * @param parametersBody
     * @param header
     * @param cookie
     * @return
     * @throws Exception
     */
    public String getRequest(String path, List<NameValuePair> parametersBody, Map<String, String> header,
                             Map<String, String> cookie) throws Exception {
        URIBuilder uriBuilder = new URIBuilder(path);
        // 防御:无参GET调用时parametersBody为null
        if (parametersBody != null) {
            uriBuilder.setParameters(parametersBody);
        }
        String fullUrl = uriBuilder.build().toString();

        long startTime = System.currentTimeMillis();
        try {
            HttpGet get = new HttpGet(fullUrl);

            HttpClientContext context = HttpClientContext.create();
            setCookie(context, cookie);
            setHeader(get, header);

            // 构建请求日志信息
            StringBuilder requestLog = new StringBuilder("HTTP请求 - ")
                    .append("Method: GET, ")
                    .append("URL: ").append(fullUrl);

            // 记录实际设置的请求头
            Header[] allHeaders = get.getAllHeaders();
            Map<String, String> actualHeaders = new HashMap<>();
            for (Header h : allHeaders) {
                actualHeaders.put(h.getName(), h.getValue());
            }

            if (!actualHeaders.isEmpty()) {
                requestLog.append(", Headers: ").append(actualHeaders);
            }

            CookieStore cookieStore = context.getCookieStore();
            if (cookieStore != null && !cookieStore.getCookies().isEmpty()) {
                Map<String, String> actualCookies = new HashMap<>();
                for (org.apache.http.cookie.Cookie c : cookieStore.getCookies()) {
                    actualCookies.put(c.getName(), c.getValue());
                }
                requestLog.append(", Cookies: ").append(actualCookies);
            }

            // 记录请求体内容
            LogUtil.info(HttpUtil.class, requestLog.toString());

            CloseableHttpClient client = httpClient;

            if(httpClientCustom != null){
                client = httpClientCustom;
            }

            // 修复:原实现execute未传context, setCookie设置的cookie对GET请求完全失效
            try (CloseableHttpResponse response = client.execute(get, context)) {
                int code = response.getStatusLine().getStatusCode();
                // 修复:未指定charset时按ISO-8859-1解码, 服务端未声明charset的中文响应会乱码, 显式UTF-8
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

                // 构建响应日志信息(响应体截断, 防止大响应刷爆日志; 敏感接口可关闭响应日志)
                String responseLog = String.format("HTTP响应 - URL: %s, Status: %d, Response: %s",
                        fullUrl, code, enableResultLog ? truncateForLog(responseBody) : "响应日志关闭");

                if (code >= 400) {
                    String errorLog = String.format("HTTP请求失败 - URL: %s, Status: %d, Error: %s",
                            fullUrl, code, responseBody);
                    LogUtil.error(HttpUtil.class, errorLog);
                    throw new RuntimeException("HTTP请求失败，状态码: " + code + "，响应: " + responseBody);
                }
                long endTime = System.currentTimeMillis();
                long duration = endTime - startTime;
                String timedResponseLog = String.format("%s, Time: %dms", responseLog, duration);
                LogUtil.info(HttpUtil.class, timedResponseLog);
                return responseBody;
            }
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            LogUtil.error(HttpUtil.class, "HTTP请求异常 - URL: " + fullUrl + ", Time: " + duration + "ms", e);
            throw e;
        }
    }

    public String postRequest(String path, HttpEntity entity, Map<String, String> header,
                                   Map<String, String> cookie) throws Exception {
        long startTime = System.currentTimeMillis();
        try {
            HttpPost post = new HttpPost(path);
            post.setEntity(entity);
            // 设置请求头
            HttpClientContext context = HttpClientContext.create();
            setCookie(context, cookie);
            setHeader(post, header);

            // 构建请求日志信息
            StringBuilder requestLog = new StringBuilder("HTTP请求 - ")
                    .append("Method: POST, ")
                    .append("URL: ").append(path);

            // 记录实际设置的请求头
            Header[] allHeaders = post.getAllHeaders();
            Map<String, String> actualHeaders = new HashMap<>();
            for (Header h : allHeaders) {
                actualHeaders.put(h.getName(), h.getValue());
            }

            if (!actualHeaders.isEmpty()) {
                requestLog.append(", Headers: ").append(actualHeaders);
            }

            CookieStore cookieStore = context.getCookieStore();
            if (cookieStore != null && !cookieStore.getCookies().isEmpty()) {
                Map<String, String> actualCookies = new HashMap<>();
                for (org.apache.http.cookie.Cookie c : cookieStore.getCookies()) {
                    actualCookies.put(c.getName(), c.getValue());
                }
                requestLog.append(", Cookies: ").append(actualCookies);
            }

            // 记录请求体内容: 读取调用链入口(postJSON/postForm)存入ThreadLocal的原始参数, 读后即清,
            // 全程不读取entity(避免流式entity被消耗导致发送空body, 也避免大JSON双倍内存开销)
            try {
                String bodyLog = BODY_LOG_HOLDER.get();
                BODY_LOG_HOLDER.remove();
                requestLog.append(", Body: ").append(bodyLog != null ? truncateForLog(bodyLog) : "(未记录)");
            } catch (Exception e) {
                LogUtil.error(HttpUtil.class,"无法记录POST请求体内容", e);
            }

            LogUtil.info(HttpUtil.class, requestLog.toString());

            CloseableHttpClient client = httpClient;

            if(httpClientCustom != null){
                client = httpClientCustom;
            }

            try (CloseableHttpResponse response = client.execute(post, context)) {
                int code = response.getStatusLine().getStatusCode();
                // 修复:未指定charset时按ISO-8859-1解码, 显式UTF-8避免中文乱码
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

                // 构建响应日志信息(响应体截断, 防止大响应刷爆日志; 敏感接口可关闭响应日志)
                String responseLog = String.format("HTTP响应 - URL: %s, Status: %d, Response: %s",
                    path, code, enableResultLog ? truncateForLog(responseBody) : "响应日志关闭");

                if (code >= 400) {
                    String errorLog = String.format("HTTP请求失败 - URL: %s, Status: %d, Error: %s",
                        path, code, responseBody);
                    LogUtil.error(HttpUtil.class, errorLog);
                    throw new Exception(responseBody);
                }

                long endTime = System.currentTimeMillis();
                long duration = endTime - startTime;
                String timedResponseLog = String.format("%s, Time: %dms", responseLog, duration);
                LogUtil.info(HttpUtil.class, timedResponseLog);
                return responseBody;
            }
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            LogUtil.error(HttpUtil.class, "HTTP请求异常 - URL: " + path + ", Time: " + duration + "ms", e);
            throw e;
        }
    }

    /**
     * PATCH请求
     */
    public String patchRequest(String path, List<NameValuePair> parametersBody) throws Exception {
        long startTime = System.currentTimeMillis();
        // 兜底:无参PATCH提交时parametersBody为null
        if (parametersBody == null) {
            parametersBody = new ArrayList<>();
        }
        try {
            HttpPatch patch = new HttpPatch(path);
            HttpEntity entity = new UrlEncodedFormEntity(parametersBody, StandardCharsets.UTF_8);
            patch.setEntity(entity);

            // 设置请求头
            HttpClientContext context = HttpClientContext.create();
            setCookie(context, null);
            setHeader(patch, null);

            // 构建请求日志信息
            StringBuilder requestLog = new StringBuilder("HTTP请求 - ")
                    .append("Method: PATCH, ")
                    .append("URL: ").append(path);

            // 记录实际设置的请求头
            Header[] allHeaders = patch.getAllHeaders();
            Map<String, String> actualHeaders = new HashMap<>();
            for (Header h : allHeaders) {
                actualHeaders.put(h.getName(), h.getValue());
            }

            if (!actualHeaders.isEmpty()) {
                requestLog.append(", Headers: ").append(actualHeaders);
            }

            CookieStore cookieStore = context.getCookieStore();
            if (cookieStore != null && !cookieStore.getCookies().isEmpty()) {
                Map<String, String> actualCookies = new HashMap<>();
                for (org.apache.http.cookie.Cookie c : cookieStore.getCookies()) {
                    actualCookies.put(c.getName(), c.getValue());
                }
                requestLog.append(", Cookies: ").append(actualCookies);
            }

            // 记录请求体内容: patch入口无ThreadLocal存参, 兜底直接格式化原始表单参数, 全程不读取entity
            try {
                String bodyLog = BODY_LOG_HOLDER.get();
                BODY_LOG_HOLDER.remove();
                if (bodyLog == null) {
                    bodyLog = formToLogString(parametersBody);
                }
                requestLog.append(", Body: ").append(truncateForLog(bodyLog));
            } catch (Exception e) {
                LogUtil.error(HttpUtil.class,"无法记录PATCH请求体内容", e);
            }

            LogUtil.info(HttpUtil.class, requestLog.toString());

            CloseableHttpClient client = httpClient;

            if(httpClientCustom != null){
                client = httpClientCustom;
            }

            try (CloseableHttpResponse response = client.execute(patch, context)) {
                int code = response.getStatusLine().getStatusCode();
                // 修复:未指定charset时按ISO-8859-1解码, 显式UTF-8避免中文乱码
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

                // 构建响应日志信息(响应体截断, 防止大响应刷爆日志; 敏感接口可关闭响应日志)
                String responseLog = String.format("HTTP响应 - URL: %s, Status: %d, Response: %s",
                    path, code, enableResultLog ? truncateForLog(responseBody) : "响应日志关闭");

                if (code >= 400) {
                    String errorLog = String.format("HTTP请求失败 - URL: %s, Status: %d, Error: %s",
                        path, code, responseBody);
                    LogUtil.error(HttpUtil.class, errorLog);
                    throw new Exception(responseBody);
                }

                long endTime = System.currentTimeMillis();
                long duration = endTime - startTime;
                String timedResponseLog = String.format("%s, Time: %dms", responseLog, duration);
                LogUtil.info(HttpUtil.class, timedResponseLog);
                return responseBody;
            }
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            LogUtil.error(HttpUtil.class, "HTTP请求异常 - URL: " + path + ", Time: " + duration + "ms", e);
            throw e;
        }
    }

    /**
     * 发送PUT请求（JSON形式）
     * 默认不重试
     */
    public String putJSON(String path, String json) throws Exception {
        StringEntity entity = new StringEntity(json, StandardCharsets.UTF_8);
        // 请求体日志:存原始JSON, putRequest日志块读取, 不消费entity
        BODY_LOG_HOLDER.set(json);
        try {
            return putRequest(path, entity, null, null);
        } finally {
            BODY_LOG_HOLDER.remove();
        }
    }

    public String putJSON(String path, String json, Map<String, String> header,
                                Map<String, String> cookie) throws Exception {
        StringEntity entity = new StringEntity(json, StandardCharsets.UTF_8);
        // 请求体日志:存原始JSON, putRequest日志块读取, 不消费entity
        BODY_LOG_HOLDER.set(json);
        try {
            if (header == null) {
                header = new HashMap<>();
            }
            if(!header.containsKey(CONTENT_TYPE) && !headersCustom.containsKey(CONTENT_TYPE)){
                header.put(CONTENT_TYPE, "application/json");
            }
            return putRequest(path, entity, header, cookie);
        } finally {
            BODY_LOG_HOLDER.remove();
        }
    }

    /**
     * PUT请求核心实现(结构同postRequest, Method为PUT)
     * @param path 请求URL
     * @param entity 请求体
     * @param header 自定义请求头, 可为null
     * @param cookie 自定义cookie, 可为null
     */
    public String putRequest(String path, HttpEntity entity,
                             Map<String, String> header, Map<String, String> cookie) throws Exception {
        long startTime = System.currentTimeMillis();
        try {
            HttpPut put = new HttpPut(path);
            put.setEntity(entity);

            HttpClientContext context = HttpClientContext.create();
            setCookie(context, cookie);
            setHeader(put, header);

            // 构建请求日志: 读取putJSON入口存入ThreadLocal的原始参数, 读后即清, 不消费entity
            StringBuilder requestLog = new StringBuilder("HTTP请求 - ")
                    .append("Method: PUT, ")
                    .append("URL: ").append(path);
            try {
                String bodyLog = BODY_LOG_HOLDER.get();
                BODY_LOG_HOLDER.remove();
                requestLog.append(", Body: ").append(bodyLog != null ? truncateForLog(bodyLog) : "(未记录)");
            } catch (Exception e) {
                LogUtil.error(HttpUtil.class,"无法记录PUT请求体内容", e);
            }
            LogUtil.info(HttpUtil.class, requestLog.toString());

            CloseableHttpClient client = httpClient;
            if (httpClientCustom != null) {
                client = httpClientCustom;
            }
            try (CloseableHttpResponse response = client.execute(put, context)) {
                int code = response.getStatusLine().getStatusCode();
                // 显式UTF-8解码, 避免服务端未声明charset时按ISO-8859-1解码乱码
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

                String responseLog = String.format("HTTP响应 - URL: %s, Status: %d, Response: %s",
                        path, code, enableResultLog ? truncateForLog(responseBody) : "响应日志关闭");
                if (code >= 400) {
                    String errorLog = String.format("HTTP请求失败 - URL: %s, Status: %d, Error: %s",
                            path, code, responseBody);
                    LogUtil.error(HttpUtil.class, errorLog);
                    throw new Exception(errorLog);
                }
                LogUtil.info(HttpUtil.class, responseLog);
                LogUtil.info(HttpUtil.class, "HTTP请求耗时: " + (System.currentTimeMillis() - startTime) + "ms");
                return responseBody;
            }
        } catch (Exception e) {
            LogUtil.error(HttpUtil.class, e);
            throw e;
        }
    }

    /**
     * 发送POST请求(multipart文件上传)
     * 注意:multipart不设置charset(RFC6532模式), 避免部分服务(如企业微信)校验boundary编码返回44001
     * @param path 上传URL
     * @param file 上传的文件
     * @param fileKey 文件字段名
     */
    public String postFile(String path, File file, String fileKey) throws Exception {
        HttpEntity entity = MultipartEntityBuilder.create()
                .setMode(HttpMultipartMode.RFC6532)
                .addBinaryBody(fileKey, file, ContentType.DEFAULT_BINARY, file.getName())
                .build();
        return postRequest(path, entity, null, null);
    }

    /**
     * 发送POST请求(multipart文件上传, 字节数组形式)
     * @param path 上传URL
     * @param fileBytes 文件字节内容
     * @param fileKey 文件字段名
     * @param fileName 文件名(含扩展名, 服务端按此识别类型)
     */
    public String postFile(String path, byte[] fileBytes, String fileKey, String fileName) throws Exception {
        HttpEntity entity = MultipartEntityBuilder.create()
                .setMode(HttpMultipartMode.RFC6532)
                .addBinaryBody(fileKey, fileBytes, ContentType.DEFAULT_BINARY, fileName)
                .build();
        return postRequest(path, entity, null, null);
    }

    private void setHeader(HttpRequestBase request, Map<String, String> headers) {
        // 合并 headersCustom 与 headers，后写覆盖先写，再用 setHeader 覆盖式写入
        // 修复：原实现 addHeader 两遍循环导致 Content-Type/Authorization 重复发送，被华为网关拒绝(400)
        Map<String, String> merged = new LinkedHashMap<>();
        if (headersCustom != null && !headersCustom.isEmpty()) {
            merged.putAll(headersCustom);
        }
        if (headers != null && !headers.isEmpty()) {
            merged.putAll(headers);
        }
        for (Map.Entry<String, String> entry : merged.entrySet()) {
            request.setHeader(entry.getKey(), entry.getValue());
        }
        // MDC中无trace_id时不发送, 避免发送值为null的头
        String traceId = MDC.get(Const.MDC_LOG_ID);
        if (traceId != null) {
            request.addHeader("X-Trace-Id", traceId);
        }
    }

    private void setCookie(HttpClientContext context, Map<String, String> cookies) {
        CookieStore cookieStore = new BasicCookieStore();
        if(cookieCustom != null && !cookieCustom.isEmpty()){
            for (String key : cookieCustom.keySet()) {
                BasicClientCookie ck = new BasicClientCookie(key, cookieCustom.get(key));
                cookieStore.addCookie(ck);
            }
        }

        if(cookies != null && !cookies.isEmpty()){
            for (String key : cookies.keySet()) {
                BasicClientCookie ck = new BasicClientCookie(key, cookies.get(key));
                cookieStore.addCookie(ck);
            }
        }
        context.setCookieStore(cookieStore);
    }


    /**
     * 关闭连接池（应用关闭时调用）
     */
    public static void shutdown() {
        if (httpClient != null) {
            try {
                httpClient.close();
            } catch (IOException e) {
                LogUtil.error(HttpUtil.class,"Failed to close HTTP client", e);
            }
        }
        if (connectionManager != null) {
            connectionManager.shutdown();
        }
    }

    private void shutdownCustom(){
        if (httpClientCustom != null) {
            try {
                httpClientCustom.close();
            } catch (IOException e) {
                LogUtil.error(HttpUtil.class,"Failed to close HTTP Custom client", e);
            }
        }
    }

    /**
     * 发送GET请求并返回二进制字节数组(文件下载等场景)
     * 注意: 二进制内容禁止用返回String的getRequest下载, 字符串解码会破坏文件内容(如Excel出现ZipException)
     * @param path 请求URL
     * @param parametersBody 请求参数, 可为null
     * @return 响应体字节内容
     */
    public byte[] getBytesRequest(String path, List<NameValuePair> parametersBody) throws Exception {
        return getBytesRequest(path, parametersBody, null, null);
    }

    /**
     * 发送GET请求并返回二进制字节数组(文件下载等场景), 支持自定义header与cookie
     */
    public byte[] getBytesRequest(String path, List<NameValuePair> parametersBody,
                                  Map<String, String> header, Map<String, String> cookie) throws Exception {
        URIBuilder uriBuilder = new URIBuilder(path);
        if (parametersBody != null) {
            uriBuilder.setParameters(parametersBody);
        }
        String fullUrl = uriBuilder.build().toString();
        long startTime = System.currentTimeMillis();
        try {
            HttpGet get = new HttpGet(fullUrl);
            HttpClientContext context = HttpClientContext.create();
            setCookie(context, cookie);
            setHeader(get, header);
            LogUtil.info(HttpUtil.class, "HTTP请求 - Method: GET(Binary), URL: " + fullUrl);

            CloseableHttpClient client = httpClientCustom != null ? httpClientCustom : httpClient;
            try (CloseableHttpResponse response = client.execute(get, context)) {
                int code = response.getStatusLine().getStatusCode();
                if (code >= 400) {
                    String errorBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                    LogUtil.error(HttpUtil.class, String.format("HTTP请求失败 - URL: %s, Status: %d, Error: %s",
                            fullUrl, code, errorBody));
                    throw new RuntimeException("HTTP请求失败，状态码: " + code + "，响应: " + errorBody);
                }
                byte[] data = EntityUtils.toByteArray(response.getEntity());
                long duration = System.currentTimeMillis() - startTime;
                LogUtil.info(HttpUtil.class, String.format("HTTP响应 - URL: %s, Status: %d, Bytes: %d, Time: %dms",
                        fullUrl, code, data.length, duration));
                return data;
            }
        } catch (Exception e) {
            LogUtil.error(HttpUtil.class, "HTTP请求异常 - URL: " + fullUrl
                    + ", Time: " + (System.currentTimeMillis() - startTime) + "ms", e);
            throw e;
        }
    }

    /**
     * 将Map转换为List<NameValuePair>（重载方法，支持Object类型的值）
     * @param params 参数Map，key为参数名，value为参数值（会自动转换为String）
     * @return NameValuePair列表
     */
    public static List<NameValuePair> mapToNameValuePairs(Map<String, Object> params) {
        List<NameValuePair> nameValuePairs = new ArrayList<>();
        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                String value = entry.getValue() != null ? entry.getValue().toString() : null;
                nameValuePairs.add(new BasicNameValuePair(entry.getKey(), value));
            }
        }
        return nameValuePairs;
    }

    /**
     * 统一的HTTP请求入口，支持通过函数参数指定重试次数
     */
    public static class Builder {
        /** 响应结果日志开关, 默认开启; 敏感接口可通过disableResultLog()关闭 */
        private boolean enableResultLog = true;
        /** 代理认证用户名, 与proxyAuth()成对设置; 为null时代理走无认证(默认行为) */
        private String proxyUsername;
        /** 代理认证密码, 与proxyAuth()成对设置 */
        private String proxyPassword;
        private int retryCount = config.getRetryCount();
        private long retryInterval = config.getRetryInterval();
        private int connectionTimeout = config.getConnectionTimeout();
        private int socketTimeout = config.getSocketTimeout();
        private int connectionRequestTimeout = config.getConnectionRequestTimeout();
        private HttpHost proxy = null;
        private boolean isDefault=true;
        /**
         * header 和 cookie 不做缓存, 当前header 和 cookie 只做基础配置,减少工作量
         */
        private Map<String, String> headers = new HashMap<>();
        private Map<String, String> cookies = new HashMap<>();

        /**
         * 连接级配置(retry/timeout/proxy)对应的CloseableHttpClient缓存,
         * headers/cookies为请求级配置,不参与缓存,随HttpUtil实例创建
         */
        private static Cache<String, CloseableHttpClient> cache = CacheBuilder.newBuilder()
                .maximumSize(10000) // 最大缓存容量（超过则按 LRU 回收）
                .expireAfterWrite(6, TimeUnit.HOURS) // 写入后 6 小时过期
                .expireAfterAccess(6, TimeUnit.HOURS) // 访问后 6 小时过期
                .removalListener(new RemovalListener<String, CloseableHttpClient>() {

                    @Override
                    public void onRemoval(RemovalNotification<String, CloseableHttpClient> removalNotification) {
                        try{
                            CloseableHttpClient httpClientCustom = removalNotification.getValue();
                            if(httpClientCustom != null){
                                httpClientCustom.close();
                            }
                        }catch (Exception e){
                            LogUtil.error(HttpUtil.class, "Failed to close HTTP Custom client", e);
                        }
                    }
                })
                .concurrencyLevel(8) // 并发级别（同时写缓存的线程数）
                .build();

        private Builder() {}

        /**
         * 创建Builder实例
         */
        public static Builder create() {
            return new Builder();
        }

        public HttpUtil build(){

            if(isDefault){
                return new HttpUtil(headers, cookies, enableResultLog);
            }

            String cacheKey = String.format("retryCount:%s_retryInterval:%s_connectionTimeout:%s_socketTimeout:%s_connectionRequestTimeout:%s_proxy:%s_proxyUser:%s",
                    retryCount, retryInterval, connectionTimeout, socketTimeout, connectionRequestTimeout,
                    proxy != null ? proxy.toString() : "", proxyUsername != null ? proxyUsername : "");

            CloseableHttpClient httpClientCustom = cache.getIfPresent(cacheKey);
            if(httpClientCustom == null){
                synchronized (cacheKey.intern()){
                    httpClientCustom = cache.getIfPresent(cacheKey);
                    if(httpClientCustom == null){
                        HttpRequestRetryStrategy retryStrategy = new HttpRequestRetryStrategy(
                                retryCount, retryInterval);

                        org.apache.http.impl.client.HttpClientBuilder clientBuilder = HttpClients.custom()
                                .setConnectionManager(connectionManager)
                                .setConnectionManagerShared(true)  // 核心修复
                                // 后台定时清理过期与空闲连接, 防止对端已关闭的半开连接被复用导致NoHttpResponseException
                                .evictExpiredConnections()
                                .evictIdleConnections(config.getEvictIdleTime(), TimeUnit.MILLISECONDS)
                                .setRetryHandler(retryStrategy)
                                .setProxy(proxy)
                                .setDefaultRequestConfig(RequestConfig.custom()
                                        .setConnectTimeout(connectionTimeout)
                                        .setSocketTimeout(socketTimeout)
                                        .setConnectionRequestTimeout(connectionRequestTimeout) // 从连接池获取连接的超时时间
                                        .build());
                        // 代理认证(可选): 配置了proxyAuth用户名/密码才启用,
                        // HttpClient默认的代理认证策略会凭此应答407质询; 未配置时走无认证代理, 行为不变
                        if (proxy != null && proxyUsername != null && proxyPassword != null) {
                            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
                            credentialsProvider.setCredentials(
                                    new AuthScope(proxy.getHostName(), proxy.getPort()),
                                    new UsernamePasswordCredentials(proxyUsername, proxyPassword));
                            clientBuilder.setDefaultCredentialsProvider(credentialsProvider);
                        }
                        httpClientCustom = clientBuilder.build();
                        cache.put(cacheKey, httpClientCustom);
                    }
                }
            }
            //headers/cookies为请求级配置,每次随实例携带,不参与缓存
            return new HttpUtil(httpClientCustom, headers, cookies, enableResultLog);
        }

        public Builder header(String name, String value) {
            return header(name, value, true);
        }

        public Builder header(String name, String value, boolean isOverride) {
            if (null != name && null != value) {
                if (!isOverride && !headers.containsKey(name.trim())) {

                } else {
                    headers.put(name.trim(), value);
                }
            }
            return this;
        }

        public Builder cookie(String name, String value) {
            this.cookies.put(name, value);
            return this;
        }

        public Builder cookie(Map<String, String> cookies) {
            if(cookies != null){
                this.cookies.putAll(cookies);
            }
            return this;
        }

        /**
         * 设置重试次数
         */
        public Builder retryCount(int retryCount) {
            this.retryCount = Math.max(0, retryCount);
            this.isDefault = false;
            return this;
        }

        public Builder retryInterval(long retryInterval) {
            this.retryInterval = retryInterval;
            this.isDefault = false;
            return this;
        }

        public Builder connectionTimeout(int connectionTimeout) {
            this.connectionTimeout = connectionTimeout;
            this.isDefault = false;
            return this;
        }
        public Builder socketTimeout(int socketTimeout) {
            this.socketTimeout = socketTimeout;
            this.isDefault = false;
            return this;
        }

        public Builder connectionRequestTimeout(int connectionRequestTimeout) {
            this.connectionRequestTimeout = connectionRequestTimeout;
            this.isDefault = false;
            return this;
        }

        /**
         * 设置代理
         */
        public Builder proxy(HttpHost proxy) {
            this.proxy = proxy;
            this.isDefault = false;
            return this;
        }

        /**
         * 设置代理认证信息(用户名/密码), 仅代理服务端要求认证时调用;
         * 未调用时代理走无认证模式, 原有行为不受影响
         */
        public Builder proxyAuth(String username, String password) {
            this.proxyUsername = username;
            this.proxyPassword = password;
            this.isDefault = false;
            return this;
        }

        /**
         * 关闭响应结果日志(敏感接口响应体防泄漏), 默认开启
         */
        public Builder disableResultLog() {
            this.enableResultLog = false;
            return this;
        }

        /**
         * 发送PUT请求(JSON)
         */
        public String putJSON(String path, String json) throws Exception {
            return build().putJSON(path, json);
        }

        /**
         * 发送multipart文件上传
         */
        public String postFile(String path, File file, String fileKey) throws Exception {
            return build().postFile(path, file, fileKey);
        }

        /**
         * 发送multipart文件上传(字节数组形式)
         */
        public String postFile(String path, byte[] fileBytes, String fileKey, String fileName) throws Exception {
            return build().postFile(path, fileBytes, fileKey, fileName);
        }

        /**
         * 发送GET请求并返回二进制内容(文件下载)
         */
        public byte[] getBytesRequest(String path, List<NameValuePair> parametersBody) throws Exception {
            return build().getBytesRequest(path, parametersBody);
        }


        /**
         * m1 与 m2 合并, m2 中的key覆盖m1中同key的值(如方法参数headers覆盖builder默认Content-Type)
         * @param m1
         * @param m2
         * @return
         */
        private Map<String, String> merge(Map<String, String> m1, Map<String, String> m2){
            Map<String, String> ret = new HashMap<>();
            if(!Objects.isNull(m1)){
                for (Map.Entry<String, String> entry : m1.entrySet()) {
                    // putIfAbsent：key 不存在则添加，存在则返回原有值（不替换）
                    ret.put(entry.getKey(), entry.getValue());
                }
            }
            if(!Objects.isNull(m2)){
                for (Map.Entry<String, String> entry : m2.entrySet()) {
                    // putIfAbsent：key 不存在则添加，存在则返回原有值（不替换）
                    ret.put(entry.getKey(), entry.getValue());
                }
            }
            return ret;
        }

        /**
         * 执行GET请求
         */
        public String getRequest(String path, List<NameValuePair> parameters) throws Exception {
            //根据retryCount和proxy 确定是否有缓存
            return build().getRequest(path, parameters, this.headers, this.cookies);
        }

        public String getRequest(String path, List<NameValuePair> parameters,
                                 Map<String, String> headers, Map<String, String> cookies) throws Exception {
            return build().getRequest(path, parameters, merge(this.headers, headers), merge(this.cookies,cookies));
        }

        /**
         * 执行POST表单请求
         */
        public String postForm(String path, List<NameValuePair> parameters) throws Exception {
            Map<String, String> header = new HashMap<>();
            return build().postForm(path, parameters, merge(header, this.headers), merge(null, this.cookies));
        }

        /**
         * 执行POST JSON请求
         */
        public String postJSON(String path, String json) throws Exception {
            Map<String, String> headers = new HashMap<>();
            return build().postJSON(path, json, merge(headers, this.headers), this.cookies);
        }

        public String postJSON(String path, String json,
                               Map<String, String> headers, Map<String, String> cookies) throws Exception {
            return build().postJSON(path, json, headers, cookies);
        }

        /**
         * 执行PATCH请求
         */
        public String patch(String path, List<NameValuePair> parameters) throws Exception {
            return build().patchRequest(path, parameters);
        }
    }

    /**
     * 获取Builder实例，用于链式调用
     */
    public static Builder builder() {
        return Builder.create();
    }


}