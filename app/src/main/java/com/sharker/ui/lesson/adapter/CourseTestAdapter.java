package com.sharker.ui.lesson.adapter;

import android.graphics.Color;

import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseSectionQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.course.CourseTestSection;

import java.util.List;

public class CourseTestAdapter extends BaseSectionQuickAdapter<CourseTestSection, BaseViewHolder> {

    public CourseTestAdapter(@Nullable List<CourseTestSection> data) {
        super(R.layout.item_course_option, R.layout.item_course_exercise, data);
    }

    @Override
    protected void convertHead(BaseViewHolder helper, CourseTestSection item) {
        helper.setText(R.id.tv_question, item.header.substring(1));
        switch (item.header.substring(0, 1)) {
            case "1"://单选
                helper.setText(R.id.tv_type, "【单选题】");
                break;
            case "2"://多选
                helper.setText(R.id.tv_type, "【多选题】");
                break;
            case "3"://判断
                helper.setText(R.id.tv_type, "【判断题】");
                break;
            default:
                helper.setText(R.id.tv_type, "");
                break;
        }
    }

    @Override
    protected void convert(BaseViewHolder helper, CourseTestSection item) {
        helper.setText(R.id.checkbox, item.t.getValue());
        if (item.t.getChecked()) {
            if (item.t.isRight()) {
                helper.setTextColor(R.id.checkbox, Color.parseColor("#55bd76"))
                        .setImageResource(R.id.mark, R.mipmap.icon_test_option_right);
            } else {
                helper.setTextColor(R.id.checkbox, Color.parseColor("#ff654f"))
                        .setImageResource(R.id.mark, R.mipmap.icon_test_option_error);
            }
        } else {
            if (item.t.isRight()) {
                helper.setTextColor(R.id.checkbox, Color.parseColor("#55bd76"))
                        .setImageResource(R.id.mark, R.mipmap.icon_test_option_right);
            } else {
                helper.setTextColor(R.id.checkbox, Color.parseColor("#333333"))
                        .setImageResource(R.id.mark, R.mipmap.icon_test_option_uncheck);
            }
        }
    }
}
