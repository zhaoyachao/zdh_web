package com.zyc.zdh.controller;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.dao.primary.ConversationMapper;
import com.zyc.zdh.dao.primary.ConversationMessageMapper;
import com.zyc.zdh.dao.primary.KnowledgeBaseMapper;
import com.zyc.zdh.dao.primary.KnowledgeFileMapper;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxKnowledgeService;
import com.zyc.zdh.pushx.entity.PushxBaseResponse;
import com.zyc.zdh.service.FileStorageFactory;
import com.zyc.zdh.service.FileStorageService;
import com.zyc.zdh.util.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 云控制台服务
 * 含云问答与知识库管理
 */
@Controller
public class CloudController extends BaseController {

    @Autowired
    private KnowledgeBaseMapper knowledgeBaseMapper;
    @Autowired
    private KnowledgeFileMapper knowledgeFileMapper;
    @Autowired
    private ConversationMapper conversationMapper;
    @Autowired
    private ConversationMessageMapper conversationMessageMapper;
    @Autowired
    private PushxKnowledgeService pushxKnowledgeService;
    @Autowired
    private FileStorageFactory fileStorageFactory;

    /**
     * 项目信息列表首页
     * @return
     */
    @RequestMapping(value = "/cloud_console", method = RequestMethod.GET)
    public String cloud_console() {

        return "cloud_console";
    }

    /**
     * 云问答
     * @param question 问题
     * @param kb_id 关联知识库id(可选, 选中后基于该知识库检索)
     * @return
     */
    @SentinelResource(value = "cloud_question", blockHandler = "handleReturn")
    @RequestMapping(value = "/cloud_question", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<RagResponse.RagData> cloud_question(String question, String kb_id) {
        try{
            // 选择知识库时, 用该知识库名称作为RAG检索集合(与pushx同步知识库时的集合规则一致)
            String collection = "rag_zdh";
            if (StringUtils.isNotBlank(kb_id)) {
                KnowledgeBaseInfo kb = getMyKb(kb_id);
                if (kb != null) {
                    collection = kb_id;
                } else {
                    // 知识库不存在或非当前用户所有, 回退默认集合
                    LogUtil.warn(this.getClass(), "知识库不存在或无权限, kb_id=" + kb_id + ", 回退默认集合");
                }
            }

            Map<String, Object> params = new HashMap<>();
            params.put("query", question);
            params.put("collection", collection);
            params.put("user_id", getProductCode()+"_"+getOwner());
            params.put("top_k", 5);


            String ask = HttpUtil.builder()
                    .retryCount(0)
                    .socketTimeout(1000*60)
                    .connectionTimeout(1000*60)
                    .connectionRequestTimeout(1000*60)
                    .postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_RAG_URL), JsonUtil.formatJsonString(params));

            return ReturnInfo.buildSuccess(JsonUtil.toJavaBean(ask, RagResponse.class).getData());
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("服务异常,重试或者联系管理员", e);
        }
    }

    /**
     * 新建知识库
     * @param kb_name 知识库名称
     * @param description 描述
     * @return
     */
    @SentinelResource(value = "kb_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> kb_add(String kb_name, String description) {
        try {
            if (StringUtils.isBlank(kb_name)) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "知识库名称不能为空", null);
            }
            KnowledgeBaseInfo kb = new KnowledgeBaseInfo();
            kb.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            kb.setKb_name(kb_name);
            kb.setDescription(description);
            kb.setOwner(getOwner());
            kb.setIs_delete(Const.NOT_DELETE);
            kb.setCreate_time(new Timestamp(System.currentTimeMillis()));
            kb.setUpdate_time(kb.getCreate_time());
            knowledgeBaseMapper.insertSelective(kb);
            return ReturnInfo.buildSuccess(kb.getId());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 知识库列表(当前用户)
     * @return
     */
    @SentinelResource(value = "kb_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<KnowledgeBaseInfo>> kb_list() {
        try {
            Example example = new Example(KnowledgeBaseInfo.class);
            example.createCriteria().andEqualTo("owner", getOwner())
                    .andEqualTo("is_delete", Const.NOT_DELETE);
            example.setOrderByClause("create_time desc");
            return ReturnInfo.buildSuccess(knowledgeBaseMapper.selectByExample(example));
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 删除知识库(软删除, 其下文件绑定关系一并软删)
     * @param id 知识库id
     * @return
     */
    @SentinelResource(value = "kb_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> kb_delete(String id) {
        try {
            KnowledgeBaseInfo kb = getMyKb(id);
            if (kb == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "知识库不存在", null);
            }
            Timestamp now = new Timestamp(System.currentTimeMillis());
            kb.setIs_delete(Const.DELETE);
            kb.setUpdate_time(now);
            knowledgeBaseMapper.updateByPrimaryKeySelective(kb);

            // 知识库删除后文件绑定关系一并软删
            KnowledgeFileInfo cond = new KnowledgeFileInfo();
            cond.setKb_id(id);
            List<KnowledgeFileInfo> files = knowledgeFileMapper.select(cond);
            for (KnowledgeFileInfo file : files) {
                file.setIs_delete(Const.DELETE);
                file.setUpdate_time(now);
                knowledgeFileMapper.updateByPrimaryKeySelective(file);
            }
            return ReturnInfo.buildSuccess("200");
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 上传文件后绑定到知识库(文件本体走通用上传接口/file/upload存储, 此处记录绑定关系)
     * @param kb_id 知识库id
     * @param file_name 文件名
     * @param file_token 通用文件存储令牌
     * @param file_size 文件大小(字节)
     * @param content_type 文件MIME类型
     * @return
     */
    @SentinelResource(value = "kb_file_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_file_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> kb_file_add(String kb_id, String file_name, String file_token,
                                          Long file_size, String content_type) {
        try {
            if (getMyKb(kb_id) == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "知识库不存在", null);
            }
            if (StringUtils.isBlank(file_token)) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "file_token不能为空", null);
            }
            KnowledgeFileInfo file = new KnowledgeFileInfo();
            file.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            file.setKb_id(kb_id);
            file.setFile_name(file_name);
            file.setFile_token(file_token);
            file.setFile_size(file_size);
            file.setContent_type(content_type);
            file.setSync_status("0");
            file.setOwner(getOwner());
            file.setIs_delete(Const.NOT_DELETE);
            file.setCreate_time(new Timestamp(System.currentTimeMillis()));
            file.setUpdate_time(file.getCreate_time());
            knowledgeFileMapper.insertSelective(file);
            return ReturnInfo.buildSuccess(file.getId());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 知识库文件列表(含同步状态)
     * @param kb_id 知识库id
     * @return
     */
    @SentinelResource(value = "kb_file_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_file_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<KnowledgeFileInfo>> kb_file_list(String kb_id) {
        try {
            Example example = new Example(KnowledgeFileInfo.class);
            example.createCriteria().andEqualTo("kb_id", kb_id)
                    .andEqualTo("owner", getOwner())
                    .andEqualTo("is_delete", Const.NOT_DELETE);
            example.setOrderByClause("create_time desc");
            return ReturnInfo.buildSuccess(knowledgeFileMapper.selectByExample(example));
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 从知识库删除文件(软删除绑定关系, 不动通用文件存储)
     * @param id 文件记录id
     * @return
     */
    @SentinelResource(value = "kb_file_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_file_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo<String> kb_file_delete(String id) {
        try {
            KnowledgeFileInfo file = getMyFile(id);
            if (file == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文件不存在", null);
            }
            file.setIs_delete(Const.DELETE);
            file.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            knowledgeFileMapper.updateByPrimaryKeySelective(file);
            pushxKnowledgeService.deleteKnowledgeFile(file.getKb_id(), file.getFile_name());
            return ReturnInfo.buildSuccess("200");
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 同步文件到知识库(调用pushx中台上传)
     * @param id 文件记录id
     * @return
     */
    @SentinelResource(value = "kb_file_sync", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_file_sync", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> kb_file_sync(String id) {
        try {
            KnowledgeFileInfo file = getMyFile(id);
            if (file == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文件不存在", null);
            }
            KnowledgeBaseInfo kb = getMyKb(file.getKb_id());
            if (kb == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "知识库不存在", null);
            }

            // 从通用文件存储取文件访问URL, pushx中台通过该URL回源下载文件内容
            FileStorageService fileStorageService = fileStorageFactory.getByType(
                    ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE, FileStorageService.STORAGE_TYPE_LOCAL));
            FileStorageInfo storageInfo = fileStorageService.getByToken(file.getFile_token());
            String fileUrl = storageInfo != null && StringUtils.isNotBlank(storageInfo.getUrl())
                    ? storageInfo.getUrl() : file.getFile_token();

            PushxBaseResponse response = pushxKnowledgeService.uploadKnowledgeFile(
                    kb.getId(), file.getFile_name(), fileUrl, file.getFile_token());

            Timestamp now = new Timestamp(System.currentTimeMillis());
            file.setUpdate_time(now);
            if (response != null && response.isSuccess()) {
                file.setSync_status("1");
                file.setSync_msg("同步成功");
            } else {
                file.setSync_status("2");
                file.setSync_msg(response != null ? response.getMsg() : "pushx调用失败");
            }
            knowledgeFileMapper.updateByPrimaryKeySelective(file);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),
                    "1".equals(file.getSync_status()) ? "同步成功" : "同步失败:" + file.getSync_msg(), file.getSync_status());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 新建对话
     * @param title 对话标题(前端取首条用户问题前缀)
     * @return
     */
    @SentinelResource(value = "conv_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> conv_add(String title) {
        try {
            ConversationInfo conv = new ConversationInfo();
            conv.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            conv.setTitle(StringUtils.isBlank(title) ? "新对话" : title);
            conv.setOwner(getOwner());
            conv.setIs_delete(Const.NOT_DELETE);
            conv.setCreate_time(new Timestamp(System.currentTimeMillis()));
            conv.setUpdate_time(conv.getCreate_time());
            conversationMapper.insertSelective(conv);
            return ReturnInfo.buildSuccess(conv.getId());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 对话列表(当前用户)
     * @return
     */
    @SentinelResource(value = "conv_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ConversationInfo>> conv_list() {
        try {
            Example example = new Example(ConversationInfo.class);
            example.createCriteria().andEqualTo("owner", getOwner())
                    .andEqualTo("is_delete", Const.NOT_DELETE);
            example.setOrderByClause("update_time desc");
            return ReturnInfo.buildSuccess(conversationMapper.selectByExample(example));
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 删除对话(软删除, 其下消息一并软删)
     * @param id 对话id
     * @return
     */
    @SentinelResource(value = "conv_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> conv_delete(String id) {
        try {
            ConversationInfo conv = getMyConv(id);
            if (conv == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "对话不存在", null);
            }
            Timestamp now = new Timestamp(System.currentTimeMillis());
            conv.setIs_delete(Const.DELETE);
            conv.setUpdate_time(now);
            conversationMapper.updateByPrimaryKeySelective(conv);
            softDeleteMessages(id, now);
            return ReturnInfo.buildSuccess("200");
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 清空对话消息(保留对话本身, 消息软删除)
     * @param id 对话id
     * @return
     */
    @SentinelResource(value = "conv_clear", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_clear", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> conv_clear(String id) {
        try {
            ConversationInfo conv = getMyConv(id);
            if (conv == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "对话不存在", null);
            }
            Timestamp now = new Timestamp(System.currentTimeMillis());
            softDeleteMessages(id, now);
            conv.setUpdate_time(now);
            conversationMapper.updateByPrimaryKeySelective(conv);
            return ReturnInfo.buildSuccess("200");
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 追加对话消息
     * @param conv_id 对话id
     * @param role 消息角色(user/assistant)
     * @param content 消息内容
     * @return
     */
    @SentinelResource(value = "conv_msg_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_msg_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> conv_msg_add(String conv_id, String role, String content) {
        try {
            if (getMyConv(conv_id) == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "对话不存在", null);
            }
            if (!"user".equals(role) && !"assistant".equals(role)) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "role不合法", null);
            }
            if (StringUtils.isBlank(content)) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "content不能为空", null);
            }
            ConversationMessageInfo msg = new ConversationMessageInfo();
            msg.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            msg.setConv_id(conv_id);
            msg.setRole(role);
            msg.setContent(content);
            msg.setOwner(getOwner());
            msg.setIs_delete(Const.NOT_DELETE);
            msg.setCreate_time(new Timestamp(System.currentTimeMillis()));
            msg.setUpdate_time(msg.getCreate_time());
            conversationMessageMapper.insertSelective(msg);

            // 刷新对话更新时间, 用于列表排序
            ConversationInfo conv = new ConversationInfo();
            conv.setId(conv_id);
            conv.setUpdate_time(msg.getCreate_time());
            conversationMapper.updateByPrimaryKeySelective(conv);
            return ReturnInfo.buildSuccess(msg.getId());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 对话消息列表(按时间正序)
     * @param conv_id 对话id
     * @return
     */
    @SentinelResource(value = "conv_msg_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_msg_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ConversationMessageInfo>> conv_msg_list(String conv_id) {
        try {
            if (getMyConv(conv_id) == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "对话不存在", null);
            }
            Example example = new Example(ConversationMessageInfo.class);
            example.createCriteria().andEqualTo("conv_id", conv_id)
                    .andEqualTo("owner", getOwner())
                    .andEqualTo("is_delete", Const.NOT_DELETE);
            example.setOrderByClause("create_time asc");
            return ReturnInfo.buildSuccess(conversationMessageMapper.selectByExample(example));
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 软删除对话下的全部消息
     */
    private void softDeleteMessages(String convId, Timestamp now) throws Exception {
        ConversationMessageInfo cond = new ConversationMessageInfo();
        cond.setConv_id(convId);
        List<ConversationMessageInfo> msgs = conversationMessageMapper.select(cond);
        for (ConversationMessageInfo msg : msgs) {
            msg.setIs_delete(Const.DELETE);
            msg.setUpdate_time(now);
            conversationMessageMapper.updateByPrimaryKeySelective(msg);
        }
    }

    /**
     * 查询当前用户名下的对话(越权防护)
     */
    private ConversationInfo getMyConv(String id) throws Exception {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        ConversationInfo cond = new ConversationInfo();
        cond.setId(id);
        cond.setOwner(getOwner());
        ConversationInfo conv = conversationMapper.selectOne(cond);
        return conv != null && Const.NOT_DELETE.equals(conv.getIs_delete()) ? conv : null;
    }

    /**
     * 查询当前用户名下的知识库(越权防护)
     */
    private KnowledgeBaseInfo getMyKb(String id) throws Exception {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        KnowledgeBaseInfo cond = new KnowledgeBaseInfo();
        cond.setId(id);
        cond.setOwner(getOwner());
        KnowledgeBaseInfo kb = knowledgeBaseMapper.selectOne(cond);
        return kb != null && Const.NOT_DELETE.equals(kb.getIs_delete()) ? kb : null;
    }

    /**
     * 查询当前用户名下的知识库文件(越权防护)
     */
    private KnowledgeFileInfo getMyFile(String id) throws Exception {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        KnowledgeFileInfo cond = new KnowledgeFileInfo();
        cond.setId(id);
        cond.setOwner(getOwner());
        KnowledgeFileInfo file = knowledgeFileMapper.selectOne(cond);
        return file != null && Const.NOT_DELETE.equals(file.getIs_delete()) ? file : null;
    }
}
