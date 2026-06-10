package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import com.studentmgmt.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TestHelper {

    public static Student build_test_student(String studentNo, String name) {
        Student s = new Student();
        s.setStudentNo(studentNo);
        s.setName(name);
        s.setGender("男");
        s.setAge(20);
        s.setClassName("测试班");
        s.setMajor("测试专业");
        s.setPhone("13900000000");
        s.setEmail("test@example.com");
        s.setAddress("测试地址");
        s.setEnrollmentDate(Date.valueOf("2024-09-01"));
        s.setStatus(1);
        return s;
    }

    public static void cleanup_by_student_no(String studentNo) {
        String sql = "DELETE FROM students WHERE student_no = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentNo);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    public static void cleanup_by_id(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
    }
}
