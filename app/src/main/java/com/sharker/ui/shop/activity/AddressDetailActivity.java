package com.sharker.ui.shop.activity;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.sharker.R;
import com.sharker.app.Constant;
import com.sharker.base.BaseActivity;
import com.sharker.bean.book.Address;
import com.sharker.bean.book.Area;
import com.sharker.bean.book.Province;
import com.sharker.ui.shop.adapter.CityAdapter;
import com.sharker.util.AppUtil;
import com.sharker.util.RxLifecycleUtils;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class AddressDetailActivity extends BaseActivity implements AddressContract.View {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.et_name)
    EditText etName;
    @BindView(R.id.et_phone)
    EditText etPhone;
    @BindView(R.id.tv_area)
    TextView tvArea;
    @BindView(R.id.et_detail)
    EditText etDetail;
    @BindView(R.id.cb)
    Switch cb;
    @BindView(R.id.sure)
    TextView sure;

    private AddressPresenter presenter;
    private Address address;
    private BottomSheetDialog dialog;
    private final int[] selected = new int[3];
    private List<Province> provinces;
    private String province, city, district;

    public static void launch(Activity context, Address address, int code) {
        Intent intent = new Intent(context, AddressDetailActivity.class);
        intent.putExtra("address", address);
        context.startActivityForResult(intent, code);
    }

    @Override
    public int layout() {
        return R.layout.activity_address_detail;
    }


    @Override
    protected void init() {
        presenter = new AddressPresenter(this);
        address = getIntent().getParcelableExtra("address");
        if (address == null) {
            topBar.setTitle(getString(R.string.add_new_address))
                    .setRightTitle(getString(R.string.save))
                    .setNavigationOnClickListener(v ->
                            onBackPressed());
            sure.setVisibility(View.GONE);
        } else {
            topBar.setTitle(getString(R.string.edit_address))
                    .setRightTitle(getString(R.string.save))
                    .setNavigationOnClickListener(v ->
                            onBackPressed());
            sure.setVisibility(View.VISIBLE);
            sure.setText(getString(R.string.delete_address));

            etName.setText(address.getName());
            etPhone.setText(address.getTel());
            Area area = address.getAddressBody();
            if (area == null) {
                tvArea.setText("");
                etDetail.setText("");
            } else {
                province = area.getProvince();
                city = area.getCity();
                district = area.getDistrict();
                tvArea.setText(area.getArea());
                etDetail.setText(area.getDetail());
            }
            cb.setChecked(address.getAddressStatus() == 2);
        }
        initAreaData();
    }

    private void initAreaData() {
        Observable<List<Province>> observable = Observable.create(emitter -> {
            List<Province> provinces = new ArrayList<>();
            try {
                StringBuilder sb = new StringBuilder();
                InputStream is = getAssets().open("city_data.json");
                byte[] by = new byte[is.available()];
                int len;
                while ((len = is.read(by)) != -1) {
                    sb.append(new String(by, 0, len, StandardCharsets.UTF_8));
                }
                is.close();

                Gson gson = new Gson();
                provinces = gson.fromJson(sb.toString(), new TypeToken<List<Province>>() {
                }.getType());
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                emitter.onNext(provinces);
            }
        });
        observable.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(RxLifecycleUtils.bindLifecycle(this))
                .subscribe(provinces -> {
                    if (provinces != null && provinces.size() > 0) {
                        createCityPicker(provinces);
                    }
                });
    }

    @OnClick(R.id.tv_area)
    public void SelectArea() {
        if (dialog != null) {
            dialog.show();
        }
    }

    /**
     * 展示数据
     */
    private void createCityPicker(List<Province> provinces) {
        this.provinces = provinces;
        dialog = new BottomSheetDialog(this);
        dialog.setContentView(R.layout.dialog_city_picker);
        if (dialog.getWindow() != null) {
            dialog.getWindow().findViewById(R.id.design_bottom_sheet)
                    .setBackgroundResource(android.R.color.transparent);
        }
        RecyclerView rv = dialog.findViewById(R.id.rv);
        TextView tv = dialog.findViewById(R.id.tv);
        if (rv == null || tv == null) {
            return;
        }
        rv.setLayoutManager(new LinearLayoutManager(this));
        CityAdapter adapter = new CityAdapter();
        rv.setAdapter(adapter);
        tv.setText(getString(R.string.please_choose));
        setListData(rv, adapter, Constant.TYPE_PROVINCE);
        adapter.setOnItemClickListener((mAdapter, view1, position) -> {
            switch (adapter.getType()) {
                case Constant.TYPE_PROVINCE:
                    selected[0] = position;
                    tv.setText(adapter.getItem(position));
                    setListData(rv, adapter, Constant.TYPE_CITY);
                    break;
                case Constant.TYPE_CITY:
                    selected[1] = position;
                    tv.setText(String.format("%s%s", provinces.get(selected[0]).getName(), adapter.getItem(position)));
                    setListData(rv, adapter, Constant.TYPE_DISTRICT);
                    break;
                case Constant.TYPE_DISTRICT:
                    selected[2] = position;
                    province = provinces.get(selected[0]).getName();
                    city = provinces.get(selected[0]).getCityList().get(selected[1]).getName();
                    district = adapter.getItem(position);
                    tv.setText(String.format("%s%s%s", province, city, district));
                    tvArea.setText(String.format("%s%s%s", province, city, district));
                    dialog.dismiss();
                    break;
            }
        });
        dialog.setOnDismissListener(dialog -> {
            tv.setText(getString(R.string.please_choose));
            setListData(rv, adapter, Constant.TYPE_PROVINCE);
        });
    }

    private void setListData(RecyclerView rv, CityAdapter adapter, int type) {
        List<String> list = new ArrayList<>();
        switch (type) {
            case Constant.TYPE_PROVINCE:
                for (Province province : provinces) {
                    list.add(province.getName());
                }
                break;
            case Constant.TYPE_CITY:
                for (Province.City city : provinces.get(selected[0]).getCityList()) {
                    list.add(city.getName());
                }
                break;
            case Constant.TYPE_DISTRICT:
                Province.City city = provinces.get(selected[0]).getCityList().get(selected[1]);
                if (city == null) {
                    return;
                }
                list.addAll(city.getAreaList());
                break;
        }
        adapter.setType(type);
        adapter.setNewData(list);
        rv.smoothScrollToPosition(0);
    }

    @OnClick(R.id.tv_right)
    public void addAndEdit() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String detail = etDetail.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            ToastUtils.show(this, "请输入收货人名称");
            return;
        }
        if (!AppUtil.isPhone(phone)) {
            ToastUtils.show(this, "请输入正确的联系方式");
            return;
        }
        if (TextUtils.isEmpty(province) || TextUtils.isEmpty(city) || TextUtils.isEmpty(district)) {
            ToastUtils.show(this, "请输入省市区信息");
            return;
        }
        if (TextUtils.isEmpty(detail)) {
            ToastUtils.show(this, "请填写详细地址");
            return;
        }
        Area area = new Area(province, city, district, detail);
        if (address == null) {//新增地址
            presenter.add(this, name, phone, area, cb.isChecked() ? 2 : 1);
        } else {//编辑地址
            presenter.edit(this, address.getAddressId(), name, phone, area, cb.isChecked() ? 2 : 1);
        }
    }

    @OnClick(R.id.sure)
    public void delete() {
        if (address != null) {
            presenter.delete(this, address.getAddressId());
        }
    }

    @Override
    public void makeSuccess(String msg) {
        ToastUtils.show(this, msg);
        setResult(RESULT_OK);
        onBackPressed();
    }

    @Override
    public void makeFail(String msg) {
        ToastUtils.show(this, msg);
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}
