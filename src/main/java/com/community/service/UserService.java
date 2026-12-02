package com.community.service;

import com.community.common.PasswordUtil;
import com.community.dao.UserDao;
import com.community.dto.LoginUser;
import com.community.entity.User;

import java.sql.SQLException;
import java.util.List;

/**
 * 登录业务：校验账号状态、密码，组装 Session 所需的 LoginUser。
 */
public class UserService {

    private final UserDao userDao = new UserDao();

    public LoginUser login(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            throw new IllegalArgumentException("请输入用户名和密码");
        }

        try {
            User user = userDao.findByUsername(username.trim());
            // 用户不存在、已停用、密码错误统一提示，避免暴露账号是否存在
            if (user == null || user.getStatus() == null || user.getStatus() != 1
                    || !PasswordUtil.verify(password, user.getSalt(), user.getPasswordHash())) {
                throw new IllegalArgumentException("用户名或密码错误");
            }
            List<String> roleCodes = userDao.findRoleCodesByUserId(user.getId());
            return new LoginUser(user.getId(), user.getUsername(), user.getRealName(), roleCodes);
        } catch (SQLException e) {
            throw new IllegalStateException("数据库访问失败", e);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
