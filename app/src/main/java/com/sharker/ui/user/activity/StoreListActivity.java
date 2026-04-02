package com.sharker.ui.user.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckedTextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.app.PersistentStorage;
import com.sharker.bean.user.Store;
import com.sharker.util.DensityUtils;
import com.sharker.util.StatusBarUtil;
import com.sharker.widget.RecyclerLinearDivider;
import com.sharker.widget.TopBar;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StoreListActivity extends AppCompatActivity {
    private StoreListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_list);
        StatusBarUtil.setTransparent(this);
        StatusBarUtil.setLightMode(this);
        TopBar topBar = findViewById(R.id.top_bar);
        topBar.setTitle("门店列表")
                .setNavigationOnClickListener(v -> onBackPressed());
        RecyclerView rv = findViewById(R.id.rv);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.addItemDecoration(new RecyclerLinearDivider(DensityUtils.dp2px(this, 1F)));
        int lastSelected = PersistentStorage.INSTANCE.getLastStore();
        ArrayList<Store> stores = getIntent().getParcelableArrayListExtra("store_list");
        adapter = new StoreListAdapter(stores, lastSelected);
        rv.setAdapter(adapter);
        adapter.setOnItemClickListener((a, view, position) -> {
            Store selected = adapter.getItem(position);
            if (selected == null) return;
            PersistentStorage.INSTANCE.setLastStore(selected.getShopId());
            if (lastSelected == -1) {
                startActivity(new Intent(this, StoreDataActivity.class)
                        .putExtra("selected_store", selected)
                        .putParcelableArrayListExtra("store_list", stores));
            } else {
                Intent intent = new Intent();
                intent.putExtra("selected_store", selected);
                setResult(RESULT_OK, intent);
            }
            finish();
        });
    }

    private static class StoreListAdapter extends BaseQuickAdapter<Store, BaseViewHolder> {
        private final int mStoreId;

        public StoreListAdapter(List<Store> data, int checkItem) {
            super(R.layout.item_list_single_choice, data);
            this.mStoreId = checkItem;
        }

        @Override
        protected void convert(BaseViewHolder helper, Store item) {
            CheckedTextView tv = helper.getView(android.R.id.text1);
            tv.setText(item.getShopName());
            if (Objects.equals(item.getShopId(), mStoreId)) {
                tv.setCheckMarkDrawable(R.mipmap.icon_right);
            } else {
                tv.setCheckMarkDrawable(null);
            }
        }
    }
}