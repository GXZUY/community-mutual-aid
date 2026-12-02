package com.community.entity;

import java.util.Date;

/** 对应表 activity_signup。status: 1已报名 2已签到 3已取消。 */
public class ActivitySignup {

    private Long id;
    private Long activityId;
    private Long userId;
    private Integer status;
    private Date signupAt;
    private Date checkinAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getSignupAt() { return signupAt; }
    public void setSignupAt(Date signupAt) { this.signupAt = signupAt; }
    public Date getCheckinAt() { return checkinAt; }
    public void setCheckinAt(Date checkinAt) { this.checkinAt = checkinAt; }
}
