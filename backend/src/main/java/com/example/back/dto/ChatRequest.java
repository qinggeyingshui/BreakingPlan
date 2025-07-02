package com.example.back.dto;

/**
 * 聊天请求DTO
 */
public class ChatRequest {
    private String message;
    private String hollandCode;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getHollandCode() {
        return hollandCode;
    }

    public void setHollandCode(String hollandCode) {
        this.hollandCode = hollandCode;
    }
}