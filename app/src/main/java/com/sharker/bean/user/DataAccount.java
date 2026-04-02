package com.sharker.bean.user;

import android.text.TextUtils;

import com.sharker.util.AppUtil;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/23 15:45
 */
public class DataAccount {
    private String userTel;
    private String userPassword;

    public DataAccount() {
    }

    public DataAccount(String userTel, String userPassword) {
        this.userTel = userTel;
        this.userPassword = userPassword;
    }

    public String getUserTel() {
        return userTel;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public boolean valid() {
        return AppUtil.isPhone(userTel) || !TextUtils.isEmpty(userPassword);
    }
}
