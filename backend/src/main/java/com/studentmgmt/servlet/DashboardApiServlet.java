package com.studentmgmt.servlet;

import com.studentmgmt.dao.StudentDao;
import com.studentmgmt.dao.UserDao;
import com.studentmgmt.model.Result;
import com.studentmgmt.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/dashboard")
public class DashboardApiServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(DashboardApiServlet.class);
    private final UserDao userDao = new UserDao();
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userDao.countAll());
        stats.put("totalStudents", studentDao.countAll());
        stats.put("enrolledStudents", studentDao.countByStatus(1));
        stats.put("leftStudents", studentDao.countByStatus(0));
        JsonUtil.writeJson(resp, Result.success(stats));
    }
}
