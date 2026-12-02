package com.community.filter;

import com.community.common.JsonUtil;
import com.community.common.Result;
import com.community.dto.LoginUser;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 登录与角色鉴权：
 *   /portal/*  未登录 → 302 到登录页（与《接口清单》一致）
 *   /admin/*   未登录 → JSON {code:401}；非 staff/admin → JSON {code:403}
 *
 * 细分权限（例如“仅接单志愿者可填服务记录”）在 Service 层再做一次校验，
 * JSP 不作为唯一权限判断。
 */
public class AuthFilter implements Filter {

    private static final String LOGIN_USER = "LOGIN_USER";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String contextPath = req.getContextPath();
        String path = req.getRequestURI().substring(contextPath.length());

        if (isPublic(path, req)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        LoginUser loginUser = session == null ? null : (LoginUser) session.getAttribute(LOGIN_USER);

        if (path.startsWith("/admin/")) {
            if (loginUser == null) {
                JsonUtil.write(resp, Result.error(401, "未登录"));
                return;
            }
            if (!hasAnyRole(loginUser, "staff", "admin")) {
                JsonUtil.write(resp, Result.error(403, "无权限"));
                return;
            }
        } else if (path.startsWith("/portal/")) {
            if (loginUser == null) {
                resp.sendRedirect(contextPath + "/portal/login");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    /** 游客可访问：登录/注册页、任务大厅浏览、活动列表浏览。 */
    private boolean isPublic(String path, HttpServletRequest req) {
        if ("/portal/login".equals(path) || "/portal/register".equals(path)) {
            return true;
        }
        String method = req.getMethod();
        if ("GET".equalsIgnoreCase(method)
                && ("/portal/hall".equals(path) || "/portal/activities".equals(path))) {
            return true;
        }
        return false;
    }

    private boolean hasAnyRole(LoginUser user, String... roles) {
        List<String> roleCodes = user.getRoleCodes();
        if (roleCodes == null) {
            return false;
        }
        for (String role : roles) {
            if (roleCodes.contains(role)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void destroy() {
    }
}
