package com.community.controller.portal;

import com.community.common.JsonUtil;
import com.community.common.Result;
import com.community.dto.LoginRequest;
import com.community.dto.LoginUser;
import com.community.service.UserService;
import com.google.gson.JsonSyntaxException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * /portal/login
 *   GET  → 登录页
 *   POST → 登录（支持 JSON 和表单两种提交）
 */
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        boolean json = JsonUtil.isJson(req);
        try {
            String username;
            String password;
            if (json) {
                LoginRequest body = JsonUtil.fromJson(req.getReader(), LoginRequest.class);
                username = body == null ? null : body.getUsername();
                password = body == null ? null : body.getPassword();
            } else {
                username = req.getParameter("username");
                password = req.getParameter("password");
            }

            LoginUser loginUser = userService.login(username, password);

            // 登录成功后换一个新 Session，避免会话固定攻击
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("LOGIN_USER", loginUser);
            session.setAttribute("ROLE_CODES", loginUser.getRoleCodes());

            if (json) {
                JsonUtil.write(resp, Result.success(loginUser));
            } else {
                resp.sendRedirect(req.getContextPath() + "/portal/home");
            }
        } catch (JsonSyntaxException e) {
            writeFailure(req, resp, json, 400, "请求体不是合法 JSON");
        } catch (IllegalArgumentException e) {
            writeFailure(req, resp, json, 400, e.getMessage());
        } catch (Exception e) {
            getServletContext().log("登录失败", e);
            writeFailure(req, resp, json, 500, "服务端异常");
        }
    }

    private void writeFailure(HttpServletRequest req, HttpServletResponse resp, boolean json,
                              int code, String message) throws ServletException, IOException {
        if (json) {
            JsonUtil.write(resp, Result.error(code, message));
        } else {
            req.setAttribute("error", message);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }
}
