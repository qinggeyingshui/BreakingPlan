CREATE DATABASE BreakPlan CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE BreakPlan;

CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
                       username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
                       password VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
                       role VARCHAR(20) DEFAULT 'user' COMMENT '用户角色，例如：admin、user',
                       no VARCHAR(50) DEFAULT NULL COMMENT '编号（可选）',
                       email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
                       name VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
                       created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                       updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
