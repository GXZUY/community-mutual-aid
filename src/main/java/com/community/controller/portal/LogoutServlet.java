package com.community.controller.portal;

import com.community.common.JsonUtil;
import com.community.common.Result;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * /portal/logout：销毁 Session。接口约定 POST，GET 也兼容。
 */
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        logout(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        logout(req, resp);
    }

    private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        if (JsonUtil.isJson(req)) {
            JsonUtil.write(resp, Result.success());
        } else {
            resp.sendRedirect(req.getContextPath() + "/portal/login");
        }
    }
}
