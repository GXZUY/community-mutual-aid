package com.community.service;

import com.community.common.DBUtil;
import com.community.common.PageResult;
import com.community.dao.DemandOrderDao;
import com.community.dao.OrderStatusLogDao;
import com.community.dao.ResidentProfileDao;
import com.community.dto.LoginUser;
import com.community.dto.OrderCreateRequest;
import com.community.dto.OrderQuery;
import com.community.entity.DemandOrder;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 需求工单业务：发布需求。
 * 规则：demand_type=1（助老助残）或 urgency=2（紧急）→ 官方派单 channel=1，否则进大厅 channel=2。
 */
public class OrderService {

    private static final int CHANNEL_OFFICIAL = 1;
    private static final int CHANNEL_HALL = 2;
    private static final int STATUS_PENDING_AUDIT = 0;

    private final DemandOrderDao demandOrderDao = new DemandOrderDao();
    private final OrderStatusLogDao orderStatusLogDao = new OrderStatusLogDao();
    private final ResidentProfileDao residentProfileDao = new ResidentProfileDao();
    private final Random random = new Random();

    public Map<String, Object> publish(LoginUser user, OrderCreateRequest body) throws SQLException {
        validate(body);

        Long communityId = residentProfileDao.findCommunityIdByUserId(user.getId());
        if (communityId == null) {
            throw new IllegalArgumentException("请先完善居民档案后再发布需求");
        }

        DemandOrder order = new DemandOrder();
        order.setOrderNo(nextOrderNo());
        order.setRequesterId(user.getId());
        order.setCommunityId(communityId);
        order.setDemandType(body.getDemandType());
        order.setSubType(trimToNull(body.getSubType()));
        order.setUrgency(body.getUrgency());
        order.setTitle(body.getTitle().trim());
        order.setDescription(body.getDescription().trim());
        order.setAddress(trimToNull(body.getAddress()));
        order.setExpectedTime(trimToNull(body.getExpectedTime()));
        order.setPointsReward(body.getPointsReward() == null ? 0 : body.getPointsReward());
        order.setDispatchChannel(dispatchChannelOf(body.getDemandType(), body.getUrgency()));
        order.setStatus(STATUS_PENDING_AUDIT);

        Connection conn = DBUtil.getConnection();
        try {
            conn.setAutoCommit(false);
            long orderId = demandOrderDao.insert(conn, order);
            order.setId(orderId);
            orderStatusLogDao.insert(conn, orderId, null, STATUS_PENDING_AUDIT,
                    user.getId(), "PUBLISH", "需求方发布");
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }

        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("id", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("status", order.getStatus());
        data.put("dispatchChannel", order.getDispatchChannel());
        return data;
    }

    /** 我的需求：只查本人发布的工单 */
    public PageResult<Map<String, Object>> myOrders(LoginUser user, OrderQuery query) throws SQLException {
        int page = query.getPage() < 1 ? 1 : query.getPage();
        int pageSize = query.getPageSize() < 1 ? 10 : query.getPageSize();
        if (pageSize > 50) {
            pageSize = 50;
        }
        query.setPage(page);
        query.setPageSize(pageSize);

        long total = demandOrderDao.countMine(user.getId(), query);
        List<Map<String, Object>> rows = total == 0
                ? Collections.<Map<String, Object>>emptyList()
                : demandOrderDao.findMine(user.getId(), query);
        return PageResult.of(total, page, pageSize, rows);
    }

    /** 工单详情：需求方本人、接单志愿者、staff/admin 可看 */
    public Map<String, Object> detail(LoginUser user, long orderId) throws SQLException {
        if (orderId <= 0) {
            throw new IllegalArgumentException("工单 ID 不合法");
        }
        Map<String, Object> order = demandOrderDao.findById(orderId);
        if (order == null) {
            throw new NotFoundException("工单不存在");
        }
        boolean related = userIdEquals(order.get("requesterId"), user.getId())
                || userIdEquals(order.get("volunteerId"), user.getId())
                || hasRole(user, "staff")
                || hasRole(user, "admin");
        if (!related) {
            throw new ForbiddenException("无权限查看该工单");
        }
        order.put("logs", demandOrderDao.findLogs(orderId));
        return order;
    }

    private boolean userIdEquals(Object id, long userId) {
        return id instanceof Number && ((Number) id).longValue() == userId;
    }

    private boolean hasRole(LoginUser user, String role) {
        return user != null && user.getRoleCodes() != null && user.getRoleCodes().contains(role);
    }

    private int dispatchChannelOf(Integer demandType, Integer urgency) {
        if (demandType == 1 || urgency == 2) {
            return CHANNEL_OFFICIAL;
        }
        return CHANNEL_HALL;
    }

    private void validate(OrderCreateRequest body) {
        if (body == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }
        if (body.getDemandType() == null || body.getDemandType() < 1 || body.getDemandType() > 3) {
            throw new IllegalArgumentException("需求类型不合法（1助老助残/2技能互助/3跑腿代办）");
        }
        if (body.getUrgency() == null || (body.getUrgency() != 1 && body.getUrgency() != 2)) {
            throw new IllegalArgumentException("紧急程度不合法（1普通/2紧急）");
        }
        if (isBlank(body.getTitle()) || body.getTitle().trim().length() < 2 || body.getTitle().trim().length() > 120) {
            throw new IllegalArgumentException("标题长度需在 2–120 字之间");
        }
        if (isBlank(body.getDescription()) || body.getDescription().trim().length() < 5) {
            throw new IllegalArgumentException("需求描述至少 5 个字");
        }
        if (body.getDescription().trim().length() > 2000) {
            throw new IllegalArgumentException("需求描述不能超过 2000 字");
        }
        if (body.getSubType() != null && body.getSubType().trim().length() > 50) {
            throw new IllegalArgumentException("业务子类不能超过 50 字");
        }
        if (body.getAddress() != null && body.getAddress().trim().length() > 255) {
            throw new IllegalArgumentException("服务地址不能超过 255 字");
        }
        if (body.getExpectedTime() != null && body.getExpectedTime().trim().length() > 100) {
            throw new IllegalArgumentException("期望时间不能超过 100 字");
        }
        if (body.getPointsReward() != null && (body.getPointsReward() < 0 || body.getPointsReward() > 500)) {
            throw new IllegalArgumentException("积分奖励需在 0–500 之间");
        }
    }

    private String nextOrderNo() {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int suffix = 100 + random.nextInt(900);
        return "D" + time + suffix;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** 工单不存在，Servlet 映射为 404 */
    public static class NotFoundException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public NotFoundException(String message) {
            super(message);
        }
    }

    /** 无权查看，Servlet 映射为 403 */
    public static class ForbiddenException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public ForbiddenException(String message) {
            super(message);
        }
    }
}
