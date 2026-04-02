package com.sharker.bean.user;

public class SignData {
    private int consecutiveSignInDays;
    private String lastSignInTime;
    private int signInDays;
    private String userId;
    private int userPoints;

    public int getConsecutiveSignInDays() {
        return consecutiveSignInDays;
    }

    public void setConsecutiveSignInDays(int consecutiveSignInDays) {
        this.consecutiveSignInDays = consecutiveSignInDays;
    }

    public String getLastSignInTime() {
        return lastSignInTime;
    }

    public void setLastSignInTime(String lastSignInTime) {
        this.lastSignInTime = lastSignInTime;
    }

    public int getSignInDays() {
        return signInDays;
    }

    public void setSignInDays(int signInDays) {
        this.signInDays = signInDays;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getUserPoints() {
        return userPoints;
    }

    public void setUserPoints(int userPoints) {
        this.userPoints = userPoints;
    }
}
