package com.sharker.bean.user;

import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.sharker.bean.AlbumData;
import com.sharker.bean.LiveColumnData;
import com.sharker.bean.UserData;

import java.util.List;

public class Assemble implements MultiItemEntity {
    //-------------------年卡与直播拼团信息--------------------------
    private LiveColumnData columnInfo;                     //直播信息
    private int purchaseGroupStatus;                   //团购状态 ： -2——已退款，-1——拼团中，1——拼团成功
    private String purchaseGroupCreateTime;      //团购创建时间
    private String purchaseGroupFinishTime;       //支付成功时间
    private String purchaseGroupRefundTime;     //退款完成时间
    private String purchaseGroupId;
    private int productType;
    private VipProductInfo vipProductInfo;           //会员信息
    private AlbumData albumInfo;
    private String expireTime;                              //团到期时间
    private List<UserData> memberList;                //团成员

    public int getProductType() {
        return productType;
    }

    public VipProductInfo getVipProductInfo() {
        return vipProductInfo;
    }

    public LiveColumnData getColumnInfo() {
        return columnInfo;
    }

    public String getPurchaseGroupCreateTime() {
        return purchaseGroupCreateTime;
    }

    public String getPurchaseGroupFinishTime() {
        return purchaseGroupFinishTime;
    }

    public String getPurchaseGroupId() {
        return purchaseGroupId;
    }

    public String getPurchaseGroupRefundTime() {
        return purchaseGroupRefundTime;
    }

    public int getPurchaseGroupStatus() {
        return purchaseGroupStatus;
    }

    public String getExpireTime() {
        return expireTime;
    }

    public List<UserData> getMemberList() {
        return memberList;
    }

    @Override
    public int getItemType() {
        if (productType == 1) {
            return 1;
        } else if (productType == 3 || productType == 4) {
            return 2;
        }
        return -1;
    }

    public AlbumData getAlbumInfo() {
        return albumInfo;
    }

    public static class VipProductInfo {
        private int vipGroupBuyPrice;

        public int getVipGroupBuyPrice() {
            return vipGroupBuyPrice;
        }

    }

}
