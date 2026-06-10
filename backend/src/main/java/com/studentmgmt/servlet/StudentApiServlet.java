package com.studentmgmt.servlet;

import com.studentmgmt.dao.StudentDao;
import com.studentmgmt.model.Result;
import com.studentmgmt.model.Student;
import com.studentmgmt.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.util.Map;
import java.util.regex.Pattern;

@WebServlet("/api/students/*")
public class StudentApiServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(StudentApiServlet.class);
    private final StudentDao studentDao = new StudentDao();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        int page = 1, size = 10;
        try {
            if (req.getParameter("page") != null) page = Integer.parseInt(req.getParameter("page"));
            if (req.getParameter("size") != null) size = Integer.parseInt(req.getParameter("size"));
        } catch (NumberFormatException ignored) {}

        if (page < 1) page = 1;
        if (size < 1 || size > 100) size = 10;

        Map<String, Object> data = studentDao.findAll(keyword, page, size);
        JsonUtil.writeJson(resp, Result.success(data));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student body = JsonUtil.readJson(req, Student.class);
        if (body == null) {
            JsonUtil.writeJson(resp, Result.error("请求参数格式错误"));
            return;
        }

        String error = validateStudent(body, false);
        if (error != null) {
            JsonUtil.writeJson(resp, Result.error(error));
            return;
        }

        if (studentDao.existsByStudentNo(body.getStudentNo().trim())) {
            JsonUtil.writeJson(resp, Result.error("学号已存在"));
            return;
        }

        body.setStudentNo(body.getStudentNo().trim());
        body.setName(body.getName().trim());
        if (body.getStatus() == null) body.setStatus(1);

        if (studentDao.insert(body)) {
            JsonUtil.writeJson(resp, Result.success("新增学生成功", null));
        } else {
            JsonUtil.writeJson(resp, Result.error(500, "新增学生失败"));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student body = JsonUtil.readJson(req, Student.class);
        if (body == null || body.getId() == null) {
            JsonUtil.writeJson(resp, Result.error("请求参数格式错误"));
            return;
        }

        Student existing = studentDao.findById(body.getId());
        if (existing == null) {
            JsonUtil.writeJson(resp, Result.error("学生不存在"));
            return;
        }

        String error = validateStudent(body, true);
        if (error != null) {
            JsonUtil.writeJson(resp, Result.error(error));
            return;
        }

        if (studentDao.existsByStudentNoExcludeId(body.getStudentNo().trim(), body.getId())) {
            JsonUtil.writeJson(resp, Result.error("学号已存在"));
            return;
        }

        body.setStudentNo(body.getStudentNo().trim());
        body.setName(body.getName().trim());
        if (body.getStatus() == null) body.setStatus(existing.getStatus());

        if (studentDao.update(body)) {
            JsonUtil.writeJson(resp, Result.success("更新学生成功", null));
        } else {
            JsonUtil.writeJson(resp, Result.error(500, "更新学生失败"));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            JsonUtil.writeJson(resp, Result.error("请指定要删除的学生ID"));
            return;
        }

        int id;
        try {
            id = Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            JsonUtil.writeJson(resp, Result.error("学生ID格式错误"));
            return;
        }

        Student student = studentDao.findById(id);
        if (student == null) {
            JsonUtil.writeJson(resp, Result.error("学生不存在"));
            return;
        }

        if (studentDao.delete(id)) {
            JsonUtil.writeJson(resp, Result.success("删除学生成功", null));
        } else {
            JsonUtil.writeJson(resp, Result.error(500, "删除学生失败"));
        }
    }

    private String validateStudent(Student s, boolean isUpdate) {
        if (s.getStudentNo() == null || s.getStudentNo().trim().isEmpty()) {
            return "请输入学号";
        }
        if (s.getName() == null || s.getName().trim().isEmpty()) {
            return "请输入姓名";
        }
        if (s.getGender() == null || s.getGender().trim().isEmpty()) {
            return "请选择性别";
        }
        if (!"男".equals(s.getGender()) && !"女".equals(s.getGender())) {
            return "性别只能为男或女";
        }
        if (s.getAge() != null && (s.getAge() < 1 || s.getAge() > 150)) {
            return "年龄范围不合法";
        }
        if (s.getEmail() != null && !s.getEmail().trim().isEmpty()
                && !EMAIL_PATTERN.matcher(s.getEmail().trim()).matches()) {
            return "邮箱格式不正确";
        }
        if (s.getPhone() != null && !s.getPhone().trim().isEmpty()
                && !PHONE_PATTERN.matcher(s.getPhone().trim()).matches()) {
            return "手机号格式不正确";
        }
        return null;
    }
}
