package com.sharker.ui.interperBook

import com.sharker.bean.group.Group
import com.sharker.bean.interpretBook.InterperBookDetails

class GroupUpdate(
    var group: InterperBookDetails,
    //编辑小组信息 or 退出/解散小组
    var changed: Boolean
) {

}