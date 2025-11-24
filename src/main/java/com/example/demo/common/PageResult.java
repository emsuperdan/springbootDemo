package com.example.demo.common;

import lombok.Data;

import java.util.List;

@Data
public class PageResult<T> {
    private long total;
    private int pageNum;
    private List<T> list;

    public PageResult(long total, int pageNum, List<T> list) {
        this.total = total;
        this.pageNum = pageNum;
        this.list = list;
    }
}
