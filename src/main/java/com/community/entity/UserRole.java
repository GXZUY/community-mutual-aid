package com.community.entity;

import java.util.Date;

/** 对应表 sys_user_role（联合主键 user_id + role_id）。 */
public class UserRole {

    private Long userId;
    private Long roleId;
    private Date createdAt;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
