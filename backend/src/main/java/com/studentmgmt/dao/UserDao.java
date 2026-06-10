package com.studentmgmt.dao;

import com.studentmgmt.model.User;
import com.studentmgmt.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserDao {
    private static final Logger logger = LoggerFactory.getLogger(UserDao.class);

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setNickname(rs.getString("nickname"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getInt("status"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }

    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            logger.error("根据用户名查询用户失败: username={}", username, e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return null;
    }

    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            logger.error("根据ID查询用户失败: id={}", id, e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return null;
    }

    public Map<String, Object> findAll(String keyword, int page, int size) {
        Map<String, Object> result = new HashMap<>();
        List<User> list = new ArrayList<>();
        int total = 0;
        int offset = (page - 1) * size;

        String countSql = "SELECT COUNT(*) FROM users WHERE 1=1";
        String querySql = "SELECT * FROM users WHERE 1=1";

        if (keyword != null && !keyword.trim().isEmpty()) {
            String condition = " AND (username LIKE ? OR nickname LIKE ? OR email LIKE ? OR phone LIKE ?)";
            countSql += condition;
            querySql += condition;
        }
        querySql += " ORDER BY id DESC LIMIT ? OFFSET ?";

        Connection conn = null;
        PreparedStatement countPs = null;
        PreparedStatement queryPs = null;
        ResultSet countRs = null;
        ResultSet queryRs = null;
        try {
            conn = DBUtil.getConnection();
            countPs = conn.prepareStatement(countSql);
            queryPs = conn.prepareStatement(querySql);

            int paramIdx = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String like = "%" + keyword.trim() + "%";
                for (int i = 0; i < 4; i++) {
                    countPs.setString(paramIdx + i, like);
                    queryPs.setString(paramIdx + i, like);
                }
                paramIdx += 4;
            }
            queryPs.setInt(paramIdx, size);
            queryPs.setInt(paramIdx + 1, offset);

            countRs = countPs.executeQuery();
            if (countRs.next()) {
                total = countRs.getInt(1);
            }

            queryRs = queryPs.executeQuery();
            while (queryRs.next()) {
                User user = mapRow(queryRs);
                user.setPassword(null);
                list.add(user);
            }
        } catch (SQLException e) {
            logger.error("查询用户列表失败", e);
        } finally {
            DBUtil.close(queryRs, countRs, queryPs, countPs, conn);
        }

        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        return result;
    }

    public boolean insert(User user) {
        String sql = "INSERT INTO users (username, password, nickname, email, phone, role, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getNickname());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getRole() != null ? user.getRole() : "user");
            ps.setInt(7, user.getStatus() != null ? user.getStatus() : 1);
            int rows = ps.executeUpdate();
            logger.info("新增用户成功: username={}", user.getUsername());
            return rows > 0;
        } catch (SQLException e) {
            logger.error("新增用户失败: username={}", user.getUsername(), e);
        } finally {
            DBUtil.close(ps, conn);
        }
        return false;
    }

    public boolean update(User user) {
        String sql = "UPDATE users SET nickname=?, email=?, phone=?, role=?, status=?, updated_at=NOW() WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, user.getNickname());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getRole());
            ps.setInt(5, user.getStatus());
            ps.setInt(6, user.getId());
            int rows = ps.executeUpdate();
            logger.info("更新用户成功: id={}", user.getId());
            return rows > 0;
        } catch (SQLException e) {
            logger.error("更新用户失败: id={}", user.getId(), e);
        } finally {
            DBUtil.close(ps, conn);
        }
        return false;
    }

    public boolean updateProfile(User user) {
        String sql = "UPDATE users SET nickname=?, email=?, phone=?, updated_at=NOW() WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, user.getNickname());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setInt(4, user.getId());
            int rows = ps.executeUpdate();
            logger.info("更新个人信息成功: id={}", user.getId());
            return rows > 0;
        } catch (SQLException e) {
            logger.error("更新个人信息失败: id={}", user.getId(), e);
        } finally {
            DBUtil.close(ps, conn);
        }
        return false;
    }

    public boolean updatePassword(int userId, String hashedPassword) {
        String sql = "UPDATE users SET password=?, updated_at=NOW() WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, hashedPassword);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            logger.info("修改密码成功: userId={}", userId);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("修改密码失败: userId={}", userId, e);
        } finally {
            DBUtil.close(ps, conn);
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            logger.info("删除用户成功: id={}", id);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("删除用户失败: id={}", id, e);
        } finally {
            DBUtil.close(ps, conn);
        }
        return false;
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("检查用户名是否存在失败: username={}", username, e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return false;
    }

    public boolean existsByUsernameExcludeId(String username, int excludeId) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? AND id != ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setInt(2, excludeId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("检查用户名是否存在失败: username={}, excludeId={}", username, excludeId, e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return false;
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM users";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("统计用户总数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return 0;
    }
}
