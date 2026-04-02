package com.sharker.ui.shop.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.book.BookType;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class BookPresenter extends BasePresenter<BookContract.View> implements BookContract.Presenter {

    public BookPresenter(BookContract.View view) {
        super(view);
    }

    @Override
    public void getBook(Fragment fragment) {
        RetrofitFactory.getInstance().getApiService()
                .getBook()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity<List<BookType>>>() {
                    @Override
                    public void onSuccess(BaseEntity<List<BookType>> arrayListBaseEntity) {
                        getView().getDataSuccess(arrayListBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getDataFailure(code, message);
                    }
                });
    }
}
