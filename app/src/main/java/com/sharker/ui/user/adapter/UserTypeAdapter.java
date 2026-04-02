package com.sharker.ui.user.adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckedTextView;

import androidx.core.content.ContextCompat;

import com.sharker.R;

public class UserTypeAdapter extends BaseAdapter {
    private final LayoutInflater inflater;
    private final String[] mData;
    private int current = 0;

    public UserTypeAdapter(Context context, String[] mData) {
        inflater = LayoutInflater.from(context);
        this.mData = mData;
    }

    public void setCurrent(int current) {
        this.current = current;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return mData == null ? 0 : mData.length;
    }

    @Override
    public Object getItem(int position) {
        return mData == null ? null : mData[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        final String item = mData[position];
        if (convertView == null) {
            viewHolder = new ViewHolder();
            convertView = inflater.inflate(R.layout.item_year_picker, null);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        viewHolder.checkedTextView = convertView.findViewById(R.id.text);
        viewHolder.checkedTextView.setText(item);
        viewHolder.checkedTextView.setChecked(current == position);
        viewHolder.checkedTextView.setCheckMarkDrawable(
                current != position ? null : ContextCompat.getDrawable(parent.getContext(), R.mipmap.icon_right));
        return convertView;
    }

    public static class ViewHolder {
        CheckedTextView checkedTextView;
    }
}
