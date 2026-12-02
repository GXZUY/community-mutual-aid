package com.community.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 放入 Session 的登录用户信息。
 * Session key 与《接口清单》一致：LOGIN_USER。
 * 结构：{id, username, realName, roleCodes:[...]}
 */
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String realName;
    private List<String> roleCodes;

    public LoginUser() {
    }

    public LoginUser(Long id, String username, String realName, List<String> roleCodes) {
        this.id = id;
        this.username = username;
        this.realName = realName;
        this.roleCodes = roleCodes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public List<String> getRoleCodes() {
        return roleCodes;
    }

    public void setRoleCodes(List<String> roleCodes) {
        this.roleCodes = roleCodes;
    }
}
