package com.studentmgmt.servlet;

import com.studentmgmt.dao.UserDao;
import com.studentmgmt.model.Result;
import com.studentmgmt.model.User;
import com.studentmgmt.util.JsonUtil;
import com.studentmgmt.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(LoginServlet.class);
    private final UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<String, String> body = JsonUtil.readJson(req, HashMap.class);
        if (body == null) {
            JsonUtil.writeJson(resp, Result.error("请求参数格式错误"));
            return;
        }

        String username = body.get("username");
        String password = body.get("password");

        if (username == null || username.trim().isEmpty()) {
            JsonUtil.writeJson(resp, Result.error("请输入用户名"));
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            JsonUtil.writeJson(resp, Result.error("请输入密码"));
            return;
        }

        User user = userDao.findByUsername(username.trim());
        if (user == null) {
            JsonUtil.writeJson(resp, Result.error("用户名或密码错误"));
            return;
        }

        if (user.getStatus() == 0) {
            JsonUtil.writeJson(resp, Result.error("该账号已被禁用，请联系管理员"));
            return;
        }

        if (!PasswordUtil.verify(password, user.getPassword())) {
            JsonUtil.writeJson(resp, Result.error("用户名或密码错误"));
            return;
        }

        // Auto-upgrade: if password is stored as plain text, hash it with BCrypt
        if (!PasswordUtil.isBCrypt(user.getPassword())) {
            String hashed = PasswordUtil.hash(password);
            userDao.updatePassword(user.getId(), hashed);
            logger.info("已自动升级用户[{}]的密码为BCrypt", user.getUsername());
        }

        HttpSession session = req.getSession(true);
        user.setPassword(null);
        session.setAttribute("currentUser", user);
        session.setMaxInactiveInterval(3600);

        logger.info("用户登录成功: username={}, role={}", user.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole());
        JsonUtil.writeJson(resp, Result.success("登录成功", data));
    }
}
