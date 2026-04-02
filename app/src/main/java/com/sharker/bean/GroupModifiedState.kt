package com.sharker.bean

import com.sharker.bean.group.Group

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/1 17:50
 */
class GroupModifiedState(
    var group: Group,
    //编辑小组信息 or 退出/解散小组
    var changed: Boolean
)