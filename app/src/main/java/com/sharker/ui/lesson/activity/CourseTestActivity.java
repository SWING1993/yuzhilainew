package com.sharker.ui.lesson.activity;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.ExerciseOptions;
import com.sharker.bean.Exercises;
import com.sharker.bean.course.CourseTestHistory;
import com.sharker.ui.lesson.adapter.TestOptionsAdapter;
import com.sharker.util.RxLifecycleUtils;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;

public class CourseTestActivity extends BaseActivity implements TestSubmitContract.View {
    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tv_progress)
    TextView tvProgress;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.tv_type)
    TextView tvType;
    @BindView(R.id.tv_question)
    TextView tvQuestion;
    @BindView(R.id.tv_sure)
    TextView tvSure;

    private TestSubmitPresenter presenter;
    private ArrayList<Exercises> exercises;
    private TestOptionsAdapter optionsAdapter;
    private int current = 0;
    private int right = 0;

    public static void launch(Context context, String albumId, String albumTitle, List<Exercises> exercise) {
        Intent intent = new Intent(context, CourseTestActivity.class);
        intent.putExtra("albumId", albumId);
        intent.putExtra("albumTitle", albumTitle);
        intent.putExtra("exercise", (ArrayList<Exercises>) exercise);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_course_test;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.test_question))
                .setNavigationOnClickListener(v ->
                        onBackPressed());

        rv.setLayoutManager(new LinearLayoutManager(this));
        optionsAdapter = new TestOptionsAdapter();
        rv.setAdapter(optionsAdapter);
        optionsAdapter.setOnOptionsCheckedListener(isSingle -> {
            if (current == exercises.size() - 1) {
                tvSure.setVisibility(View.VISIBLE);
                tvSure.setText(getString(R.string.submit));
            } else if (isSingle) {
                if (judge(exercises.get(current).getExerciseOptions())) {
                    right++;
                }
                if (current < exercises.size() - 1) {
                    current++;
                    Observable.timer(300, TimeUnit.MILLISECONDS)
                            .observeOn(AndroidSchedulers.mainThread())
                            .as(RxLifecycleUtils.bindLifecycle(this))
                            .subscribe(aLong -> setQuestionData());
                }
            } else {
                tvSure.setVisibility(View.VISIBLE);
                tvSure.setText(getString(R.string.next_question));
            }
        });
        exercises = getIntent().getParcelableArrayListExtra("exercise");
        setQuestionData();
        presenter = new TestSubmitPresenter(this);
    }

    /**
     * 设置position的问题数据
     */
    private void setQuestionData() {
        if (exercises == null || exercises.size() < current) {
            return;
        }
        Exercises exercise = exercises.get(current);
        if (exercise == null) {
            return;
        }
        if (exercise.getExerciseType() == 1) {//单选
            tvType.setText("【单选题】");
        } else if (exercise.getExerciseType() == 2) {//多选
            tvType.setText("【多选题】");
        } else if (exercise.getExerciseType() == 3) {//判断
            tvType.setText("【判断题】");
        } else {
            tvType.setText("");
        }
        tvSure.setVisibility(View.GONE);
        tvProgress.setText(String.format(getString(R.string.test_progress), current + 1, exercises.size()));
        tvQuestion.setText(exercise.getExerciseTopic());
        optionsAdapter.setNewOptionsData(exercise.getExerciseOptions(), exercise.getExerciseType() == 1 || exercise.getExerciseType() == 3);
    }

    @OnClick(R.id.tv_sure)
    void click() {
        if (judge(exercises.get(current).getExerciseOptions())) {
            right++;
        }
        if (getString(R.string.submit).equals(tvSure.getText().toString())) {
            CourseTestHistory.ExerciseTemp temp = new CourseTestHistory.ExerciseTemp(
                    exercises,
                    getIntent().getStringExtra("albumTitle"),
                    right);
            CourseTestHistory history = new CourseTestHistory(
                    right * 100 / exercises.size(),
                    temp,
                    getIntent().getStringExtra("albumId"));
            presenter.submit(this, history);
            TestScoreActivity.launch(this, exercises, right);
            onBackPressed();
        } else {
            if (current < exercises.size() - 1) {
                current++;
                setQuestionData();
            }
        }
    }

    /**
     * 判断选择是否正确
     */
    private boolean judge(List<ExerciseOptions> options) {
        if (options == null || options.size() == 0) {
            return false;
        }
        for (ExerciseOptions option : options) {
            if (option.getChecked() != option.isRight()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void submitSuccess() {
        ToastUtils.show(this, "保存成功，打开历史成绩即可查看");
    }

    @Override
    public void submitFailure() {
        ToastUtils.show(this, "测试成绩保存失败");
    }
}
