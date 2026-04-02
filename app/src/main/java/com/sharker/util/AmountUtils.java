package com.sharker.util;

import java.math.BigDecimal;

/**
 * Created by chaohx on 2017/7/13.
 */

public class AmountUtils {

    /**
     * 将分为单位的转换为元 （除100）
     */
    public static String changeF2Y(int amount) {
        return BigDecimal.valueOf(amount).divide(new BigDecimal(100),2,BigDecimal.ROUND_HALF_UP).toString();
    }

    /**
     * 将元为单位的转换为分 （乘100）
     */
    public static String changeY2F(double amount) {
        return BigDecimal.valueOf(amount).multiply(new BigDecimal(100)).toString();
    }

    /**
     * 将元为单位的转换为分 替换小数点，支持以逗号区分的金额
     */
    public static String changeY2F(String amount) {
        String currency = amount.replaceAll("\\\\$|\\\\￥|\\\\,|\\\\¥", "");  //处理包含, ￥ 或者$的金额
        int index = currency.indexOf(".");
        int length = currency.length();
        Long amLong;
        if (index == -1) {
            amLong = Long.valueOf(currency + "00");
        } else if (length - index >= 3) {
            amLong = Long.valueOf((currency.substring(0, index + 3)).replace(".", ""));
        } else if (length - index == 2) {
            amLong = Long.valueOf((currency.substring(0, index + 2)).replace(".", "") + 0);
        } else {
            amLong = Long.valueOf((currency.substring(0, index + 1)).replace(".", "") + "00");
        }
        return amLong.toString();

    }
}
