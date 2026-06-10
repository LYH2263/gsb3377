package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import com.studentmgmt.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentDao {
    private static final Logger logger = LoggerFactory.getLogger(StudentDao.class);

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentNo(rs.getString("student_no"));
        s.setName(rs.getString("name"));
        s.setGender(rs.getString("gender"));
        s.setAge(rs.getObject("age") != null ? rs.getInt("age") : null);
        s.setClassName(rs.getString("class_name"));
        s.setMajor(rs.getString("major"));
        s.setPhone(rs.getString("phone"));
        s.setEmail(rs.getString("email"));
        s.setAddress(rs.getString("address"));
        s.setEnrollmentDate(rs.getDate("enrollment_date"));
        s.setStatus(rs.getInt("status"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        s.setUpdatedAt(rs.getTimestamp("updated_at"));
        return s;
    }

    public Map<String, Object> findAll(String keyword, int page, int size) {
        Map<String, Object> result = new HashMap<>();
        List<Student> list = new ArrayList<>();
        int total = 0;
        int offset = (page - 1) * size;

        String countSql = "SELECT COUNT(*) FROM students WHERE 1=1";
        String querySql = "SELECT * FROM students WHERE 1=1";

        if (keyword != null && !keyword.trim().isEmpty()) {
            String condition = " AND (student_no LIKE ? OR name LIKE ? OR class_name LIKE ? OR major LIKE ? OR phone LIKE ?)";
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
                for (int i = 0; i < 5; i++) {
                    countPs.setString(paramIdx + i, like);
                    queryPs.setString(paramIdx + i, like);
                }
                paramIdx += 5;
            }
            queryPs.setInt(paramIdx, size);
            queryPs.setInt(paramIdx + 1, offset);

            countRs = countPs.executeQuery();
            if (countRs.next()) {
                total = countRs.getInt(1);
            }

            queryRs = queryPs.executeQuery();
            while (queryRs.next()) {
                list.add(mapRow(queryRs));
            }
        } catch (SQLException e) {
            logger.error("查询学生列表失败", e);
        } finally {
            DBUtil.close(queryRs, countRs, queryPs, countPs, conn);
        }

        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        return result;
    }

    public Student findById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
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
            logger.error("根据ID查询学生失败: id={}", id, e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return null;
    }

    public boolean insert(Student s) {
        String sql = "INSERT INTO students (student_no, name, gender, age, class_name, major, phone, email, address, enrollment_date, status) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, s.getStudentNo());
            ps.setString(2, s.getName());
            ps.setString(3, s.getGender());
            if (s.getAge() != null) { ps.setInt(4, s.getAge()); } else { ps.setNull(4, Types.INTEGER); }
            ps.setString(5, s.getClassName());
            ps.setString(6, s.getMajor());
            ps.setString(7, s.getPhone());
            ps.setString(8, s.getEmail());
            ps.setString(9, s.getAddress());
            if (s.getEnrollmentDate() != null) { ps.setDate(10, s.getEnrollmentDate()); } else { ps.setNull(10, Types.DATE); }
            ps.setInt(11, s.getStatus() != null ? s.getStatus() : 1);
            int rows = ps.executeUpdate();
            logger.info("新增学生成功: studentNo={}", s.getStudentNo());
            return rows > 0;
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate")) {
                logger.warn("学号已存在: studentNo={}", s.getStudentNo());
            } else {
                logger.error("新增学生失败: studentNo={}", s.getStudentNo(), e);
            }
        } finally {
            DBUtil.close(ps, conn);
        }
        return false;
    }

    public boolean update(Student s) {
        String sql = "UPDATE students SET student_no=?, name=?, gender=?, age=?, class_name=?, major=?, phone=?, email=?, address=?, enrollment_date=?, status=?, updated_at=NOW() WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, s.getStudentNo());
            ps.setString(2, s.getName());
            ps.setString(3, s.getGender());
            if (s.getAge() != null) { ps.setInt(4, s.getAge()); } else { ps.setNull(4, Types.INTEGER); }
            ps.setString(5, s.getClassName());
            ps.setString(6, s.getMajor());
            ps.setString(7, s.getPhone());
            ps.setString(8, s.getEmail());
            ps.setString(9, s.getAddress());
            if (s.getEnrollmentDate() != null) { ps.setDate(10, s.getEnrollmentDate()); } else { ps.setNull(10, Types.DATE); }
            ps.setInt(11, s.getStatus() != null ? s.getStatus() : 1);
            ps.setInt(12, s.getId());
            int rows = ps.executeUpdate();
            logger.info("更新学生成功: id={}", s.getId());
            return rows > 0;
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate")) {
                logger.warn("学号已存在: studentNo={}", s.getStudentNo());
            } else {
                logger.error("更新学生失败: id={}", s.getId(), e);
            }
        } finally {
            DBUtil.close(ps, conn);
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            logger.info("删除学生成功: id={}", id);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("删除学生失败: id={}", id, e);
        } finally {
            DBUtil.close(ps, conn);
        }
        return false;
    }

    public boolean existsByStudentNo(String studentNo) {
        String sql = "SELECT COUNT(*) FROM students WHERE student_no = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentNo);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("检查学号是否存在失败: studentNo={}", studentNo, e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return false;
    }

    public boolean existsByStudentNoExcludeId(String studentNo, int excludeId) {
        String sql = "SELECT COUNT(*) FROM students WHERE student_no = ? AND id != ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentNo);
            ps.setInt(2, excludeId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("检查学号是否存在失败: studentNo={}, excludeId={}", studentNo, excludeId, e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return false;
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM students";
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
            logger.error("统计学生总数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return 0;
    }

    public int countByStatus(int status) {
        String sql = "SELECT COUNT(*) FROM students WHERE status = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("按状态统计学生失败: status={}", status, e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return 0;
    }
}
