package com.studentmgmt.servlet;

import com.studentmgmt.model.Result;
import com.studentmgmt.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(urlPatterns = {"/logout", "/api/logout"})
public class LogoutServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(LogoutServlet.class);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object user = session.getAttribute("currentUser");
            if (user != null) {
                logger.info("用户退出登录");
            }
            session.invalidate();
        }

        String path = req.getServletPath();
        if ("/api/logout".equals(path)) {
            JsonUtil.writeJson(resp, Result.success("退出成功", null));
        } else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }
}
