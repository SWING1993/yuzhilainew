package com.sharker.bean.group;

public class GroupMessage {

    private int groupId;
    private String groupMessageBody;
    private String groupMessageCreateTime;
    private int groupMessageId;

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getGroupMessageBody() {
        return groupMessageBody;
    }

    public void setGroupMessageBody(String groupMessageBody) {
        this.groupMessageBody = groupMessageBody;
    }

    public String getGroupMessageCreateTime() {
        return groupMessageCreateTime;
    }

    public void setGroupMessageCreateTime(String groupMessageCreateTime) {
        this.groupMessageCreateTime = groupMessageCreateTime;
    }

    public int getGroupMessageId() {
        return groupMessageId;
    }

    public void setGroupMessageId(int groupMessageId) {
        this.groupMessageId = groupMessageId;
    }
}
