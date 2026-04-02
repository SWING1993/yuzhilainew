package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.AlbumData;

import java.util.List;

public class CourseCollectContract {
    public interface View {

        void getDataSuccess(List<AlbumData> albums);

        void getDataFailure(int code, String message);
    }

    interface Presenter {
        void getCollect(Fragment fragment, int pageNo, int pageSize);
    }
}
