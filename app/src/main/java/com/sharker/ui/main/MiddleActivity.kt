package com.sharker.ui.main

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import androidx.appcompat.app.AppCompatActivity
import com.microquation.linkedme.android.LinkedME
import com.microquation.linkedme.android.util.LinkProperties
import com.sharker.ui.LiveTopicActivity
import com.sharker.ui.consult.action.ConsultDetailActivity.Companion.launch
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.viewmodel.RecommendViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.intents.start

/**
 *
 * 中转页面
 *
 *
 * Created by LinkedME06 on 16/11/17.
 */
class MiddleActivity : AppCompatActivity() {
    private val viewModel by viewModel<RecommendViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val linkProperties = intent.getParcelableExtra<LinkProperties>(LinkedME.LM_LINKPROPERTIES)
        if (linkProperties != null) {
            val hashMap = linkProperties.controlParams
            val type = hashMap["linkType"]
            if (TextUtils.equals("1", type)) {
                val albumId = hashMap["albumId"]
                val albumMediaType = hashMap["albumMediaType"]
                if (TextUtils.equals("0", albumMediaType)) {
                    VideoCourseActivity.launch(this, albumId)
                }
                finish()
            } else if (TextUtils.equals("2", type)) {
                try {
                    val columnId = hashMap["columnId"]?.toInt() ?: return
                    start(LiveTopicActivity) { _, extrasSpec -> extrasSpec.topicColumnId = columnId }
                } catch (e: Exception) {
                    finish()
                }
            } else if (TextUtils.equals("3", type)) {
                val albumId = hashMap["url"]
                H5Activity.launch(this,albumId)
            } else {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
//            else if (TextUtils.equals("3", type)) {
//                launch(this, hashMap["caseId"])
//                finish()
//            }
        }
    }
}