package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class StudentDaoTest {

    private StudentDao studentDao;
    private List<String> testStudentNos;

    @Before
    public void setUp() {
        studentDao = new StudentDao();
        testStudentNos = new ArrayList<>();
    }

    @After
    public void tearDown() {
        for (String studentNo : testStudentNos) {
            TestHelper.cleanup_by_student_no(studentNo);
        }
        testStudentNos.clear();
    }

    private void register_cleanup(String studentNo) {
        testStudentNos.add(studentNo);
    }

    private Student find_by_student_no(String studentNo) {
        Map<String, Object> result = studentDao.findAll(studentNo, 1, 1);
        @SuppressWarnings("unchecked")
        List<Student> list = (List<Student>) result.get("list");
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    @Test
    public void insert_success() {
        String studentNo = "TEST_INSERT_001";
        register_cleanup(studentNo);

        Student s = TestHelper.build_test_student(studentNo, "测试插入");
        boolean result = studentDao.insert(s);

        assertTrue(result);

        Student found = find_by_student_no(studentNo);
        assertNotNull(found);
        assertEquals(studentNo, found.getStudentNo());
        assertEquals("测试插入", found.getName());
        assertEquals("男", found.getGender());
        assertEquals(Integer.valueOf(20), found.getAge());
        assertEquals("测试班", found.getClassName());
        assertEquals("测试专业", found.getMajor());
    }

    @Test
    public void insert_duplicate_student_no_fails() {
        String studentNo = "TEST_DUPLICATE_001";
        register_cleanup(studentNo);

        Student s1 = TestHelper.build_test_student(studentNo, "重复测试1");
        boolean result1 = studentDao.insert(s1);
        assertTrue(result1);

        Student s2 = TestHelper.build_test_student(studentNo, "重复测试2");
        boolean result2 = studentDao.insert(s2);
        assertFalse(result2);
    }

    @Test
    public void find_all_with_keyword() {
        String keyword = "关键字测试";
        String studentNo1 = "TEST_KEYWORD_001";
        String studentNo2 = "TEST_KEYWORD_002";
        String studentNo3 = "TEST_KEYWORD_003";
        register_cleanup(studentNo1);
        register_cleanup(studentNo2);
        register_cleanup(studentNo3);

        Student s1 = TestHelper.build_test_student(studentNo1, "关键字测试学生A");
        s1.setMajor("计算机科学与技术");
        studentDao.insert(s1);

        Student s2 = TestHelper.build_test_student(studentNo2, "普通学生B");
        s2.setMajor("关键字测试专业");
        studentDao.insert(s2);

        Student s3 = TestHelper.build_test_student(studentNo3, "普通学生C");
        s3.setMajor("软件工程");
        studentDao.insert(s3);

        Map<String, Object> result = studentDao.findAll(keyword, 1, 10);
        assertNotNull(result);

        @SuppressWarnings("unchecked")
        List<Student> list = (List<Student>) result.get("list");
        int total = (int) result.get("total");

        assertTrue(total >= 2);
        assertTrue(list.size() >= 2);

        boolean foundS1 = false;
        boolean foundS2 = false;
        for (Student s : list) {
            if (studentNo1.equals(s.getStudentNo())) {
                foundS1 = true;
            }
            if (studentNo2.equals(s.getStudentNo())) {
                foundS2 = true;
            }
        }
        assertTrue(foundS1);
        assertTrue(foundS2);
    }

    @Test
    public void find_by_id_exists() {
        String studentNo = "TEST_FINDBYID_001";
        register_cleanup(studentNo);

        Student s = TestHelper.build_test_student(studentNo, "ID查询测试");
        studentDao.insert(s);

        Student inserted = find_by_student_no(studentNo);
        assertNotNull(inserted);
        assertNotNull(inserted.getId());

        Student found = studentDao.findById(inserted.getId());
        assertNotNull(found);
        assertEquals(studentNo, found.getStudentNo());
        assertEquals("ID查询测试", found.getName());
        assertEquals("男", found.getGender());
        assertEquals(Integer.valueOf(20), found.getAge());
    }

    @Test
    public void find_by_id_not_exist() {
        Student found = studentDao.findById(-99999);
        assertNull(found);
    }

    @Test
    public void delete_success() {
        String studentNo = "TEST_DELETE_001";
        register_cleanup(studentNo);

        Student s = TestHelper.build_test_student(studentNo, "删除测试");
        studentDao.insert(s);

        Student inserted = find_by_student_no(studentNo);
        assertNotNull(inserted);
        assertNotNull(inserted.getId());

        boolean result = studentDao.delete(inserted.getId());
        assertTrue(result);

        Student found = studentDao.findById(inserted.getId());
        assertNull(found);
    }
}
