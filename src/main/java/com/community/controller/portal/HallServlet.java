package com.community.controller.portal;

import com.community.common.JsonUtil;
import com.community.common.Result;
import com.community.dto.OrderQuery;
import com.community.service.HallService;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * GET /portal/hall：任务大厅列表（游客可访问，AuthFilter 已放行 GET）。
 * 参数：keyword / skill / area / communityId / demandType / urgency / page / pageSize。
 */
public class HallServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final HallService hallService = new HallService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        OrderQuery query = new OrderQuery();
        query.setKeyword(trim(req.getParameter("keyword")));
        query.setSkill(trim(req.getParameter("skill")));
        query.setArea(trim(req.getParameter("area")));
        query.setCommunityId(parseLong(req.getParameter("communityId")));
        query.setDemandType(parseInt(req.getParameter("demandType")));
        query.setUrgency(parseInt(req.getParameter("urgency")));

        Integer page = parseInt(req.getParameter("page"));
        if (page != null) {
            query.setPage(page);
        }
        Integer pageSize = parseInt(req.getParameter("pageSize"));
        if (pageSize != null) {
            query.setPageSize(pageSize);
        }

        try {
            JsonUtil.write(resp, Result.success(hallService.page(query)));
        } catch (SQLException e) {
            log("任务大厅查询失败", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonUtil.write(resp, Result.error(500, "服务器繁忙，请稍后再试"));
        }
    }

    private static String trim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static Integer parseInt(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Long parseLong(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
