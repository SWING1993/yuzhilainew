package com.sharker.bean.live;

public class CustomMessage {
    private String nickName;
    private String headPic;
    private String cmd;
    private String msg;

    public String getUserName() {
        return nickName;
    }

    public void setUserName(String userName) {
        this.nickName = userName;
    }

    public String getUserAvatar() {
        return headPic;
    }

    public void setUserAvatar(String userAvatar) {
        this.headPic = userAvatar;
    }

    public String getCmd() {
        return cmd;
    }

    public void setCmd(String cmd) {
        this.cmd = cmd;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}