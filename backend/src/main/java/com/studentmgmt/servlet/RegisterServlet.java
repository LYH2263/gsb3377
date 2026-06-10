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
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@WebServlet("/api/register")
public class RegisterServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RegisterServlet.class);
    private final UserDao userDao = new UserDao();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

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
        String confirmPassword = body.get("confirmPassword");
        String nickname = body.get("nickname");
        String email = body.get("email");
        String phone = body.get("phone");

        if (username == null || username.trim().isEmpty()) {
            JsonUtil.writeJson(resp, Result.error("请输入用户名"));
            return;
        }
        if (username.trim().length() < 3 || username.trim().length() > 20) {
            JsonUtil.writeJson(resp, Result.error("用户名长度需在3-20个字符之间"));
            return;
        }
        if (password == null || password.isEmpty()) {
            JsonUtil.writeJson(resp, Result.error("请输入密码"));
            return;
        }
        if (password.length() < 6) {
            JsonUtil.writeJson(resp, Result.error("密码长度不能少于6位"));
            return;
        }
        if (!password.equals(confirmPassword)) {
            JsonUtil.writeJson(resp, Result.error("两次输入的密码不一致"));
            return;
        }
        if (email != null && !email.trim().isEmpty() && !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            JsonUtil.writeJson(resp, Result.error("邮箱格式不正确"));
            return;
        }
        if (phone != null && !phone.trim().isEmpty() && !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            JsonUtil.writeJson(resp, Result.error("手机号格式不正确"));
            return;
        }

        if (userDao.existsByUsername(username.trim())) {
            JsonUtil.writeJson(resp, Result.error("用户名已存在"));
            return;
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(PasswordUtil.hash(password));
        user.setNickname(nickname != null && !nickname.trim().isEmpty() ? nickname.trim() : username.trim());
        user.setEmail(email != null && !email.trim().isEmpty() ? email.trim() : null);
        user.setPhone(phone != null && !phone.trim().isEmpty() ? phone.trim() : null);
        user.setRole("user");
        user.setStatus(1);

        if (userDao.insert(user)) {
            logger.info("用户注册成功: username={}", username);
            JsonUtil.writeJson(resp, Result.success("注册成功，请登录", null));
        } else {
            JsonUtil.writeJson(resp, Result.error(500, "注册失败，请稍后重试"));
        }
    }
}
