package com.sharker.bean.user;

import java.util.ArrayList;
import java.util.List;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/26 17:19
 */
public class StoreData {
    //首次体验客人数
    private Integer firstExperienceNum;
    //多次体验客人数
    private Integer multipleExperienceNum;
    //增效客人数-增效
    private Integer synergyNumByVip;
    //增效客人数-升卡
    private Integer synergyNumByUpCard;
    //护理实耗
    private Integer servicePerformance;
    //护理客流
    private Integer serviceNum;
    //达标客流
    private Integer serviceStandardsNum;
    //平均单次护理实耗
    private Integer avgServicePerformance;
    //实耗项目数
    private Integer paidItemNum;
    //赠送项目数-老客
    private Integer freeItemNumForVip;
    //赠送项目数-新客
    private Integer freeItemNumForNonVip;
    //基础新客
    private Integer basePerformanceByNonVip;
    //家居业绩
    private Integer basePerformanceByProduct;
    //基础业绩
    private Integer basePerformanceByVip;
    //合作业绩-店内
    private Integer cooPerformanceByInner;
    //合作业绩-店外
    private Integer cooPerformanceByOuter;
    //到店会员数
    private Integer regularVipNum;
    //活跃会员数
    private Integer activeVipNum;
    //合作业绩
    private Integer cooPerformance;
    //赠送项目数
    private Integer freeItemNum;
    //基础业绩
    private Integer basePerformance;

    public StoreData(int num) {
        firstExperienceNum = num;
        multipleExperienceNum = num;
        synergyNumByVip = num;
        synergyNumByUpCard = num;
        servicePerformance = num;
        serviceNum = num;
        serviceStandardsNum = num;
        avgServicePerformance = num;
        paidItemNum = num;
        freeItemNumForVip = num;
        freeItemNumForNonVip = num;
        basePerformanceByNonVip = num;
        basePerformanceByProduct = num;
        basePerformanceByVip = num;
        cooPerformanceByInner = num;
        cooPerformanceByOuter = num;
        regularVipNum = num;
        activeVipNum = num;
    }

    public List<Float> format() {
        List<Float> items = new ArrayList<>();
        items.add(firstExperienceNum.floatValue());
        items.add(multipleExperienceNum.floatValue());
        items.add(synergyNumByVip.floatValue());
        items.add(synergyNumByUpCard.floatValue());
        items.add(servicePerformance / 100F);
        items.add(serviceNum.floatValue());
        items.add(serviceStandardsNum.floatValue());
        items.add(avgServicePerformance / 100F);
        items.add(paidItemNum.floatValue());
        items.add(freeItemNumForVip.floatValue());
        items.add(freeItemNumForNonVip.floatValue());
        items.add(basePerformanceByNonVip / 100F);
        items.add(basePerformanceByProduct / 100F);
        items.add(basePerformanceByVip / 100F);
        items.add(cooPerformanceByInner / 100F);
        items.add(cooPerformanceByOuter / 100F);
        items.add(regularVipNum.floatValue());
        items.add(activeVipNum.floatValue());
        return items;
    }

    public void plus(StoreData data) {
        firstExperienceNum += data.firstExperienceNum;
        multipleExperienceNum += data.multipleExperienceNum;
        synergyNumByVip += data.synergyNumByVip;
        synergyNumByUpCard += data.synergyNumByUpCard;
        servicePerformance += data.servicePerformance;
        serviceNum += data.serviceNum;
        serviceStandardsNum += data.serviceStandardsNum;
        avgServicePerformance += data.avgServicePerformance;
        paidItemNum += data.paidItemNum;
        freeItemNumForVip += data.freeItemNumForVip;
        freeItemNumForNonVip += data.freeItemNumForNonVip;
        basePerformanceByNonVip += data.basePerformanceByNonVip;
        basePerformanceByProduct += data.basePerformanceByProduct;
        basePerformanceByVip += data.basePerformanceByVip;
        cooPerformanceByInner += data.cooPerformanceByInner;
        cooPerformanceByOuter += data.cooPerformanceByOuter;
        regularVipNum += data.regularVipNum;
        activeVipNum += data.activeVipNum;
    }

    public List<DataItem> compare(StoreData data) {
        List<DataItem> mData = new ArrayList<>();
        mData.add(new DataItem("首次体验客人数", null,
                new Float[]{multipleExperienceNum.floatValue(), data.multipleExperienceNum.floatValue()}));
        mData.add(new DataItem("多次体验客人数", null,
                new Float[]{multipleExperienceNum.floatValue(), data.multipleExperienceNum.floatValue()}));
        mData.add(new DataItem("增效客人\n数", new String[]{"增效", "升卡"},
                new Float[]{synergyNumByVip.floatValue(), synergyNumByUpCard.floatValue(), data.synergyNumByVip.floatValue(), data.synergyNumByVip.floatValue()}));
        mData.add(new DataItem("护理客流", null,
                new Float[]{serviceNum.floatValue(), data.serviceNum.floatValue()}));
        mData.add(new DataItem("达标客流", null,
                new Float[]{serviceStandardsNum.floatValue(), data.serviceStandardsNum.floatValue()}));
        mData.add(new DataItem("护理实耗（元）", null,
                new Float[]{servicePerformance / 100F, data.servicePerformance / 100F}));
        mData.add(new DataItem("平均单次护理实耗（元）", null,
                new Float[]{avgServicePerformance / 100F, data.avgServicePerformance / 100F}));
        mData.add(new DataItem("实耗项目数", null,
                new Float[]{paidItemNum.floatValue(), data.paidItemNum.floatValue()}));
        mData.add(new DataItem("赠送项目数", null,
                new Float[]{freeItemNum.floatValue(), data.freeItemNum.floatValue()}));
        mData.add(new DataItem("基础业绩（元）", null,
                new Float[]{basePerformance / 100F, data.basePerformance / 100F}));
        mData.add(new DataItem("合作业绩（元）", null,
                new Float[]{cooPerformance / 100F, data.cooPerformance / 100F}));
        mData.add(new DataItem("到店会员数", null,
                new Float[]{regularVipNum.floatValue(), data.regularVipNum.floatValue()}));
        mData.add(new DataItem("活跃会员数", null,
                new Float[]{activeVipNum.floatValue(), data.activeVipNum.floatValue()}));
        return mData;
    }

    public String[] valueOf(String prefix) {
        return new String[]{
                prefix,
                firstExperienceNum.toString(),
                multipleExperienceNum.toString(),
                synergyNumByVip.toString(),
                synergyNumByUpCard.toString(),
                String.valueOf(servicePerformance / 100F),
                serviceNum.toString(),
                serviceStandardsNum.toString(),
                String.valueOf(avgServicePerformance / 100F),
                paidItemNum.toString(),
                freeItemNumForVip.toString(),
                freeItemNumForNonVip.toString(),
                String.valueOf(basePerformanceByNonVip / 100F),
                String.valueOf(basePerformanceByProduct / 100F),
                String.valueOf(basePerformanceByVip / 100F),
                String.valueOf(cooPerformanceByInner / 100F),
                String.valueOf(cooPerformanceByOuter / 100F),
                regularVipNum.toString(),
                activeVipNum.toString()
        };
    }
}
