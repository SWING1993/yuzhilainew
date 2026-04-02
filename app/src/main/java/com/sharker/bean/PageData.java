package com.sharker.bean;

import java.util.List;

public class PageData<T> {
    private int current;
    private int size;
    private List<T> records;
    private int total;

    public int getCurrent() {
        return current;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public boolean loadCompleted() {
        return current >= total;
    }
}
