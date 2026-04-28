package com.gxjy.service;

import com.gxjy.entity.User;
import java.util.List;

public interface UserService {
    User getById(Integer userId);
    
    User getByUsername(String username);
    
    List<User> getAll();
    
    List<User> getByPage(int page, int limit, String keyword, Integer roleId);
    
    int getCount(String keyword, Integer roleId);
    
    boolean save(User user);
    
    boolean update(User user);
    
    boolean delete(Integer userId);
    
    boolean updateStatus(Integer userId, Integer status);
    
    boolean updatePassword(Integer userId, String password);
    
    boolean checkUsernameExists(String username, Integer excludeUserId);
}
