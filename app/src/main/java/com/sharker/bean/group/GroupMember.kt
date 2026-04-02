package com.sharker.bean.group

import android.os.Parcelable
import androidx.recyclerview.widget.DiffUtil
import com.sharker.bean.course.AlbumPlayHistory
import kotlinx.parcelize.Parcelize

@Parcelize
class GroupMember(
    var albumPageStaySeconds: Long = 0,
    var groupId: Int = 0,
    var groupMemberAvatar: String? = null,
    var groupMemberId: String? = null,
    var groupMemberInviterId: String? = null,
    var groupMemberNickname: String? = null,
    var groupMemberTel: String? = null,

    var joinTime: String? = null,
    var albumPlayHistoryList: List<AlbumPlayHistory>? = null
) : Parcelable {

    companion object {
        const val payload_nickname = 1
        const val payload_avatar = 2
        const val AddId = -1001
        const val SubId = -1002
        val differ = object : DiffUtil.ItemCallback<GroupMember>() {
            override fun areItemsTheSame(oldItem: GroupMember, newItem: GroupMember): Boolean {
                return oldItem.groupId == newItem.groupId
            }

            override fun areContentsTheSame(oldItem: GroupMember, newItem: GroupMember): Boolean {
                return oldItem.groupMemberNickname == newItem.groupMemberNickname
                        && oldItem.groupMemberAvatar == newItem.groupMemberAvatar
            }

//            override fun getChangePayload(oldItem: GroupMember, newItem: GroupMember): Any? {
//                val payloads = mutableListOf<Int>()
//                if (oldItem.groupMemberNickname != newItem.groupMemberNickname) {
//                    payloads.add(payload_nickname)
//                }
//                if (oldItem.groupMemberAvatar != newItem.groupMemberAvatar) {
//                    payloads.add(payload_avatar)
//                }
//                return if (payloads.isEmpty()) {
//                    super.getChangePayload(oldItem, newItem)
//                } else payloads
//            }
        }
    }
}