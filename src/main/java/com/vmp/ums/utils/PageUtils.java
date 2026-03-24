package com.vmp.ums.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import java.io.Serializable;
import java.util.List;
import java.util.function.Supplier;

/**
 * 分页工具类
 */
public class PageUtils {

    /**
     * 启动分页并处理结果。
     *
     * @param <T>         分页数据的类型
     * @param pageNum     页码
     * @param pageSize    每页大小
     * @param dataLoader  一个 Supplier 函数，用于加载数据。它应该返回一个 List<T>。
     * @return 包含分页信息的 JSONObject
     */
    public static <T> PageResult<T> getPageResult(int pageNum, int pageSize, Supplier<List<T>> dataLoader) {
        // 启动 PageHelper 分页
        PageHelper.startPage(pageNum, pageSize);

        // 调用数据加载器获取数据
        List<T> dataList = dataLoader.get();

        // 使用 PageInfo 封装结果
        PageInfo<T> pageInfo = new PageInfo<>(dataList);

        // 返回 PageResult 对象
        return new PageResult<>(pageInfo);
    }

    /**
     * 启动分页并处理结果。
     *
     * @param <T>         分页数据的类型
     * @param pageNum     页码
     * @param pageSize    每页大小
     * @return 包含分页信息的 JSONObject
     */
    public static <T> PageResult<T> getPageResult(int pageNum, int pageSize, List<T> dataList) {
        // 启动 PageHelper 分页
        PageHelper.startPage(pageNum, pageSize);

        // 使用 PageInfo 封装结果
        PageInfo<T> pageInfo = new PageInfo<>(dataList);

        // 返回 PageResult 对象
        return new PageResult<>(pageInfo);
    }
    /**
     * 通用分页结果类，通常作为API的返回体
     *
     * @param <T> 分页数据的类型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL) // 避免返回null值的字段
    public static class PageResult<T> implements Serializable {

        private static final long serialVersionUID = 1L;

        private int pages;
        private long total;
        private int pageSize;
        private int pageNum;
        private List<T> data;

        public PageResult(PageInfo<T> pageInfo) {
            this.pages = pageInfo.getPages();
            this.total = pageInfo.getTotal();
            this.pageSize = pageInfo.getPageSize();
            this.pageNum = pageInfo.getPageNum();
            this.data = pageInfo.getList();
        }

        // Getters and Setters
        public int getPages() {
            return pages;
        }

        public void setPages(int pages) {
            this.pages = pages;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public int getPageSize() {
            return pageSize;
        }

        public void setPageSize(int pageSize) {
            this.pageSize = pageSize;
        }

        public int getPageNum() {
            return pageNum;
        }

        public void setPageNum(int pageNum) {
            this.pageNum = pageNum;
        }

        public List<T> getData() {
            return data;
        }

        public void setData(List<T> data) {
            this.data = data;
        }
    }
}