package com.sharker.bean.interpretBook

import android.os.Parcelable
import androidx.recyclerview.widget.DiffUtil
import com.sharker.bean.CourseData
import com.sharker.bean.ImageText
import com.sharker.bean.interpretBook.HomeInterperBook

import kotlinx.android.parcel.Parcelize

@Parcelize
data class InterperBookDetails(
    val cover: String,
    val createTime: String,
    val document: List<ImageText>?,
    val documentTrial: List<ImageText>?,
    var hasPurchased: Boolean,
    val interpretId: String,
    val introduction: List<ImageText>?,
    val lecturer: String,
    val mindMap: List<ImageText>?,
    val price: Int,
    val sort: Int,
    val status: Int,
    val subtitle: String,
    val shareUrl: String,
    val title: String,
    val videoList: List<TeachVideo>?,
    val views: Int,
    var collectStatus: Int,
    var thumb:String?

):   Parcelable {

    @Parcelize
         class TeachVideo(
            val createTime: String,
            val interpretId: String,
            val sort: Int,
            val status: Int,
            val title: String,
            val trial: Boolean,
            val videoId: String,
            val vodMediaId: String,
            val vodPlayInfo: VodPlayInfoTeach,
            var playProgress: Float = 0f
        ):Parcelable{
        companion object {
            val differ = object : DiffUtil.ItemCallback<TeachVideo>() {
                override fun areItemsTheSame(oldItem: TeachVideo, newItem: TeachVideo): Boolean {
                    return oldItem.interpretId == newItem.interpretId
                }

                override fun areContentsTheSame(oldItem: TeachVideo, newItem: TeachVideo): Boolean {
                    return oldItem.playProgress == newItem.playProgress
                }
            }
        }
        }
    @Parcelize
        data class VodPlayInfoTeach(
        var duration: Float = 0F,
            val hqPlayUrl: String?,
            val mediaType: String?,
            val sdPlayUrl: String?
        ):Parcelable

    }


