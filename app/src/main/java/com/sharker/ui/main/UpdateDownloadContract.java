package com.sharker.ui.main;

import androidx.fragment.app.Fragment;

import java.io.File;

public interface UpdateDownloadContract {
    interface View {

        void onProgress(long read, long count, boolean done);

        void onError(String error);

        void onSuccess();

    }

    interface Presenter {
        void download(Fragment fragment, String url, File file);
    }
}
