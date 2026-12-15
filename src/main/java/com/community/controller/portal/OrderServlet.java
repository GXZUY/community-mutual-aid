package com.community.controller.portal;

import com.community.common.JsonUtil;
import com.community.common.Result;
import com.community.dto.LoginUser;
import com.community.dto.OrderCreateRequest;
import com.community.dto.OrderQuery;
import com.community.service.OrderService;
import com.google.gson.JsonSyntaxException;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * /portal/orders
 *   POST → 发布需求（需 resident 角色，JSON 或表单均可）
 *   GET  /portal/orders       → 我的需求（分页，可按 status 过滤）
 *   GET  /portal/orders/{id}  → 工单详情（仅相关用户可看）
 */
public class OrderServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LoginUser loginUser = (LoginUser) req.getSession().getAttribute("LOGIN_USER");
        if (loginUser == null) {
            JsonUtil.write(resp, Result.error(401, "未登录"));
            return;
        }
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || "/".equals(pathInfo)) {
                if (!hasRole(loginUser, "resident")) {
                    JsonUtil.write(resp, Result.error(403, "只有需求方可以查看我的需求"));
                    return;
                }
                JsonUtil.write(resp, Result.success(orderService.myOrders(loginUser, readQuery(req))));
            } else {
                long orderId = parseId(pathInfo);
                JsonUtil.write(resp, Result.success(orderService.detail(loginUser, orderId)));
            }
        } catch (OrderService.NotFoundException e) {
            JsonUtil.write(resp, Result.error(404, e.getMessage()));
        } catch (OrderService.ForbiddenException e) {
            JsonUtil.write(resp, Result.error(403, e.getMessage()));
        } catch (IllegalArgumentException e) {
            JsonUtil.write(resp, Result.error(400, e.getMessage()));
        } catch (Exception e) {
            getServletContext().log("查询工单失败", e);
            JsonUtil.write(resp, Result.error(500, "服务端异常，请稍后再试"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LoginUser loginUser = (LoginUser) req.getSession().getAttribute("LOGIN_USER");
        if (!hasRole(loginUser, "resident")) {
            JsonUtil.write(resp, Result.error(403, "只有需求方可以发布需求"));
            return;
        }
        try {
            OrderCreateRequest body = readBody(req);
            Map<String, Object> data = orderService.publish(loginUser, body);
            JsonUtil.write(resp, Result.success(data));
        } catch (JsonSyntaxException e) {
            JsonUtil.write(resp, Result.error(400, "请求体不是合法 JSON"));
        } catch (IllegalArgumentException e) {
            JsonUtil.write(resp, Result.error(400, e.getMessage()));
        } catch (Exception e) {
            getServletContext().log("发布需求失败", e);
            JsonUtil.write(resp, Result.error(500, "服务端异常，请稍后再试"));
        }
    }

    private OrderCreateRequest readBody(HttpServletRequest req) throws IOException {
        if (JsonUtil.isJson(req)) {
            return JsonUtil.fromJson(req.getReader(), OrderCreateRequest.class);
        }
        OrderCreateRequest body = new OrderCreateRequest();
        body.setDemandType(parseInt(req.getParameter("demandType")));
        body.setUrgency(parseInt(req.getParameter("urgency")));
        body.setPointsReward(parseInt(req.getParameter("pointsReward")));
        body.setSubType(req.getParameter("subType"));
        body.setTitle(req.getParameter("title"));
        body.setDescription(req.getParameter("description"));
        body.setAddress(req.getParameter("address"));
        body.setExpectedTime(req.getParameter("expectedTime"));
        return body;
    }

    private OrderQuery readQuery(HttpServletRequest req) {
        OrderQuery query = new OrderQuery();
        query.setStatus(parseInt(req.getParameter("status")));
        Integer page = parseInt(req.getParameter("page"));
        Integer pageSize = parseInt(req.getParameter("pageSize"));
        query.setPage(page == null ? 1 : page);
        query.setPageSize(pageSize == null ? 10 : pageSize);
        return query;
    }

    private long parseId(String pathInfo) {
        String value = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("工单 ID 不合法");
        }
    }

    private boolean hasRole(LoginUser user, String role) {
        List<String> roleCodes = user == null ? null : user.getRoleCodes();
        return roleCodes != null && roleCodes.contains(role);
    }

    private Integer parseInt(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
