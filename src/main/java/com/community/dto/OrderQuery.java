package com.community.dto;

/**
 * 工单列表查询条件：任务大厅、我的需求、管理端检索共用。
 * 只承载参数，不做业务判断。
 */
public class OrderQuery {

    /** 关键字：标题/描述模糊匹配 */
    private String keyword;
    /** 技能：子类 sub_type 模糊匹配 */
    private String skill;
    /** 服务区域：地址/社区名模糊匹配 */
    private String area;
    private Long communityId;
    private Integer demandType;
    private Integer urgency;
    private Integer status;
    private int page = 1;
    private int pageSize = 10;

    public int getOffset() {
        return (page - 1) * pageSize;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getSkill() {
        return skill;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public Long getCommunityId() {
        return communityId;
    }

    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }

    public Integer getDemandType() {
        return demandType;
    }

    public void setDemandType(Integer demandType) {
        this.demandType = demandType;
    }

    public Integer getUrgency() {
        return urgency;
    }

    public void setUrgency(Integer urgency) {
        this.urgency = urgency;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}
