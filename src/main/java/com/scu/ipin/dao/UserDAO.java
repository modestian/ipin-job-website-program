package com.scu.ipin.dao;

import com.scu.ipin.bean.User;

import java.sql.SQLException;
import java.util.List;

public interface UserDAO {

    // 插入新用户，返回生成的ID
    int insert(User user) throws SQLException;

    // 根据ID删除用户，返回是否成功
    boolean delete(int userId) throws SQLException;

    // 更新用户信息，返回是否成功
    boolean update(User user) throws SQLException;

    // 根据ID查找用户
    User findById(int userId) throws SQLException;

    // 根据邮箱查找用户
    User findByEmail(String email) throws SQLException;

    // 根据姓名查找用户（可能有多个）
    List<User> findByName(String name) throws SQLException;

    // 根据角色查询用户列表
    List<User> findByRole(String role) throws SQLException;

    // 根据状态查询用户列表
    List<User> findByState(String state) throws SQLException;

    // 查询所有用户列表
    List<User> findAll() throws SQLException;

    // 分页查询用户，offset起始位置，limit条数
    List<User> findByPage(int offset, int limit) throws SQLException;

    // 查询用户总数
    int count() throws SQLException;

    // 验证登录，返回匹配用户或null
    User validateLogin(String email, String password) throws SQLException;
}


