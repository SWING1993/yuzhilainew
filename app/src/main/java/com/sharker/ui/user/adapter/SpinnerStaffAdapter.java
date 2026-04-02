package com.sharker.ui.user.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.SpinnerAdapter;
import android.widget.TextView;

import com.sharker.R;
import com.sharker.bean.user.BeauticianStuff;

import java.util.ArrayList;
import java.util.List;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/28 16:11
 */
public class SpinnerStaffAdapter extends BaseAdapter implements SpinnerAdapter {
    private final List<BeauticianStuff> mData = new ArrayList<>();
    private final LayoutInflater inflate;

    public SpinnerStaffAdapter(Context context) {
        inflate = LayoutInflater.from(context);
    }

    public void submitNewData(List<BeauticianStuff> data) {
        mData.clear();
        if (data != null) {
            mData.addAll(data);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return mData.size();
    }

    @Override
    public BeauticianStuff getItem(int position) {
        return mData.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = inflate.inflate(R.layout.spinner_dropdown_item, parent, false);
            holder.title = convertView.findViewById(R.id.tv);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        holder.title.setText(getItem(position).getStaffName());
        return convertView;
    }

    public static class ViewHolder {
        public TextView title;
    }
}
