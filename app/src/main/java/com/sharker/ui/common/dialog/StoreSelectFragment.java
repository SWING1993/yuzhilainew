package com.sharker.ui.common.dialog;


import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.sharker.R;
import com.sharker.app.PersistentStorage;
import com.sharker.bean.user.Store;
import com.sharker.ui.user.activity.DataLoginActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 */
public class StoreSelectFragment extends DialogFragment {
    private OnItemSelectedListener onItemSelectedListener;
    private List<Store> mData;

    public StoreSelectFragment() {
        // Required empty public constructor
    }

    public static StoreSelectFragment getInstance(ArrayList<Store> data) {
        StoreSelectFragment fragment = new StoreSelectFragment();
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList("data", data);
        fragment.setArguments(bundle);
        return fragment;
    }

    public StoreSelectFragment setOnItemSelectedListener(OnItemSelectedListener onItemSelectedListener) {
        this.onItemSelectedListener = onItemSelectedListener;
        return this;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Window window = getDialog() == null ? null : getDialog().getWindow();
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.gravity = Gravity.BOTTOM;
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(BottomSheetDialogFragment.STYLE_NORMAL, R.style.BottomDialog);
        if (getArguments() != null) {
            mData = getArguments().getParcelableArrayList("data");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_store_select, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ListView listView = view.findViewById(R.id.list_view);
        TextView tvBind = view.findViewById(R.id.tv_bind);
        tvBind.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), DataLoginActivity.class)
                        .putExtra("flag", 1)));
        if (mData == null) {
            mData = Collections.emptyList();
        }
        int lastSelected = PersistentStorage.INSTANCE.getLastStore();
        String[] storeNames = new String[mData.size()];
        for (int i = 0; i < mData.size(); i++) {
            storeNames[i] = mData.get(i).getShopName();
            if (mData.get(i).getShopId() == lastSelected) {
                lastSelected = i;
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                R.layout.item_list_single_choice, storeNames);
        listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        listView.setAdapter(adapter);
        listView.setItemChecked(lastSelected, true);
        listView.setOnItemClickListener((parent, view1, position, id) -> {
            Store selected = mData.get(position);
            if (selected == null) return;
            PersistentStorage.INSTANCE.setLastStore(selected.getShopId());
            if (onItemSelectedListener != null) {
                onItemSelectedListener.onItemSelected(selected);
            }
            dismiss();
        });
    }

    public interface OnItemSelectedListener {
        void onItemSelected(Store value);
    }

}
