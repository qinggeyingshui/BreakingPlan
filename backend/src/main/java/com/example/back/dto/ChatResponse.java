package com.example.back.dto;

/**
 * 聊天响应DTO
 */
public class ChatResponse {
    private String message;
    private boolean success;
    private String errorMessage;

    public ChatResponse() {}

    public ChatResponse(String message, boolean success) {
        this.message = message;
        this.success = success;
    }

    public ChatResponse(String message, boolean success, String errorMessage) {
        this.message = message;
        this.success = success;
        this.errorMessage = errorMessage;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}