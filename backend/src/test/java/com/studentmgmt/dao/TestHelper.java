package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import com.studentmgmt.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 集成测试辅助类：负责测试数据的构造与清理。
 * 仅供 {@link StudentDaoTest} 使用。
 */
public class TestHelper {

    /** 测试用学号统一前缀，便于精确清理。 */
    public static final String TEST_NO_PREFIX = "TEST_";

    /**
     * 构造一个用于测试的 Student 对象（不写入数据库）。
     */
    public static Student build_student(String studentNo, String name) {
        Student s = new Student();
        s.setStudentNo(studentNo);
        s.setName(name);
        s.setGender("男");
        s.setAge(20);
        s.setClassName("测试班级");
        s.setMajor("计算机科学与技术");
        s.setPhone("13800000000");
        s.setEmail(studentNo + "@test.com");
        s.setAddress("测试地址");
        s.setEnrollmentDate(new Date(System.currentTimeMillis()));
        s.setStatus(1);
        return s;
    }

    /**
     * 删除所有学号以 {@link #TEST_NO_PREFIX} 开头的测试数据。
     */
    public static void clean_test_data() throws SQLException {
        String sql = "DELETE FROM students WHERE student_no LIKE ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, TEST_NO_PREFIX + "%");
            ps.executeUpdate();
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 按学号删除单条测试数据。
     */
    public static void delete_by_student_no(String studentNo) throws SQLException {
        String sql = "DELETE FROM students WHERE student_no = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentNo);
            ps.executeUpdate();
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 通过学号查询数据库中实际生成的自增主键 id。
     */
    public static Integer find_id_by_student_no(String studentNo) throws SQLException {
        String sql = "SELECT id FROM students WHERE student_no = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        java.sql.ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentNo);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return null;
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }
}
