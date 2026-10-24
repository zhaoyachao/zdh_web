package com.zyc.zdh.aop;

import com.google.common.collect.Maps;
import com.zyc.zdh.annotation.AuthWhite;
import com.zyc.zdh.api.ApiAuth;
import com.zyc.zdh.api.BaseApiAuthInfo;
import com.zyc.zdh.config.SystemConfig;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.SystemFilterParam;
import com.zyc.zdh.util.IpUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * ClassName: AspectLoginConfig   
 * @author zyc-admin
 * @date 2018年2月5日  
 * @Description: TODO  
 */
@Aspect
@Service
public class AspectApiAuthConfig implements Ordered {
	
	@Pointcut("execution(* com.zyc.zdh.api.auth.*.*(..))")
	public void pointAuth(){}

	@Around("pointAuth()")
	public Object around(ProceedingJoinPoint join) throws Throwable{
		MethodSignature signature = (MethodSignature)join.getSignature();
		Object[] args=join.getArgs();
		// 获取原始目标对象
		Object targetObj = join.getTarget();
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
		HttpServletResponse response = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getResponse();
		String method = request.getMethod();
		AuthWhite authWhite = signature.getMethod().getAnnotation(AuthWhite.class);

		// 调用对象的公共方法
		if(targetObj instanceof ApiAuth){
			ApiAuth demoService = (ApiAuth) targetObj;
			// 直接调用该对象public方法
			try{
				SystemFilterParam systemFilterParam = SystemConfig.urlThread.get();
				//IP地址
				String ipAddr = systemFilterParam.getIp();
				String url = systemFilterParam.getRequestURL();
				String servletPath = systemFilterParam.getServletPath();
				Map<String, Object> paramMap = Maps.newHashMap();
				Map<String, String[]> parameterMap = request.getParameterMap();
				if(parameterMap != null && parameterMap.size()>0){
					for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
						String paramName = entry.getKey();
						String[] paramValues = entry.getValue();
						if (paramValues != null && paramValues.length == 1) {
							paramMap.put(paramName, paramValues[0]);
						}else{
							paramMap.put(paramName, paramValues);
						}
					}
				}
				String token = request.getHeader("token");
				String product_code = request.getHeader("product_code");
				String ak = request.getHeader("ak");
				String request_time = request.getHeader("request_time");
				String sign = request.getHeader("sign");
				BaseApiAuthInfo auth = new BaseApiAuthInfo();
				auth.setToken(token);
				auth.setProduct_code(product_code);
				auth.setAk(ak);
				auth.setSign(sign);
				auth.setRequest_time(request_time);

				String reqParam = JsonUtil.formatJsonString(paramMap);
				String city = IpUtil.getCityByIp(ipAddr);
				LogUtil.debug(this.getClass(), "请求源IP:【{}】【{}】,用户:【{}】,请求URL:【{}】,类型:【{}】,请求鉴权：【{}】,请求参数:【{}】", ipAddr, city, auth.getAk(), url, request.getMethod(), JsonUtil.formatJsonString(auth),reqParam);
				// app端webview已建立登录会话时,凭session身份放行,无需AK/SK签名
				if(authWhite == null && org.apache.shiro.SecurityUtils.getSubject().getPrincipal() == null){
					demoService.check_aksk(auth);
				}
			}catch (Exception e){
				Class<?> returnType = signature.getReturnType();
				// ResponseEntity(二进制文件下载等)接口认证失败时,直接返回401状态码,避免反射实例化返回200空体
				if (ResponseEntity.class.isAssignableFrom(returnType)) {
					return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("认证失败: " + e.getMessage());
				}
				// void接口无返回体,直接设置401状态码
				if (returnType == void.class) {
					response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
					return null;
				}
				return returnExceptionValue(returnType, e.getMessage());
			}

		}

		return join.proceed();
	}
	
	@Override
	public int getOrder() {
		// TODO Auto-generated method stub
		return 10;
	}

	private boolean checkMethod(String methodName){
		switch (methodName) {
		case "login":
			return true;
		default:
			break;
		}
		return false;
	}

	
	protected Object returnExceptionValue(Class<?> clazz, String message) throws Exception{
		Object object = clazz.newInstance();
		if(object instanceof ReturnInfo){
			((ReturnInfo) object).setCode("101");
			((ReturnInfo) object).setMsg(message);
			((ReturnInfo) object).setResult("认证失败");
		}
		return object;
	}
}
