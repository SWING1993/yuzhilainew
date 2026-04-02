package com.sharker.bean.course;

import com.sharker.bean.Exercises;

import java.util.List;

public class CourseTestHistory {
    private final int exerciseScore;
    private final ExerciseTemp exerciseRecord;
    private final String albumId;
    private String createTime;

    public CourseTestHistory(int exerciseScore, ExerciseTemp exerciseRecord, String albumId) {
        this.exerciseScore = exerciseScore;
        this.exerciseRecord = exerciseRecord;
        this.albumId = albumId;
    }

    public int getExerciseScore() {
        return exerciseScore;
    }

    public ExerciseTemp getExerciseRecord() {
        return exerciseRecord;
    }

    public String getAlbumId() {
        return albumId;
    }


    public String getCreateTime() {
        return createTime;
    }

    public static class ExerciseTemp {
        private final List<Exercises> exercises;
        private final String albumTitle;      //题目标题
        private final int rights;                 //作对的题目数

        public ExerciseTemp(List<Exercises> exercises, String albumTitle, int rights) {
            this.exercises = exercises;
            this.albumTitle = albumTitle;
            this.rights = rights;
        }

        public List<Exercises> getExercises() {
            return exercises;
        }

        public String getAlbumTitle() {
            return albumTitle;
        }

        public int getRights() {
            return rights;
        }
    }
}
