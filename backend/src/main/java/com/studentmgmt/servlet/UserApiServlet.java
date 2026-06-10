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
import java.util.Map;
import java.util.regex.Pattern;

@WebServlet("/api/users/*")
public class UserApiServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(UserApiServlet.class);
    private final UserDao userDao = new UserDao();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    private User getCurrentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (User) session.getAttribute("currentUser") : null;
    }

    private boolean isAdmin(HttpServletRequest req) {
        User user = getCurrentUser(req);
        return user != null && "admin".equals(user.getRole());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            JsonUtil.writeJson(resp, Result.error(403, "无权限访问"));
            return;
        }

        String keyword = req.getParameter("keyword");
        int page = 1, size = 10;
        try {
            if (req.getParameter("page") != null) page = Integer.parseInt(req.getParameter("page"));
            if (req.getParameter("size") != null) size = Integer.parseInt(req.getParameter("size"));
        } catch (NumberFormatException ignored) {}

        if (page < 1) page = 1;
        if (size < 1 || size > 100) size = 10;

        Map<String, Object> data = userDao.findAll(keyword, page, size);
        JsonUtil.writeJson(resp, Result.success(data));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            JsonUtil.writeJson(resp, Result.error(403, "无权限操作"));
            return;
        }

        User body = JsonUtil.readJson(req, User.class);
        if (body == null) {
            JsonUtil.writeJson(resp, Result.error("请求参数格式错误"));
            return;
        }

        if (body.getUsername() == null || body.getUsername().trim().isEmpty()) {
            JsonUtil.writeJson(resp, Result.error("请输入用户名"));
            return;
        }
        if (body.getUsername().trim().length() < 3 || body.getUsername().trim().length() > 20) {
            JsonUtil.writeJson(resp, Result.error("用户名长度需在3-20个字符之间"));
            return;
        }
        if (body.getPassword() == null || body.getPassword().isEmpty()) {
            JsonUtil.writeJson(resp, Result.error("请输入密码"));
            return;
        }
        if (body.getPassword().length() < 6) {
            JsonUtil.writeJson(resp, Result.error("密码长度不能少于6位"));
            return;
        }
        if (body.getEmail() != null && !body.getEmail().trim().isEmpty()
                && !EMAIL_PATTERN.matcher(body.getEmail().trim()).matches()) {
            JsonUtil.writeJson(resp, Result.error("邮箱格式不正确"));
            return;
        }
        if (body.getPhone() != null && !body.getPhone().trim().isEmpty()
                && !PHONE_PATTERN.matcher(body.getPhone().trim()).matches()) {
            JsonUtil.writeJson(resp, Result.error("手机号格式不正确"));
            return;
        }

        if (userDao.existsByUsername(body.getUsername().trim())) {
            JsonUtil.writeJson(resp, Result.error("用户名已存在"));
            return;
        }

        body.setUsername(body.getUsername().trim());
        body.setPassword(PasswordUtil.hash(body.getPassword()));
        if (body.getNickname() == null || body.getNickname().trim().isEmpty()) {
            body.setNickname(body.getUsername());
        }
        if (body.getRole() == null || body.getRole().trim().isEmpty()) {
            body.setRole("user");
        }
        if (body.getStatus() == null) {
            body.setStatus(1);
        }

        if (userDao.insert(body)) {
            JsonUtil.writeJson(resp, Result.success("新增用户成功", null));
        } else {
            JsonUtil.writeJson(resp, Result.error(500, "新增用户失败"));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            JsonUtil.writeJson(resp, Result.error(403, "无权限操作"));
            return;
        }

        User body = JsonUtil.readJson(req, User.class);
        if (body == null || body.getId() == null) {
            JsonUtil.writeJson(resp, Result.error("请求参数格式错误"));
            return;
        }

        User currentUser = getCurrentUser(req);
        User targetUser = userDao.findById(body.getId());
        if (targetUser == null) {
            JsonUtil.writeJson(resp, Result.error("用户不存在"));
            return;
        }

        if (currentUser.getId().equals(body.getId())) {
            if (body.getRole() != null && !body.getRole().equals(currentUser.getRole())) {
                JsonUtil.writeJson(resp, Result.error("不能修改自己的角色"));
                return;
            }
            if (body.getStatus() != null && body.getStatus() == 0) {
                JsonUtil.writeJson(resp, Result.error("不能禁用自己的账号"));
                return;
            }
        }

        if (body.getEmail() != null && !body.getEmail().trim().isEmpty()
                && !EMAIL_PATTERN.matcher(body.getEmail().trim()).matches()) {
            JsonUtil.writeJson(resp, Result.error("邮箱格式不正确"));
            return;
        }
        if (body.getPhone() != null && !body.getPhone().trim().isEmpty()
                && !PHONE_PATTERN.matcher(body.getPhone().trim()).matches()) {
            JsonUtil.writeJson(resp, Result.error("手机号格式不正确"));
            return;
        }

        body.setNickname(body.getNickname() != null ? body.getNickname().trim() : targetUser.getNickname());
        body.setEmail(body.getEmail() != null && !body.getEmail().trim().isEmpty() ? body.getEmail().trim() : null);
        body.setPhone(body.getPhone() != null && !body.getPhone().trim().isEmpty() ? body.getPhone().trim() : null);
        if (body.getRole() == null) body.setRole(targetUser.getRole());
        if (body.getStatus() == null) body.setStatus(targetUser.getStatus());

        if (userDao.update(body)) {
            if (currentUser.getId().equals(body.getId())) {
                currentUser.setNickname(body.getNickname());
                currentUser.setEmail(body.getEmail());
                currentUser.setPhone(body.getPhone());
                req.getSession().setAttribute("currentUser", currentUser);
            }
            JsonUtil.writeJson(resp, Result.success("更新用户成功", null));
        } else {
            JsonUtil.writeJson(resp, Result.error(500, "更新用户失败"));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            JsonUtil.writeJson(resp, Result.error(403, "无权限操作"));
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            JsonUtil.writeJson(resp, Result.error("请指定要删除的用户ID"));
            return;
        }

        int id;
        try {
            id = Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            JsonUtil.writeJson(resp, Result.error("用户ID格式错误"));
            return;
        }

        User currentUser = getCurrentUser(req);
        if (currentUser.getId() == id) {
            JsonUtil.writeJson(resp, Result.error("不能删除自己的账号"));
            return;
        }

        User targetUser = userDao.findById(id);
        if (targetUser == null) {
            JsonUtil.writeJson(resp, Result.error("用户不存在"));
            return;
        }

        if (userDao.delete(id)) {
            JsonUtil.writeJson(resp, Result.success("删除用户成功", null));
        } else {
            JsonUtil.writeJson(resp, Result.error(500, "删除用户失败"));
        }
    }
}
