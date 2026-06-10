package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import com.studentmgmt.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TestHelper {

    private static final String TEST_PREFIX = "TEST_";

    public static Student build_student(String studentNo, String name) {
        Student s = new Student();
        s.setStudentNo(TEST_PREFIX + studentNo);
        s.setName(name);
        s.setGender("男");
        s.setAge(20);
        s.setClassName("测试2401班");
        s.setMajor("计算机科学与技术");
        s.setPhone("15900000001");
        s.setEmail("test@stu.edu.cn");
        s.setAddress("测试地址");
        s.setEnrollmentDate(Date.valueOf("2024-09-01"));
        s.setStatus(1);
        return s;
    }

    public static Student build_student_full(String studentNo, String name, String gender,
                                              Integer age, String className, String major,
                                              String phone, String email, String address,
                                              Date enrollmentDate, Integer status) {
        Student s = new Student();
        s.setStudentNo(TEST_PREFIX + studentNo);
        s.setName(name);
        s.setGender(gender);
        s.setAge(age);
        s.setClassName(className);
        s.setMajor(major);
        s.setPhone(phone);
        s.setEmail(email);
        s.setAddress(address);
        s.setEnrollmentDate(enrollmentDate);
        s.setStatus(status);
        return s;
    }

    public static int insert_directly(Student s) throws SQLException {
        String sql = "INSERT INTO students (student_no, name, gender, age, class_name, major, phone, email, address, enrollment_date, status) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, s.getStudentNo());
            ps.setString(2, s.getName());
            ps.setString(3, s.getGender());
            if (s.getAge() != null) {
                ps.setInt(4, s.getAge());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            ps.setString(5, s.getClassName());
            ps.setString(6, s.getMajor());
            ps.setString(7, s.getPhone());
            ps.setString(8, s.getEmail());
            ps.setString(9, s.getAddress());
            if (s.getEnrollmentDate() != null) {
                ps.setDate(10, s.getEnrollmentDate());
            } else {
                ps.setNull(10, java.sql.Types.DATE);
            }
            ps.setInt(11, s.getStatus() != null ? s.getStatus() : 1);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return -1;
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    public static void delete_by_id(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("清理测试数据失败: id=" + id, e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    public static void delete_by_student_no(String studentNo) {
        String sql = "DELETE FROM students WHERE student_no = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentNo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("清理测试数据失败: studentNo=" + studentNo, e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    public static void delete_by_ids(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Integer id : ids) {
            delete_by_id(id);
        }
    }

    public static void cleanup_all_test_data() {
        String sql = "DELETE FROM students WHERE student_no LIKE '" + TEST_PREFIX + "%'";
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = DBUtil.getConnection();
            stmt = conn.createStatement();
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("批量清理测试数据失败", e);
        } finally {
            DBUtil.close(stmt, conn);
        }
    }

    public static Student find_by_id_directly(int id) throws SQLException {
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
            return null;
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    public static String test_student_no(String suffix) {
        return TEST_PREFIX + suffix;
    }

    public static List<Integer> collect_test_ids() throws SQLException {
        String sql = "SELECT id FROM students WHERE student_no LIKE '" + TEST_PREFIX + "%'";
        List<Integer> ids = new ArrayList<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return ids;
    }
}
