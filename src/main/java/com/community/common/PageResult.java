package com.community.common;

import java.util.List;

/**
 * 分页返回体，格式与《接口清单》一致：
 * { "total": 128, "page": 1, "pageSize": 10, "rows": [] }
 */
public class PageResult<T> {

    private long total;
    private int page;
    private int pageSize;
    private List<T> rows;

    public PageResult() {
    }

    public PageResult(long total, int page, int pageSize, List<T> rows) {
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
        this.rows = rows;
    }

    public static <T> PageResult<T> of(long total, int page, int pageSize, List<T> rows) {
        return new PageResult<T>(total, page, pageSize, rows);
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public List<T> getRows() {
        return rows;
    }

    public void setRows(List<T> rows) {
        this.rows = rows;
    }
}
