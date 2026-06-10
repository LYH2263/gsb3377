package com.studentmgmt.servlet;

import com.studentmgmt.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(urlPatterns = {"/login", "/register", "/dashboard", "/students", "/users", "/profile", ""})
public class PageServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(PageServlet.class);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();

        if (path.equals("/login")) {
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        if (path.equals("/register")) {
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");

        if (path.equals("/users") && !"admin".equals(currentUser.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        switch (path) {
            case "":
            case "/dashboard":
                req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
                break;
            case "/students":
                req.getRequestDispatcher("/WEB-INF/views/students.jsp").forward(req, resp);
                break;
            case "/users":
                req.getRequestDispatcher("/WEB-INF/views/users.jsp").forward(req, resp);
                break;
            case "/profile":
                req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
                break;
            default:
                resp.sendRedirect(req.getContextPath() + "/dashboard");
                break;
        }
    }
}
