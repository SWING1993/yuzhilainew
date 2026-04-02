package com.sharker.ui.lesson.activity

import android.os.Bundle
import com.sharker.R
import com.sharker.base.AudioBarActivity
import com.sharker.bean.COLLEGE_SKILL
import com.sharker.ui.CourseFragment
import com.sharker.util.immersive
import org.koin.android.ext.android.get
import splitties.bundle.BundleSpec
import splitties.bundle.bundleOrDefault
import splitties.bundle.withExtras
import splitties.intents.ActivityIntentSpec
import splitties.intents.activitySpec

class CollegeCourseActivity : AudioBarActivity() {
//    private val mediaViewModel by viewModel<MediaItemViewModel> { parametersOf(true) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_college_course)
        immersive(darkMode = true)
        withExtras(ExtrasSpec) {
            val fragment = get<CourseFragment>().apply {
                typeFrom = type
                backEnable = true
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.container, fragment)
                .commit()
        }
    }

    companion object : ActivityIntentSpec<CollegeCourseActivity, ExtrasSpec> by activitySpec(ExtrasSpec)

    object ExtrasSpec : BundleSpec() {
        var type: Int by bundleOrDefault(COLLEGE_SKILL)
    }
}