package com.community.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * order_status_log：工单状态流水。
 * 只提供写入方法，连接由调用方传入，保证与主表同事务。
 */
public class OrderStatusLogDao {

    public void insert(Connection conn, long orderId, Integer fromStatus, int toStatus,
                       Long operatorId, String action, String remark) throws SQLException {
        String sql = "INSERT INTO order_status_log "
                + "(order_id, from_status, to_status, operator_id, action, remark) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setObject(2, fromStatus);
            ps.setInt(3, toStatus);
            ps.setObject(4, operatorId);
            ps.setString(5, action);
            ps.setString(6, remark);
            ps.executeUpdate();
        }
    }
}
