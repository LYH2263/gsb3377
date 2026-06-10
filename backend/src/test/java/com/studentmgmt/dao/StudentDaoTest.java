package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class StudentDaoTest {

    private StudentDao studentDao;
    private String testStudentNo;

    @Before
    public void setUp() {
        studentDao = new StudentDao();
        testStudentNo = "TEST_" + System.currentTimeMillis();
    }

    @After
    public void tearDown() {
        TestHelper.delete_by_student_no(testStudentNo);
    }

    @Test
    public void insert_success() {
        Student s = TestHelper.build_test_student(testStudentNo, "张三");
        boolean result = studentDao.insert(s);
        assertTrue(result);
        assertTrue(studentDao.existsByStudentNo(testStudentNo));
    }

    @Test
    public void insert_duplicate_student_no_fails() {
        Student s = TestHelper.build_test_student(testStudentNo, "张三");
        boolean first = studentDao.insert(s);
        assertTrue(first);

        Student s2 = TestHelper.build_test_student(testStudentNo, "李四");
        boolean second = studentDao.insert(s2);
        assertFalse(second);
    }

    @Test
    public void find_all_with_keyword() {
        Student s = TestHelper.build_test_student(testStudentNo, "李四");
        studentDao.insert(s);

        Map<String, Object> result = studentDao.findAll(testStudentNo, 1, 10);
        int total = (int) result.get("total");
        @SuppressWarnings("unchecked")
        List<Student> list = (List<Student>) result.get("list");

        assertTrue(total >= 1);
        assertFalse(list.isEmpty());
        boolean found = false;
        for (Student stu : list) {
            if (testStudentNo.equals(stu.getStudentNo())) {
                found = true;
                break;
            }
        }
        assertTrue(found);
    }

    @Test
    public void find_by_id_exists() {
        Student s = TestHelper.build_test_student(testStudentNo, "王五");
        studentDao.insert(s);

        Integer id = TestHelper.find_id_by_student_no(testStudentNo);
        assertNotNull(id);

        Student found = studentDao.findById(id);
        assertNotNull(found);
        assertEquals(testStudentNo, found.getStudentNo());
        assertEquals("王五", found.getName());
    }

    @Test
    public void find_by_id_not_exist() {
        Student found = studentDao.findById(-1);
        assertNull(found);
    }

    @Test
    public void delete_success() {
        Student s = TestHelper.build_test_student(testStudentNo, "赵六");
        studentDao.insert(s);

        Integer id = TestHelper.find_id_by_student_no(testStudentNo);
        assertNotNull(id);

        boolean result = studentDao.delete(id);
        assertTrue(result);
        assertNull(studentDao.findById(id));
    }
}
