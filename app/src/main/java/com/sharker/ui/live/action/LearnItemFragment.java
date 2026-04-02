package com.sharker.ui.live.action;


import android.os.Bundle;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.adapter.ImageTextAdapter;

import butterknife.BindView;

/**
 * A simple {@link Fragment} subclass.
 */
public class LearnItemFragment extends BaseFragment {
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.sure)
    TextView sure;

    private ImageTextAdapter adapter;

    public LearnItemFragment() {
        // Required empty public constructor
    }

    public static LearnItemFragment newInstance(String roomInfo) {
        Bundle bundle = new Bundle();
        bundle.putString("roomInfo", roomInfo);
        LearnItemFragment fragment = new LearnItemFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public int layout() {
        return R.layout.fragment_learn_item;
    }

    @Override
    protected void init() {
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        adapter = new ImageTextAdapter();
        rv.setAdapter(adapter);
        setUI();
    }

    private void setUI() {
//        if (getArguments() == null) {
//            return;
//        }
//        String temp = getArguments().getString("roomInfo", "数据为空");
//        LiveRoomInfo info = new Gson().fromJson(temp, LiveRoomInfo.class);
//        if (info != null) {
//            List<ImageText> learn = info.getLiveExtends();
//            adapter.setNewData(learn);
//            if (info.getLiveExtendsButton() != null) {
//                sure.setText(info.getLiveExtendsButton().getLiveExtendsButtonText());
//                sure.setOnClickListener(v -> H5Activity.launch(supportActivity,
//                        info.getLiveExtendsButton().getLiveExtendsButtonUrl()));
//            }
//        }
    }

}
