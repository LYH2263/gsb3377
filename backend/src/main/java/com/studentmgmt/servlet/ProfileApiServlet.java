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
import java.util.regex.Pattern;

@WebServlet("/api/profile/*")
public class ProfileApiServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ProfileApiServlet.class);
    private final UserDao userDao = new UserDao();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    private User getCurrentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (User) session.getAttribute("currentUser") : null;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User sessionUser = getCurrentUser(req);
        if (sessionUser == null) {
            JsonUtil.writeJson(resp, Result.error(401, "请先登录"));
            return;
        }

        User user = userDao.findById(sessionUser.getId());
        if (user == null) {
            JsonUtil.writeJson(resp, Result.error("用户不存在"));
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("email", user.getEmail());
        data.put("phone", user.getPhone());
        data.put("role", user.getRole());
        data.put("status", user.getStatus());
        data.put("createdAt", user.getCreatedAt());
        JsonUtil.writeJson(resp, Result.success(data));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User sessionUser = getCurrentUser(req);
        if (sessionUser == null) {
            JsonUtil.writeJson(resp, Result.error(401, "请先登录"));
            return;
        }

        Map<String, String> body = JsonUtil.readJson(req, HashMap.class);
        if (body == null) {
            JsonUtil.writeJson(resp, Result.error("请求参数格式错误"));
            return;
        }

        String nickname = body.get("nickname");
        String email = body.get("email");
        String phone = body.get("phone");

        if (nickname == null || nickname.trim().isEmpty()) {
            JsonUtil.writeJson(resp, Result.error("昵称不能为空"));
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

        User updateUser = new User();
        updateUser.setId(sessionUser.getId());
        updateUser.setNickname(nickname.trim());
        updateUser.setEmail(email != null && !email.trim().isEmpty() ? email.trim() : null);
        updateUser.setPhone(phone != null && !phone.trim().isEmpty() ? phone.trim() : null);

        if (userDao.updateProfile(updateUser)) {
            sessionUser.setNickname(updateUser.getNickname());
            sessionUser.setEmail(updateUser.getEmail());
            sessionUser.setPhone(updateUser.getPhone());
            req.getSession().setAttribute("currentUser", sessionUser);

            Map<String, Object> data = new HashMap<>();
            data.put("nickname", updateUser.getNickname());
            data.put("email", updateUser.getEmail());
            data.put("phone", updateUser.getPhone());
            JsonUtil.writeJson(resp, Result.success("个人信息更新成功", data));
        } else {
            JsonUtil.writeJson(resp, Result.error(500, "更新失败，请稍后重试"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if ("/password".equals(pathInfo)) {
            changePassword(req, resp);
        } else {
            JsonUtil.writeJson(resp, Result.error(404, "接口不存在"));
        }
    }

    private void changePassword(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User sessionUser = getCurrentUser(req);
        if (sessionUser == null) {
            JsonUtil.writeJson(resp, Result.error(401, "请先登录"));
            return;
        }

        Map<String, String> body = JsonUtil.readJson(req, HashMap.class);
        if (body == null) {
            JsonUtil.writeJson(resp, Result.error("请求参数格式错误"));
            return;
        }

        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        String confirmPassword = body.get("confirmPassword");

        if (oldPassword == null || oldPassword.isEmpty()) {
            JsonUtil.writeJson(resp, Result.error("请输入原密码"));
            return;
        }
        if (newPassword == null || newPassword.isEmpty()) {
            JsonUtil.writeJson(resp, Result.error("请输入新密码"));
            return;
        }
        if (newPassword.length() < 6) {
            JsonUtil.writeJson(resp, Result.error("新密码长度不能少于6位"));
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            JsonUtil.writeJson(resp, Result.error("两次输入的密码不一致"));
            return;
        }

        User dbUser = userDao.findById(sessionUser.getId());
        if (dbUser == null) {
            JsonUtil.writeJson(resp, Result.error("用户不存在"));
            return;
        }

        if (!PasswordUtil.verify(oldPassword, dbUser.getPassword())) {
            JsonUtil.writeJson(resp, Result.error("原密码不正确"));
            return;
        }

        String newHash = PasswordUtil.hash(newPassword);
        if (userDao.updatePassword(sessionUser.getId(), newHash)) {
            logger.info("用户修改密码成功: userId={}", sessionUser.getId());
            JsonUtil.writeJson(resp, Result.success("密码修改成功", null));
        } else {
            JsonUtil.writeJson(resp, Result.error(500, "密码修改失败，请稍后重试"));
        }
    }
}
