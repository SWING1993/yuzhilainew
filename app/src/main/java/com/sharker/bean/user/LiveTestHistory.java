package com.sharker.bean.user;

public class LiveTestHistory {
    private String createTime;
    private String historyScoreUrl;
    private int id;
    private int quizId;
    private String quizTitle;
    private int score;
    private String userId;

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getHistoryScoreUrl() {
        return historyScoreUrl;
    }

    public void setHistoryScoreUrl(String historyScoreUrl) {
        this.historyScoreUrl = historyScoreUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getQuizId() {
        return quizId;
    }

    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }

    public String getQuizTitle() {
        return quizTitle;
    }

    public void setQuizTitle(String quizTitle) {
        this.quizTitle = quizTitle;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

}
