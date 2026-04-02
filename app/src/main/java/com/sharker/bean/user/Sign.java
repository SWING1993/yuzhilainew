package com.sharker.bean.user;

import java.util.Date;

public class Sign {
    private boolean isSign;
    private Date time;

    public Sign(boolean isSign, Date time) {
        this.isSign = isSign;
        this.time = time;
    }

    public boolean isSign() {
        return isSign;
    }

    public void setSign(boolean sign) {
        isSign = sign;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }
}
