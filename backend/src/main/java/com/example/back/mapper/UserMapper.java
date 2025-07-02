package com.example.back.mapper;

import com.example.back.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户数据访问层
 */
@Mapper
public interface UserMapper {
    
    /**
     * 根据用户名查找用户
     */
    User findByUsername(@Param("username") String username);
    
    /**
     * 根据邮箱查找用户
     */
    User findByEmail(@Param("email") String email);
    
    /**
     * 插入新用户
     */
    int insert(User user);
    
    /**
     * 根据ID查找用户
     */
    User findById(@Param("id") Long id);
    
    /**
     * 更新用户信息
     */
    int updateById(User user);
    
    /**
     * 根据ID删除用户
     */
    int deleteById(@Param("id") Long id);
}