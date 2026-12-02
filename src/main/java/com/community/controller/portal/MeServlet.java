package com.community.controller.portal;

import com.community.common.JsonUtil;
import com.community.common.Result;
import com.community.dto.LoginUser;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * GET /portal/me：返回当前登录用户和角色。
 */
public class MeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LoginUser loginUser = (LoginUser) req.getSession().getAttribute("LOGIN_USER");
        JsonUtil.write(resp, Result.success(loginUser));
    }
}
