package com.lzwq.offers_backend.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Enumeration;
import java.util.Map;

/**
 * 请求日志拦截器，用于记录所有API请求的详细信息
 */
@Component
public class RequestLogInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(RequestLogInterceptor.class);

    private ThreadLocal<Long> startTime = new ThreadLocal<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 记录请求开始时间
        startTime.set(System.currentTimeMillis());

        // 构建请求日志信息
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("[REQUEST] ")
                .append("Method: ").append(request.getMethod()).append(", ")
                .append("URL: ").append(request.getRequestURL()).append(", ")
                .append("IP: ").append(request.getRemoteAddr()).append(", ")
                .append("User-Agent: ").append(request.getHeader("User-Agent"));

        // 记录请求参数
        logBuilder.append(", Params: {");
        Map<String, String[]> parameterMap = request.getParameterMap();
        int count = 0;
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            if (count > 0) {
                logBuilder.append(", ");
            }
            logBuilder.append(entry.getKey()).append(": [");
            for (int i = 0; i < entry.getValue().length; i++) {
                if (i > 0) {
                    logBuilder.append(", ");
                }
                logBuilder.append(entry.getValue()[i]);
            }
            logBuilder.append("]");
            count++;
        }
        logBuilder.append("}");

        // 记录请求头信息（可选，根据需要开启）
        // logBuilder.append(", Headers: {");
        // Enumeration<String> headerNames = request.getHeaderNames();
        // count = 0;
        // while (headerNames.hasMoreElements()) {
        //     String headerName = headerNames.nextElement();
        //     if (count > 0) {
        //         logBuilder.append(", ");
        //     }
        //     logBuilder.append(headerName).append(": ").append(request.getHeader(headerName));
        //     count++;
        // }
        // logBuilder.append("}");

        logger.info(logBuilder.toString());

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 在请求处理完成后记录响应信息
        Long start = startTime.get();
        if (start != null) {
            long duration = System.currentTimeMillis() - start;
            
            StringBuilder logBuilder = new StringBuilder();
            logBuilder.append("[RESPONSE] ")
                    .append("Method: ").append(request.getMethod()).append(", ")
                    .append("URL: ").append(request.getRequestURL()).append(", ")
                    .append("Status: ").append(response.getStatus()).append(", ")
                    .append("Duration: ").append(duration).append("ms");

            logger.info(logBuilder.toString());
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清理ThreadLocal资源
        startTime.remove();
        
        // 如果有异常，记录异常信息
        if (ex != null) {
            logger.error("[EXCEPTION] Request processing failed for URL: {}", request.getRequestURL(), ex);
        }
    }
}