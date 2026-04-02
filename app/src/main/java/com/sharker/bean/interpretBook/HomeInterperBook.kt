package com.sharker.bean.interpretBook

import android.content.Intent
import android.os.Parcel
import android.os.Parcelable
import androidx.recyclerview.widget.DiffUtil
import com.sharker.bean.ImageText
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
data class HomeInterperBook(
    val cover: String,
    val createTime: String,
    val document: List<ImageText>,
    val documentTrial: List<ImageText>,//试看文档
    val interpretId: String,
    val introduction: List<ImageText>,
    val lecturer: String,
    val mindMap: List<ImageText>,
    val price: String,
    val sort: Int,
    val status: Int,
    val subtitle: String,
    val title: String,
    val views: Int,
    val hasPurchased:Boolean
):   Parcelable {

    companion object {
        val differ = object : DiffUtil.ItemCallback<HomeInterperBook>() {
            override fun areItemsTheSame(oldItem: HomeInterperBook, newItem: HomeInterperBook): Boolean {
                return oldItem.interpretId == newItem.interpretId
            }

            override fun areContentsTheSame(
                oldItem: HomeInterperBook,
                newItem: HomeInterperBook
            ): Boolean {
                return oldItem.title == newItem.title
                        && oldItem.subtitle == newItem.subtitle
                        && oldItem.cover == newItem.cover
                        && oldItem.price == newItem.price
                        && oldItem.createTime == newItem.createTime

            }
        }
    }


}


