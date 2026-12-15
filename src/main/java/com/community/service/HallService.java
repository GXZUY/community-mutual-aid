package com.community.service;

import com.community.common.PageResult;
import com.community.dao.DemandOrderDao;
import com.community.dto.OrderQuery;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 任务大厅：列表查询与分页。
 */
public class HallService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;

    private final DemandOrderDao demandOrderDao = new DemandOrderDao();

    public PageResult<Map<String, Object>> page(OrderQuery query) throws SQLException {
        int page = query.getPage() < 1 ? 1 : query.getPage();
        int pageSize = query.getPageSize() < 1 ? DEFAULT_PAGE_SIZE : query.getPageSize();
        if (pageSize > MAX_PAGE_SIZE) {
            pageSize = MAX_PAGE_SIZE;
        }
        query.setPage(page);
        query.setPageSize(pageSize);

        long total = demandOrderDao.countHall(query);
        List<Map<String, Object>> rows = total == 0
                ? Collections.<Map<String, Object>>emptyList()
                : demandOrderDao.findHall(query);
        return PageResult.of(total, page, pageSize, rows);
    }
}
