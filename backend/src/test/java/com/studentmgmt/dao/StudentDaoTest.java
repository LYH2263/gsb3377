package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class StudentDaoTest {

    private StudentDao dao;
    private List<Integer> created_ids;

    @Before
    public void setUp() {
        dao = new StudentDao();
        created_ids = new ArrayList<>();
        TestHelper.cleanup_all_test_data();
    }

    @After
    public void tearDown() {
        TestHelper.delete_by_ids(created_ids);
        TestHelper.cleanup_all_test_data();
    }

    @Test
    public void insert_success() throws Exception {
        Student s = TestHelper.build_student("S001", "测试插入学生");

        boolean result = dao.insert(s);

        assertTrue("插入应返回true", result);

        Map<String, Object> found = dao.findAll("TEST_S001", 1, 10);
        List<?> list = (List<?>) found.get("list");
        assertEquals("应查询到1条记录", 1, list.size());

        Student inserted = (Student) list.get(0);
        assertEquals("TEST_S001", inserted.getStudentNo());
        assertEquals("测试插入学生", inserted.getName());
        assertEquals("男", inserted.getGender());
        assertEquals(Integer.valueOf(20), inserted.getAge());
        assertEquals("测试2401班", inserted.getClassName());
        assertEquals("计算机科学与技术", inserted.getMajor());

        created_ids.add(inserted.getId());
    }

    @Test
    public void insert_duplicate_student_no_fails() throws Exception {
        Student s1 = TestHelper.build_student("DUP001", "重复学号学生1");
        Student s2 = TestHelper.build_student("DUP001", "重复学号学生2");

        boolean first = dao.insert(s1);
        assertTrue("第一次插入应成功", first);

        Map<String, Object> found1 = dao.findAll("TEST_DUP001", 1, 10);
        List<?> list1 = (List<?>) found1.get("list");
        assertEquals(1, list1.size());
        created_ids.add(((Student) list1.get(0)).getId());

        boolean second = dao.insert(s2);
        assertFalse("学号重复时插入应返回false", second);

        Map<String, Object> found2 = dao.findAll("TEST_DUP001", 1, 10);
        List<?> list2 = (List<?>) found2.get("list");
        assertEquals("重复学号不应产生新记录", 1, list2.size());
    }

    @Test
    public void find_all_with_keyword() throws Exception {
        Student s1 = TestHelper.build_student_full("KW001", "关键字学生甲", "男", 20,
                "关键字班", "关键字专业", "15900001001", "kw001@stu.edu.cn",
                "关键字地址", Date.valueOf("2024-09-01"), 1);
        Student s2 = TestHelper.build_student_full("KW002", "普通学生乙", "女", 19,
                "普通班级", "普通专业", "15900001002", "kw002@stu.edu.cn",
                "普通地址", Date.valueOf("2024-09-01"), 1);

        int id1 = TestHelper.insert_directly(s1);
        int id2 = TestHelper.insert_directly(s2);
        if (id1 > 0) created_ids.add(id1);
        if (id2 > 0) created_ids.add(id2);

        Map<String, Object> result_by_name = dao.findAll("关键字学生甲", 1, 10);
        List<?> list_by_name = (List<?>) result_by_name.get("list");
        int total_by_name = (int) result_by_name.get("total");
        assertEquals("按姓名关键字应匹配1条", 1, total_by_name);
        assertEquals(1, list_by_name.size());
        assertEquals("TEST_KW001", ((Student) list_by_name.get(0)).getStudentNo());

        Map<String, Object> result_by_major = dao.findAll("关键字专业", 1, 10);
        List<?> list_by_major = (List<?>) result_by_major.get("list");
        int total_by_major = (int) result_by_major.get("total");
        assertEquals("按专业关键字应匹配1条", 1, total_by_major);
        assertEquals(1, list_by_major.size());

        Map<String, Object> result_by_class = dao.findAll("关键字班", 1, 10);
        List<?> list_by_class = (List<?>) result_by_class.get("list");
        int total_by_class = (int) result_by_class.get("total");
        assertEquals("按班级关键字应匹配1条", 1, total_by_class);
        assertEquals(1, list_by_class.size());

        Map<String, Object> result_by_no = dao.findAll("TEST_KW002", 1, 10);
        List<?> list_by_no = (List<?>) result_by_no.get("list");
        int total_by_no = (int) result_by_no.get("total");
        assertEquals("按学号关键字应匹配1条", 1, total_by_no);
        assertEquals(1, list_by_no.size());
        assertEquals("普通学生乙", ((Student) list_by_no.get(0)).getName());

        Map<String, Object> result_all = dao.findAll(null, 1, 10);
        int total_all = (int) result_all.get("total");
        assertTrue("无关键字时总数应>=2", total_all >= 2);
    }

    @Test
    public void find_by_id_exists() throws Exception {
        Student s = TestHelper.build_student("FID001", "按ID查询学生");
        int inserted_id = TestHelper.insert_directly(s);
        assertTrue("预插入数据应成功，id应>0", inserted_id > 0);
        created_ids.add(inserted_id);

        Student found = dao.findById(inserted_id);

        assertNotNull("存在的ID应返回学生对象", found);
        assertEquals(inserted_id, found.getId().intValue());
        assertEquals("TEST_FID001", found.getStudentNo());
        assertEquals("按ID查询学生", found.getName());
        assertEquals("男", found.getGender());
        assertEquals(Integer.valueOf(20), found.getAge());
    }

    @Test
    public void find_by_id_not_exist() {
        Student found = dao.findById(-999);

        assertNull("不存在的ID应返回null", found);
    }

    @Test
    public void delete_success() throws Exception {
        Student s = TestHelper.build_student("DEL001", "待删除学生");
        int inserted_id = TestHelper.insert_directly(s);
        assertTrue("预插入数据应成功", inserted_id > 0);

        Student before_delete = TestHelper.find_by_id_directly(inserted_id);
        assertNotNull("删除前学生应存在", before_delete);

        boolean result = dao.delete(inserted_id);

        assertTrue("删除应返回true", result);

        Student after_delete = TestHelper.find_by_id_directly(inserted_id);
        assertNull("删除后学生应不存在", after_delete);

        created_ids.remove(Integer.valueOf(inserted_id));
    }
}
