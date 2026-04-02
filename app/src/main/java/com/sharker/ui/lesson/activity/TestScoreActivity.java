package com.sharker.ui.lesson.activity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.ExerciseOptions;
import com.sharker.bean.Exercises;
import com.sharker.bean.course.CourseTestSection;
import com.sharker.ui.lesson.adapter.CourseTestAdapter;
import com.sharker.widget.TopBar;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;

public class TestScoreActivity extends BaseActivity {
    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.desc)
    TextView desc;
    @BindView(R.id.score)
    TextView score;

    public static void launch(Context context, ArrayList<Exercises> exercise, int right) {
        Intent intent = new Intent(context, TestScoreActivity.class);
        intent.putExtra("exercise", exercise);
        intent.putExtra("right", right);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_test_score;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.test_result))
                .setNavigationOnClickListener(v ->
                        onBackPressed());
        rv.setLayoutManager(new LinearLayoutManager(this));

        ArrayList<Exercises> exercises = getIntent().getParcelableArrayListExtra("exercise");
        if (exercises != null) {
            convertData(exercises);

            int right = getIntent().getIntExtra("right", 0);
            setScoreUI(right, exercises.size());
        }
    }

    public void convertData(List<Exercises> mData) {
        List<CourseTestSection> sections = new ArrayList<>();
        for (Exercises exercise : mData) {
            sections.add(new CourseTestSection(true, exercise.getExerciseType() + exercise.getExerciseTopic()));
            for (ExerciseOptions option : exercise.getExerciseOptions()) {
                sections.add(new CourseTestSection(option));
            }
        }
        CourseTestAdapter adapter = new CourseTestAdapter(sections);
        rv.setAdapter(adapter);
    }

    private void setScoreUI(int right, int total) {
        SpannableString title = new SpannableString(String.format("%s分", right * 100 / total));
        title.setSpan(new AbsoluteSizeSpan(40, true), 0, title.length() - 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        title.setSpan(new AbsoluteSizeSpan(15, true), title.length() - 1, title.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        score.setText(title);
        SpannableString description = new SpannableString(String.format(getString(R.string.test_result_score), right, total));
        description.setSpan(new ForegroundColorSpan(Color.WHITE), 0, 2, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        description.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.colorF9DA47)), 2, 2 + String.valueOf(right).length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        description.setSpan(new ForegroundColorSpan(Color.WHITE), 2 + String.valueOf(right).length(), description.length() - 1 - String.valueOf(total).length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        description.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.colorF9DA47)), description.length() - 1 - String.valueOf(total).length(), description.length() - 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        description.setSpan(new ForegroundColorSpan(Color.WHITE), description.length() - 1, description.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        desc.setText(description);
    }

}
