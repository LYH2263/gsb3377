package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import com.studentmgmt.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TestHelper {

    public static Student build_test_student(String studentNo, String name) {
        Student s = new Student();
        s.setStudentNo(studentNo);
        s.setName(name);
        s.setGender("男");
        s.setAge(20);
        s.setClassName("计科2301");
        s.setMajor("计算机科学与技术");
        s.setPhone("13800138000");
        s.setEmail("test@example.com");
        s.setAddress("测试地址");
        s.setEnrollmentDate(Date.valueOf("2023-09-01"));
        s.setStatus(1);
        return s;
    }

    public static void delete_by_student_no(String studentNo) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("DELETE FROM students WHERE student_no = ?");
            ps.setString(1, studentNo);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    public static void delete_by_id(int id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("DELETE FROM students WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    public static Integer find_id_by_student_no(String studentNo) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT id FROM students WHERE student_no = ?");
            ps.setString(1, studentNo);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return null;
    }
}
