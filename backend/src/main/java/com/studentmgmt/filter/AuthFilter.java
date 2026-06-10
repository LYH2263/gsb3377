package com.studentmgmt.filter;

import com.studentmgmt.model.Result;
import com.studentmgmt.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class AuthFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(AuthFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();

        if (path.startsWith("/static/") || path.equals("/login") || path.equals("/register")
                || path.equals("/api/login") || path.equals("/api/register") || path.equals("/api/logout")
                || path.endsWith(".css") || path.endsWith(".js") || path.endsWith(".ico")
                || path.endsWith(".png") || path.endsWith(".jpg") || path.endsWith(".svg")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            if (path.startsWith("/api/")) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                JsonUtil.writeJson(resp, Result.error(401, "登录已过期，请重新登录"));
            } else {
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
