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
 * demand_order 的读取（任务大厅）。
 * 只做数据访问，不写业务判断。
 */
public class DemandOrderDao {

    /** 大厅只展示：已分流、未接单、未超时的工单 */
    private static final String HALL_WHERE =
            " WHERE o.status = 2 AND o.volunteer_id IS NULL "
                    + "AND (o.timeout_at IS NULL OR o.timeout_at > NOW()) ";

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
        String sql = "SELECT o.id, o.order_no, o.requester_id, u.real_name AS requester_name, "
                + "o.community_id, c.name AS community_name, o.demand_type, o.sub_type, "
                + "o.urgency, o.title, o.description, o.address, o.expected_time, "
                + "o.points_reward, o.dispatch_channel, o.status, o.version, o.created_at "
                + "FROM demand_order o "
                + "LEFT JOIN sys_user u ON u.id = o.requester_id "
                + "JOIN community c ON c.id = o.community_id"
                + HALL_WHERE
                + appendFilter(query, params)
                + " ORDER BY o.urgency DESC, o.created_at DESC, o.id DESC LIMIT ?, ?";
        params.add(query.getOffset());
        params.add(query.getPageSize());

        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapHallRow(rs));
                }
            }
        }
        return rows;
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
        return filter.toString();
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private Map<String, Object> mapHallRow(ResultSet rs) throws SQLException {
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
        row.put("version", rs.getInt("version"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        row.put("createdAt", createdAt);
        return row;
    }
}
