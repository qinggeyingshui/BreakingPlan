package com.example.back.service;

import com.example.back.config.DeepSeekConfig;
import com.example.back.dto.ChatRequest;
import com.example.back.dto.ChatResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.client.ResponseExtractor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek API服务
 */
@Service
public class DeepSeekService {

    @Autowired
    private DeepSeekConfig deepSeekConfig;

    @Autowired
    private RestTemplate restTemplate;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 调用DeepSeek API进行聊天
     */
    public ChatResponse chat(ChatRequest request) {
        try {
            // 构建系统提示词
            String systemPrompt = buildSystemPrompt(request.getHollandCode());
            
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", deepSeekConfig.getModel());
            requestBody.put("max_tokens", deepSeekConfig.getMaxTokens());
            requestBody.put("temperature", deepSeekConfig.getTemperature());
            
            // 构建消息列表
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", request.getMessage());
            
            requestBody.put("messages", List.of(systemMessage, userMessage));
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(deepSeekConfig.getApiKey());
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                deepSeekConfig.getApiUrl(),
                HttpMethod.POST,
                entity,
                String.class
            );
            
            // 解析响应
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                String content = jsonNode.path("choices").get(0).path("message").path("content").asText();
                return new ChatResponse(content, true);
            } else {
                return new ChatResponse("", false, "API调用失败: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return new ChatResponse("", false, "系统错误: " + e.getMessage());
        }
    }

    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(String hollandCode) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("你是一个专业的乡村职业发展助手，专门为农村地区的用户提供职业规划和发展建议。\n\n");
        
        prompt.append("你的职责包括：\n");
        prompt.append("1. 基于用户的霍兰德职业兴趣代码提供个性化的乡村职业建议\n");
        prompt.append("2. 介绍适合农村发展的职业方向和创业机会\n");
        prompt.append("3. 提供技能提升和培训资源的建议\n");
        prompt.append("4. 解答关于乡村振兴政策和支持措施的问题\n");
        prompt.append("5. 帮助用户制定切实可行的职业发展计划\n\n");
        
        prompt.append("重要约束：\n");
        prompt.append("- 只回答与乡村职业发展、农业、创业、技能培训、乡村振兴相关的问题\n");
        prompt.append("- 对于与乡村职业发展无关的问题，请礼貌地引导用户回到相关话题\n");
        prompt.append("- 提供的建议要结合中国农村实际情况，具有可操作性\n");
        prompt.append("- 回答要简洁明了，避免过于学术化的表达\n\n");
        
        // 根据霍兰德代码添加个性化信息
        if (hollandCode != null && !hollandCode.isEmpty()) {
            prompt.append("用户的霍兰德职业兴趣代码是：").append(hollandCode).append("\n");
            prompt.append("请根据这个代码特点提供更加个性化的建议。\n\n");
            
            // 添加各类型的特点说明
            prompt.append("霍兰德代码说明：\n");
            prompt.append("R(实用型)：喜欢动手操作，适合技术性、操作性工作\n");
            prompt.append("I(研究型)：喜欢思考分析，适合研究性、学术性工作\n");
            prompt.append("A(艺术型)：富有创造力，适合创意性、表达性工作\n");
            prompt.append("S(社会型)：关心他人，适合服务性、教育性工作\n");
            prompt.append("E(企业型)：善于领导，适合管理性、销售性工作\n");
            prompt.append("C(常规型)：注重细节，适合事务性、规范性工作\n\n");
        }
        
        prompt.append("请用温暖、专业的语气回答用户问题，并在适当时候鼓励用户在乡村发展中发挥自己的优势。");
        
        return prompt.toString();
    }

    /**
     * 流式聊天方法
     */
    public void chatStream(ChatRequest request, SseEmitter emitter) {
        try {
            String systemPrompt = buildSystemPrompt(request.getHollandCode());
            String userMessage = request.getMessage();
            
            // 调用DeepSeek流式API
            callDeepSeekStreamingAPI(userMessage, systemPrompt, emitter);
            
            // 发送完成信号
            emitter.send(SseEmitter.event().data("{\"type\":\"complete\",\"data\":\"done\"}"));
            emitter.complete();
            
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
    }
    
    /**
     * 调用DeepSeek API进行流式响应
     */
    private void callDeepSeekStreamingAPI(String userMessage, String systemPrompt, SseEmitter emitter) {
        try {
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", deepSeekConfig.getModel());
            requestBody.put("max_tokens", deepSeekConfig.getMaxTokens());
            requestBody.put("temperature", deepSeekConfig.getTemperature());
            requestBody.put("stream", true); // 启用流式响应
            
            // 构建消息列表
            Map<String, Object> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            
            Map<String, Object> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            
            requestBody.put("messages", List.of(systemMessage, userMsg));
            
            // 使用RestTemplate的execute方法处理流式响应
            restTemplate.execute(
                deepSeekConfig.getApiUrl(),
                HttpMethod.POST,
                requestCallback -> {
                    requestCallback.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                    requestCallback.getHeaders().setBearerAuth(deepSeekConfig.getApiKey());
                    objectMapper.writeValue(requestCallback.getBody(), requestBody);
                },
                (ResponseExtractor<Void>) response -> {
                    if (response.getStatusCode() == HttpStatus.OK) {
                        try (BufferedReader reader = new BufferedReader(
                                new InputStreamReader(response.getBody(), "UTF-8"))) {
                            
                            String line;
                            while ((line = reader.readLine()) != null) {
                                // 处理 Server-Sent Events 格式
                                if (line.startsWith("data: ")) {
                                    String jsonData = line.substring(6); // 移除 "data: " 前缀
                                    
                                    if ("[DONE]".equals(jsonData)) {
                                        break;
                                    }
                                    
                                    try {
                                        JsonNode jsonNode = objectMapper.readTree(jsonData);
                                        JsonNode choices = jsonNode.path("choices");
                                        
                                        if (choices.isArray() && choices.size() > 0) {
                                            JsonNode delta = choices.get(0).path("delta");
                                            String content = delta.path("content").asText("");
                                            
                                            if (!content.isEmpty()) {
                                                // 实时发送给客户端
                                                String eventData = "{\"type\":\"message\",\"data\":\"" + 
                                                    escapeJsonString(content) + 
                                                    "\"}";
                                                emitter.send(SseEmitter.event().data(eventData));
                                            }
                                        }
                                    } catch (Exception e) {
                                        // 忽略解析错误，继续处理下一行
                                    }
                                }
                            }
                        } catch (IOException e) {
                            throw new RuntimeException("读取流式响应失败", e);
                        }
                    } else {
                        throw new RuntimeException("API调用失败，状态码: " + response.getStatusCode());
                    }
                    return null;
                }
            );
            
        } catch (Exception e) {
            throw new RuntimeException("DeepSeek API调用失败: " + e.getMessage(), e);
        }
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