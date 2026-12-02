package com.community.entity;

import java.util.Date;

/** 对应表 resident_profile。identity_status: 1需求方 2志愿者 3双重。 */
public class ResidentProfile {

    private Long id;
    private Long userId;
    private Long communityId;
    private Integer identityStatus;
    private Integer certificationStatus;
    private Date createdAt;
    private Date updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getCommunityId() { return communityId; }
    public void setCommunityId(Long communityId) { this.communityId = communityId; }
    public Integer getIdentityStatus() { return identityStatus; }
    public void setIdentityStatus(Integer identityStatus) { this.identityStatus = identityStatus; }
    public Integer getCertificationStatus() { return certificationStatus; }
    public void setCertificationStatus(Integer certificationStatus) { this.certificationStatus = certificationStatus; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
