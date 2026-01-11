package com.scu.ipin.util;

import java.util.List;

/**
 * 分页工具类
 */
public class PageUtil {
    private PageUtil() {}

    /**
     * 计算总页数
     * @param totalCount 总记录数
     * @param pageSize 每页条数
     * @return 总页数
     */
    public static int calcTotalPages(int totalCount, int pageSize) {
        if (pageSize <= 0) return 0;
        return (totalCount + pageSize - 1) / pageSize;
    }

    /**
     * 计算当前页的起始索引（数据库limit offset用）
     * @param page 当前页码（从1开始）
     * @param pageSize 每页条数
     * @return 起始索引
     */
    public static int calcOffset(int page, int pageSize) {
        if (page <= 0) page = 1;
        if (pageSize <= 0) pageSize = 10;
        return (page - 1) * pageSize;
    }

    /**
     * 分页结果封装类
     */
    public static class PageResult<T> {
        private int page;         // 当前页码
        private int pageSize;     // 每页条数
        private int totalCount;   // 总记录数
        private int totalPages;   // 总页数
        private List<T> data;     // 当前页数据

        public PageResult(int page, int pageSize, int totalCount, List<T> data) {
            this.page = page;
            this.pageSize = pageSize;
            this.totalCount = totalCount;
            this.totalPages = PageUtil.calcTotalPages(totalCount, pageSize);
            this.data = data;
        }

        // Getter/Setter 省略，可用IDE自动生成
        public int getPage() { return page; }
        public int getPageSize() { return pageSize; }
        public int getTotalCount() { return totalCount; }
        public int getTotalPages() { return totalPages; }
        public List<T> getData() { return data; }
        public void setPage(int page) { this.page = page; }
        public void setPageSize(int pageSize) { this.pageSize = pageSize; }
        public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
        public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
        public void setData(List<T> data) { this.data = data; }
    }
}