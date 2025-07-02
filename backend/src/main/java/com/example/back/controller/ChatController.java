package com.example.back.controller;

import com.example.back.dto.ChatRequest;
import com.example.back.dto.ChatResponse;
import com.example.back.dto.ResponseResult;
import com.example.back.service.DeepSeekService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

/**
 * 聊天控制器
 */
@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private DeepSeekService deepSeekService;

    /**
     * 发送聊天消息
     */
    @PostMapping("/send")
    public ResponseResult<ChatResponse> sendMessage(@RequestBody ChatRequest request) {
        try {
            // 验证请求参数
            if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
                return ResponseResult.failed("消息内容不能为空");
            }

            // 调用DeepSeek服务
            ChatResponse response = deepSeekService.chat(request);
            
            if (response.isSuccess()) {
                return ResponseResult.success(response);
            } else {
                return ResponseResult.failed(response.getErrorMessage());
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.failed("系统错误，请稍后重试");
        }
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseResult<String> health() {
        return ResponseResult.success("Chat service is running");
    }

    /**
     * 流式聊天接口
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamMessage(@RequestBody ChatRequest request) {
        SseEmitter emitter = new SseEmitter(120000L); // 2分钟超时
        
        // 设置超时回调
        emitter.onTimeout(() -> {
            try {
                emitter.send(SseEmitter.event().data("{\"type\":\"error\",\"data\":\"请求超时\"}"));
                emitter.complete();
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        });
        
        // 设置错误回调
        emitter.onError((throwable) -> {
            try {
                emitter.send(SseEmitter.event().data("{\"type\":\"error\",\"data\":\"连接错误\"}"));
                emitter.complete();
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        });
        
        try {
            // 验证请求参数
            if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
                emitter.send(SseEmitter.event().data("{\"type\":\"error\",\"data\":\"消息内容不能为空\"}"));
                emitter.complete();
                return emitter;
            }

            // 异步处理聊天请求
            CompletableFuture.runAsync(() -> {
                try {
                    deepSeekService.chatStream(request, emitter);
                } catch (Exception e) {
                    try {
                        String errorData = "{\"type\":\"error\",\"data\":\"系统错误: " + 
                            escapeJsonString(e.getMessage()) + 
                            "\"}";
                        emitter.send(SseEmitter.event().data(errorData));
                        emitter.complete();
                    } catch (IOException ioException) {
                        emitter.completeWithError(ioException);
                    }
                }
            });
            
        } catch (Exception e) {
            emitter.completeWithError(e);
        }
        
        return emitter;
    }
    
    /**
     * 转义JSON字符串中的特殊字符
     */
    private String escapeJsonString(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t")
                  .replace("\b", "\\b")
                  .replace("\f", "\\f");
    }
}