package com.sharker.ui.group.activity;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.text.TextUtils;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.app.Constant;
import com.sharker.base.BaseActivity;
import com.sharker.bean.UserData;
import com.sharker.bean.group.Contact;
import com.sharker.bean.group.GroupMember;
import com.sharker.ui.group.adapter.ContactAdapter;
import com.sharker.util.RxLifecycleUtils;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;
import com.tbruyelle.rxpermissions2.RxPermissions;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;

public class ContactActivity extends BaseActivity implements UserInfoContract.View {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.rv)
    RecyclerView rv;

    private UserInfoPresenter userInfoPresenter;
    private ContactAdapter adapter;
    private ArrayList<UserData> userInfos;

    public static void launch(Activity context, ArrayList<GroupMember> members) {
        Intent intent = new Intent(context, ContactActivity.class);
//        intent.putParcelableArrayListExtra("member", members);
        context.startActivityForResult(intent, Constant.REQUEST_ADD_MEMBER);
    }

    @Override
    public int layout() {
        return R.layout.activity_contact;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.mail_list_white))
                .setRightTitle(getString(R.string.sure))
                .setEndButtonOnClickListener(v -> {
                    Intent intent = getIntent();
                    intent.putExtra("users", userInfos);
                    setResult(RESULT_OK, intent);
                    onBackPressed();
                })
                .setNavigationOnClickListener(v -> onBackPressed());
        userInfoPresenter = new UserInfoPresenter(this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter();
        adapter.setOnCheckedItemListener(position -> {
            Contact contact = adapter.getItem(position);
            if (contact == null || !contact.isChecked()) {
                return;
            }
            String temp = contact.getNumber().replace(" ", "");
            temp = temp.replace("-", "");
            userInfoPresenter.getUserInfo(this, temp);
        });
        rv.setAdapter(adapter);
        userInfos = new ArrayList<>();
        requestPermission();
    }

    public void requestPermission() {
        RxPermissions rxPermissions = new RxPermissions(this);
        rxPermissions.request(Manifest.permission.READ_CONTACTS)
                .as(RxLifecycleUtils.bindLifecycle(ContactActivity.this))
                .subscribe(granted -> {
                    if (granted) {
                        getData();
                    }
                });
    }

    private void getData() {
        List<Contact> result = new ArrayList<>();
        ContentResolver cr = ContactActivity.this.getContentResolver();
        Uri uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI;
        String[] projection = {
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
        };
        Cursor cursor = cr.query(uri, projection, null, null, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                result.add(new Contact(cursor.getString(0), cursor.getString(1)));
            }
            cursor.close();
        }
//        ArrayList<GroupMember> members = getIntent().getParcelableArrayListExtra("member");
//        if (members != null) {
//            for (GroupMember member : members) {
//                for (Contact contact : result) {
//                    String temp = contact.getNumber().replace(" ", "");
//                    temp = temp.replace("-", "");
//                    contact.setSelected(TextUtils.equals(member.getGroupMemberTel(), temp));
//                }
//            }
//        }
        adapter.setNewData(result);
    }

    @Override
    public void getSuccess(UserData info) {
        if (!userInfos.contains(info)) {
            userInfos.add(info);
        }
    }

    @Override
    public void getFail(String msg) {
        ToastUtils.show(this, msg);
    }

    @Override
    protected void onDestroy() {
        userInfoPresenter.detach();
        super.onDestroy();
    }
}
