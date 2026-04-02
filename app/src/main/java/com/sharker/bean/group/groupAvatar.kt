package com.sharker.bean.group

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
class Group(
    var groupAvatar: String? = null,
    var groupCreateTime: String? = null,
    var groupId: Int = 0,
    var groupLeaderId: String? = null,
    var groupName: String? = null,
    var shareUrl: String? = null,
    var groupMembers: List<GroupMember>? = null
) : Parcelable