package com.gxjy.service.impl;

import com.gxjy.dao.UserMapper;
import com.gxjy.entity.User;
import com.gxjy.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public User getById(Integer userId) {
        return userMapper.selectByPrimaryKey(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAll() {
        return userMapper.selectAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getByPage(int page, int limit, String keyword, Integer roleId) {
        int offset = (page - 1) * limit;
        return userMapper.selectByPage(offset, limit, keyword, roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public int getCount(String keyword, Integer roleId) {
        return userMapper.selectCount(keyword, roleId);
    }

    @Override
    public boolean save(User user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userMapper.insertSelective(user) > 0;
    }

    @Override
    public boolean update(User user) {
        return userMapper.updateByPrimaryKeySelective(user) > 0;
    }

    @Override
    public boolean delete(Integer userId) {
        return userMapper.deleteByPrimaryKey(userId) > 0;
    }

    @Override
    public boolean updateStatus(Integer userId, Integer status) {
        return userMapper.updateStatus(userId, status) > 0;
    }

    @Override
    public boolean updatePassword(Integer userId, String password) {
        String encodedPassword = passwordEncoder.encode(password);
        return userMapper.updatePassword(userId, encodedPassword) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkUsernameExists(String username, Integer excludeUserId) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            return false;
        }
        if (excludeUserId != null) {
            return !user.getUserId().equals(excludeUserId);
        }
        return true;
    }
}
