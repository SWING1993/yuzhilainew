package com.sharker.ui.lesson.adapter;

import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.ExerciseOptions;

import java.util.ArrayList;
import java.util.List;

public class TestOptionsAdapter extends BaseQuickAdapter<ExerciseOptions, BaseViewHolder> {
    private boolean isSingle;//是否是单选
    private ArrayList<Integer> intArray;
    private OnOptionsCheckedListener onOptionsCheckedListener;

    public TestOptionsAdapter() {
        super(R.layout.item_test_options);
    }

    public void setNewOptionsData(List<ExerciseOptions> options, boolean isSingle) {
        this.isSingle = isSingle;
        super.setNewData(options);
        intArray = new ArrayList<>(options.size());
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, ExerciseOptions item) {
        TextView tv = helper.getView(R.id.checkbox);
        helper.setText(R.id.checkbox, item.getValue());
        tv.setSelected(item.getChecked());
        helper.itemView.setOnClickListener(v -> {
            if (isSingle) {//如果是单选：未选择的情况下，点击则选中，并跳转下一题
                if (intArray.size() > 0) {
                    return;
                }
                item.setChecked(true);
                tv.setSelected(item.getChecked());
                intArray.add(helper.getAdapterPosition());
                if (onOptionsCheckedListener != null) {
                    onOptionsCheckedListener.onOptionsChecked(true);
                }
            } else {//如果是多选
                if (item.getChecked()) {
                    if (intArray.size() != 1) {
                        item.setChecked(false);
                        tv.setSelected(item.getChecked());
                        intArray.remove(Integer.valueOf(helper.getAdapterPosition()));
                    }
                } else {
                    item.setChecked(true);
                    tv.setSelected(item.getChecked());
                    intArray.add(helper.getAdapterPosition());
                    if (onOptionsCheckedListener != null) {
                        onOptionsCheckedListener.onOptionsChecked(false);
                    }
                }
            }
        });
    }

    public void setOnOptionsCheckedListener(OnOptionsCheckedListener onOptionsCheckedListener) {
        this.onOptionsCheckedListener = onOptionsCheckedListener;
    }

    public interface OnOptionsCheckedListener {
        void onOptionsChecked(boolean isSingle);
    }

}
