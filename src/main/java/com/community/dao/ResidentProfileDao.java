package com.community.dao;

import com.community.common.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * resident_profile 的读取：发布需求时需要知道需求方所属社区。
 */
public class ResidentProfileDao {

    public Long findCommunityIdByUserId(long userId) throws SQLException {
        String sql = "SELECT community_id FROM resident_profile WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("community_id");
                }
            }
        }
        return null;
    }
}
