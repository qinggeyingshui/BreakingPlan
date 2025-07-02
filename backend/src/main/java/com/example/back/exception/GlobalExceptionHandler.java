package com.example.back.exception;

import com.example.back.dto.ResponseResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import javax.servlet.http.HttpServletRequest;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理SSE超时异常
     */
    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public void handleAsyncRequestTimeoutException(AsyncRequestTimeoutException e, HttpServletRequest request) {
        logger.warn("SSE请求超时: {}", request.getRequestURI());
        // 对于SSE请求，不返回ResponseResult，让SseEmitter自己处理
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseResult<Object> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        // 如果是SSE请求，不处理异常
        if (isSSERequest(request)) {
            logger.warn("SSE请求异常，由SseEmitter处理: {}", request.getRequestURI());
            return null;
        }
        
        logger.error("运行时异常：", e);
        return ResponseResult.failed(e.getMessage());
    }

    /**
     * 处理所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseResult<Object> handleException(Exception e, HttpServletRequest request) {
        // 如果是SSE请求，不处理异常
        if (isSSERequest(request)) {
            logger.warn("SSE请求异常，由SseEmitter处理: {}", request.getRequestURI());
            return null;
        }
        
        logger.error("系统异常：", e);
        return ResponseResult.failed("系统异常，请联系管理员");
    }
    
    /**
     * 判断是否为SSE请求
     */
    private boolean isSSERequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        String uri = request.getRequestURI();
        return (accept != null && accept.contains("text/event-stream")) || 
               (uri != null && uri.contains("/stream"));
    }
}