package com.sharker.bean.course;

import com.chad.library.adapter.base.entity.SectionEntity;
import com.sharker.bean.ExerciseOptions;

public class CourseTestSection extends SectionEntity<ExerciseOptions> {
    public CourseTestSection(boolean isHeader, String header) {
        super(isHeader, header);
    }

    public CourseTestSection(ExerciseOptions exercise) {
        super(exercise);
    }
}
