package com.sharker.bean

/**
 * @description: 咨询案例
 * @author:  79120
 * @date :   2020/9/2 17:04
 */
class ConsultCaseData(
    var caseCover: String,
    var caseId: String,
    var caseSubtitle: String,
    var caseTitle: String,
    var caseVideo: String,
    var shareUrl: String?,
    var collectStatus: Boolean,
    var caseCreateTime: String,
    var vodPlayInfo: VodPlayInfo,
    var caseDesc: MutableList<ImageText>?
)