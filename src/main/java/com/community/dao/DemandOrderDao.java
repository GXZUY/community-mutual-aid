package com.community.dao;

import com.community.common.DBUtil;
import com.community.dto.OrderQuery;
import com.community.entity.DemandOrder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * demand_order 的读取与写入（任务大厅、我的需求、工单详情）。
 * 只做数据访问，不写业务判断。
 */
public class DemandOrderDao {

    /** 大厅只展示：已分流、未接单、未超时的工单 */
    private static final String HALL_WHERE =
            " WHERE o.status = 2 AND o.volunteer_id IS NULL "
                    + "AND (o.timeout_at IS NULL OR o.timeout_at > NOW()) ";

    /** 列表与详情共用的字段：顺带取出需求方、社区、志愿者的姓名 */
    private static final String ORDER_SELECT =
            "SELECT o.id, o.order_no, o.requester_id, u.real_name AS requester_name, "
                    + "o.community_id, c.name AS community_name, o.demand_type, o.sub_type, "
                    + "o.urgency, o.title, o.description, o.address, o.expected_time, "
                    + "o.points_reward, o.dispatch_channel, o.status, o.volunteer_id, "
                    + "o.version, o.created_at, o.accepted_at, o.timeout_at, o.updated_at, "
                    + "v.real_name AS volunteer_name "
                    + "FROM demand_order o "
                    + "LEFT JOIN sys_user u ON u.id = o.requester_id "
                    + "LEFT JOIN sys_user v ON v.id = o.volunteer_id "
                    + "JOIN community c ON c.id = o.community_id";

    public long countHall(OrderQuery query) throws SQLException {
        List<Object> params = new ArrayList<Object>();
        String sql = "SELECT COUNT(*) FROM demand_order o "
                + "JOIN community c ON c.id = o.community_id"
                + HALL_WHERE
                + appendFilter(query, params);
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public List<Map<String, Object>> findHall(OrderQuery query) throws SQLException {
        List<Object> params = new ArrayList<Object>();
        String sql = ORDER_SELECT
                + HALL_WHERE
                + appendFilter(query, params)
                + " ORDER BY o.urgency DESC, o.created_at DESC, o.id DESC LIMIT ?, ?";
        params.add(query.getOffset());
        params.add(query.getPageSize());
        return queryRows(sql, params);
    }

    /** 我的需求：只查本人发布的工单，按状态可选过滤 */
    public long countMine(long requesterId, OrderQuery query) throws SQLException {
        List<Object> params = new ArrayList<Object>();
        params.add(requesterId);
        String sql = "SELECT COUNT(*) FROM demand_order o "
                + "JOIN community c ON c.id = o.community_id"
                + " WHERE o.requester_id = ?"
                + appendFilter(query, params);
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public List<Map<String, Object>> findMine(long requesterId, OrderQuery query) throws SQLException {
        List<Object> params = new ArrayList<Object>();
        params.add(requesterId);
        String sql = ORDER_SELECT
                + " WHERE o.requester_id = ?"
                + appendFilter(query, params)
                + " ORDER BY o.created_at DESC, o.id DESC LIMIT ?, ?";
        params.add(query.getOffset());
        params.add(query.getPageSize());
        return queryRows(sql, params);
    }

    /** 工单详情；不存在返回 null */
    public Map<String, Object> findById(long orderId) throws SQLException {
        String sql = ORDER_SELECT + " WHERE o.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapOrderRow(rs) : null;
            }
        }
    }

    /** 工单状态流水（详情页时间线） */
    public List<Map<String, Object>> findLogs(long orderId) throws SQLException {
        String sql = "SELECT l.id, l.from_status, l.to_status, l.action, l.remark, "
                + "l.created_at, u.real_name AS operator_name "
                + "FROM order_status_log l "
                + "LEFT JOIN sys_user u ON u.id = l.operator_id "
                + "WHERE l.order_id = ? ORDER BY l.id ASC";
        List<Map<String, Object>> logs = new ArrayList<Map<String, Object>>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> log = new LinkedHashMap<String, Object>();
                    log.put("id", rs.getLong("id"));
                    log.put("fromStatus", toInteger(rs, "from_status"));
                    log.put("toStatus", rs.getInt("to_status"));
                    log.put("action", rs.getString("action"));
                    log.put("remark", rs.getString("remark"));
                    log.put("operatorName", rs.getString("operator_name"));
                    log.put("createdAt", rs.getTimestamp("created_at"));
                    logs.add(log);
                }
            }
        }
        return logs;
    }

    /** 发布需求：由调用方传入连接，便于与状态流水同事务。返回自增主键。 */
    public long insert(Connection conn, DemandOrder order) throws SQLException {
        String sql = "INSERT INTO demand_order "
                + "(order_no, requester_id, community_id, demand_type, sub_type, urgency, title, "
                + "description, address, expected_time, points_reward, dispatch_channel, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getOrderNo());
            ps.setLong(2, order.getRequesterId());
            ps.setLong(3, order.getCommunityId());
            ps.setInt(4, order.getDemandType());
            ps.setString(5, order.getSubType());
            ps.setInt(6, order.getUrgency());
            ps.setString(7, order.getTitle());
            ps.setString(8, order.getDescription());
            ps.setString(9, order.getAddress());
            ps.setString(10, order.getExpectedTime());
            ps.setInt(11, order.getPointsReward());
            ps.setInt(12, order.getDispatchChannel());
            ps.setInt(13, order.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    private String appendFilter(OrderQuery query, List<Object> params) {
        StringBuilder filter = new StringBuilder();
        if (query.getKeyword() != null) {
            filter.append(" AND (o.title LIKE ? OR o.description LIKE ?)");
            String like = "%" + query.getKeyword() + "%";
            params.add(like);
            params.add(like);
        }
        if (query.getSkill() != null) {
            filter.append(" AND o.sub_type LIKE ?");
            params.add("%" + query.getSkill() + "%");
        }
        if (query.getArea() != null) {
            filter.append(" AND (o.address LIKE ? OR c.name LIKE ?)");
            String like = "%" + query.getArea() + "%";
            params.add(like);
            params.add(like);
        }
        if (query.getCommunityId() != null) {
            filter.append(" AND o.community_id = ?");
            params.add(query.getCommunityId());
        }
        if (query.getDemandType() != null) {
            filter.append(" AND o.demand_type = ?");
            params.add(query.getDemandType());
        }
        if (query.getUrgency() != null) {
            filter.append(" AND o.urgency = ?");
            params.add(query.getUrgency());
        }
        if (query.getStatus() != null) {
            filter.append(" AND o.status = ?");
            params.add(query.getStatus());
        }
        return filter.toString();
    }

    private List<Map<String, Object>> queryRows(String sql, List<Object> params) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapOrderRow(rs));
                }
            }
        }
        return rows;
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private Map<String, Object> mapOrderRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<String, Object>();
        row.put("id", rs.getLong("id"));
        row.put("orderNo", rs.getString("order_no"));
        row.put("requesterId", rs.getLong("requester_id"));
        row.put("requesterName", rs.getString("requester_name"));
        row.put("communityId", rs.getLong("community_id"));
        row.put("communityName", rs.getString("community_name"));
        row.put("demandType", rs.getInt("demand_type"));
        row.put("subType", rs.getString("sub_type"));
        row.put("urgency", rs.getInt("urgency"));
        row.put("title", rs.getString("title"));
        row.put("description", rs.getString("description"));
        row.put("address", rs.getString("address"));
        row.put("expectedTime", rs.getString("expected_time"));
        row.put("pointsReward", rs.getInt("points_reward"));
        row.put("dispatchChannel", rs.getInt("dispatch_channel"));
        row.put("status", rs.getInt("status"));
        row.put("volunteerId", toLong(rs, "volunteer_id"));
        row.put("volunteerName", rs.getString("volunteer_name"));
        row.put("version", rs.getInt("version"));
        row.put("createdAt", rs.getTimestamp("created_at"));
        row.put("acceptedAt", rs.getTimestamp("accepted_at"));
        row.put("timeoutAt", rs.getTimestamp("timeout_at"));
        row.put("updatedAt", rs.getTimestamp("updated_at"));
        return row;
    }

    private Long toLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    private Integer toInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}