package com.sharker.bean

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/7 15:09
 */
@Parcelize
class GroupJoiner(
    var joinerName: String?,
    var joinerAvatar: String?,
    var joinerId: String?,
    var joinerTel: String?
) : Parcelable