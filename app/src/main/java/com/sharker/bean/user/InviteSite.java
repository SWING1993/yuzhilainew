package com.sharker.bean.user;

import java.util.List;

public class InviteSite {
    private String inviteUrl;
    private List<String> inviteImageList;

    public String getInviteUrl() {
        return inviteUrl;
    }

    public void setInviteUrl(String inviteUrl) {
        this.inviteUrl = inviteUrl;
    }

    public List<String> getInviteImageList() {
        return inviteImageList;
    }

    public void setInviteImageList(List<String> inviteImageList) {
        this.inviteImageList = inviteImageList;
    }
}
