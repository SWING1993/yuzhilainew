package com.sharker.ui.shop.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.book.BookType;

import java.util.List;

public class BookContract {
    public interface View {

        void getDataSuccess(List<BookType> bookTypes);

        void getDataFailure(int code, String msg);
    }

    interface Presenter {
        void getBook(Fragment fragment);
    }
}
