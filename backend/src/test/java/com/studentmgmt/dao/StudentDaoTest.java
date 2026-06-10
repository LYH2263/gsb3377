package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * StudentDao 集成测试。
 * 直接连接真实数据库（通过 DBUtil.getConnection()），
 * 每个测试方法结束后清理由本测试产生的数据。
 *
 * 注意：测试方法命名采用下划线风格（题目要求）。
 */
public class StudentDaoTest {

    private StudentDao studentDao;

    @Before
    public void set_up() throws Exception {
        studentDao = new StudentDao();
        // 测试开始前先清理可能残留的测试数据
        TestHelper.clean_test_data();
    }

    @After
    public void tear_down() throws Exception {
        // 测试结束后清理本次测试产生的数据
        TestHelper.clean_test_data();
    }

    @Test
    public void insert_success() throws Exception {
        String no = TestHelper.TEST_NO_PREFIX + "0001";
        Student s = TestHelper.build_student(no, "张三");

        boolean ok = studentDao.insert(s);

        assertTrue("插入应成功", ok);
        Integer id = TestHelper.find_id_by_student_no(no);
        assertNotNull("应能根据学号查到 id", id);
    }

    @Test
    public void insert_duplicate_student_no_fail() throws Exception {
        String no = TestHelper.TEST_NO_PREFIX + "0002";
        Student first = TestHelper.build_student(no, "李四");
        assertTrue("首次插入应成功", studentDao.insert(first));

        Student dup = TestHelper.build_student(no, "李四副本");
        boolean ok = studentDao.insert(dup);

        assertFalse("学号重复时应插入失败", ok);
    }

    @Test
    public void find_all_with_keyword() throws Exception {
        String no1 = TestHelper.TEST_NO_PREFIX + "K001";
        String no2 = TestHelper.TEST_NO_PREFIX + "K002";
        studentDao.insert(TestHelper.build_student(no1, "关键字甲"));
        studentDao.insert(TestHelper.build_student(no2, "关键字乙"));

        Map<String, Object> result = studentDao.findAll(TestHelper.TEST_NO_PREFIX + "K", 1, 10);

        assertNotNull(result);
        Object total = result.get("total");
        assertNotNull(total);
        assertTrue("关键字命中数量应 >= 2", ((Integer) total) >= 2);

        @SuppressWarnings("unchecked")
        List<Student> list = (List<Student>) result.get("list");
        assertNotNull(list);
        boolean foundNo1 = false;
        boolean foundNo2 = false;
        for (Student s : list) {
            if (no1.equals(s.getStudentNo())) {
                foundNo1 = true;
            }
            if (no2.equals(s.getStudentNo())) {
                foundNo2 = true;
            }
        }
        assertTrue("结果应包含 no1", foundNo1);
        assertTrue("结果应包含 no2", foundNo2);
    }

    @Test
    public void find_by_id_success() throws Exception {
        String no = TestHelper.TEST_NO_PREFIX + "F001";
        assertTrue(studentDao.insert(TestHelper.build_student(no, "查找成功")));
        Integer id = TestHelper.find_id_by_student_no(no);
        assertNotNull(id);

        Student found = studentDao.findById(id);

        assertNotNull("应能查询到对应学生", found);
        assertEquals(no, found.getStudentNo());
        assertEquals("查找成功", found.getName());
    }

    @Test
    public void find_by_id_not_exist() {
        // 使用一个非常大的 id，认为其在测试库中不存在
        Student found = studentDao.findById(Integer.MAX_VALUE);

        assertNull("不存在的 id 应返回 null", found);
    }

    @Test
    public void delete_success() throws Exception {
        String no = TestHelper.TEST_NO_PREFIX + "D001";
        assertTrue(studentDao.insert(TestHelper.build_student(no, "待删除")));
        Integer id = TestHelper.find_id_by_student_no(no);
        assertNotNull(id);

        boolean ok = studentDao.delete(id);

        assertTrue("删除应成功", ok);
        assertNull("删除后再查应为空", studentDao.findById(id));
    }
}
