package com.sharker.adapter

import androidx.recyclerview.widget.DiffUtil
import com.sharker.bean.ImageText

/**
 * @description:
 * @author:  79120
 * @date :   2022/2/25 11:11
 */
class ImageTextDiffer : DiffUtil.ItemCallback<ImageText>() {
    override fun areItemsTheSame(oldItem: ImageText, newItem: ImageText): Boolean {
        return oldItem.type == newItem.type
                && oldItem.body == newItem.body
    }

    override fun areContentsTheSame(oldItem: ImageText, newItem: ImageText): Boolean {
        return oldItem.imgHeight == newItem.imgHeight
                && oldItem.imgWidth == newItem.imgWidth
    }
}