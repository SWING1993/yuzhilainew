package com.sharker.ui.user.activity;

import android.content.Context;
import android.content.Intent;
import android.widget.TextView;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.widget.TopBar;

import butterknife.BindView;

public class RulerActivity extends BaseActivity {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tv_description)
    TextView tvDescription;

    /**
     *
     * @param from 1-收益
     */
    public static void launch(Context context,int from){
        Intent intent=new Intent(context,RulerActivity.class);
        intent.putExtra("from",from);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_ruler;
    }


    @Override
    protected void init() {
        int from=getIntent().getIntExtra("from",0);
        switch (from){
            case 0:
            default:
                onBackPressed();
                break;
            case 1:
                topBar.setTitle(getString(R.string.revenue_rule))
                        .setNavigationOnClickListener(v -> onBackPressed());
                tvDescription.setText(getString(R.string.distribution_profit_ruler));
                break;
            case 2:
                topBar.setTitle(getString(R.string.commission_rule))
                        .setNavigationOnClickListener(v -> onBackPressed());
                tvDescription.setText(getString(R.string.commission_ruler_description));
                break;
        }

    }


}
