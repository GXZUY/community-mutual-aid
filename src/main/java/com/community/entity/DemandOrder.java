package com.community.entity;

import java.util.Date;

/**
 * 对应表 demand_order。
 * status: 0待审核 1审核通过 2已分流 3已接单 4服务中 5待评价 6待回访 7已完成 8已取消。
 * version 为乐观锁版本号。
 */
public class DemandOrder {

    private Long id;
    private String orderNo;
    private Long requesterId;
    private Long communityId;
    private Integer demandType;
    private String subType;
    private Integer urgency;
    private String title;
    private String description;
    private String address;
    private String expectedTime;
    private Integer pointsReward;
    private Integer dispatchChannel;
    private Integer status;
    private Long volunteerId;
    private Date acceptedAt;
    private Date timeoutAt;
    private Integer version;
    private Date createdAt;
    private Date updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getRequesterId() { return requesterId; }
    public void setRequesterId(Long requesterId) { this.requesterId = requesterId; }
    public Long getCommunityId() { return communityId; }
    public void setCommunityId(Long communityId) { this.communityId = communityId; }
    public Integer getDemandType() { return demandType; }
    public void setDemandType(Integer demandType) { this.demandType = demandType; }
    public String getSubType() { return subType; }
    public void setSubType(String subType) { this.subType = subType; }
    public Integer getUrgency() { return urgency; }
    public void setUrgency(Integer urgency) { this.urgency = urgency; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getExpectedTime() { return expectedTime; }
    public void setExpectedTime(String expectedTime) { this.expectedTime = expectedTime; }
    public Integer getPointsReward() { return pointsReward; }
    public void setPointsReward(Integer pointsReward) { this.pointsReward = pointsReward; }
    public Integer getDispatchChannel() { return dispatchChannel; }
    public void setDispatchChannel(Integer dispatchChannel) { this.dispatchChannel = dispatchChannel; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Long getVolunteerId() { return volunteerId; }
    public void setVolunteerId(Long volunteerId) { this.volunteerId = volunteerId; }
    public Date getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(Date acceptedAt) { this.acceptedAt = acceptedAt; }
    public Date getTimeoutAt() { return timeoutAt; }
    public void setTimeoutAt(Date timeoutAt) { this.timeoutAt = timeoutAt; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
