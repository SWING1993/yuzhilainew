package com.sharker.bean.user;

import com.chad.library.adapter.base.entity.MultiItemEntity;

public class DataItem implements MultiItemEntity {
    private String item;
    private String[] childItems;
    private Float[] nums;

    public DataItem(String item) {
        this.item = item;
    }

    public DataItem(String item, String[] childItems) {
        this.item = item;
        this.childItems = childItems;
    }

    public DataItem(String item, String[] childItems, Float[] nums) {
        this(item, childItems);
        this.nums = nums;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public String[] getChildItems() {
        return childItems;
    }

    public void setChildItems(String[] childItems) {
        this.childItems = childItems;
    }

    public Float[] getNums() {
        return nums;
    }

    @Override
    public int getItemType() {
        if (childItems != null) {
            return 1;
        }
        return 0;
    }
}