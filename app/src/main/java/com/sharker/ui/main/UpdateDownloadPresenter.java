package com.sharker.ui.main;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.http.CustomInterceptor;
import com.sharker.http.OkHttpClientFactory;
import com.sharker.http.ProgressResponseBody;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import timber.log.Timber;

public class UpdateDownloadPresenter extends BasePresenter<UpdateDownloadContract.View>
        implements UpdateDownloadContract.Presenter {

    public UpdateDownloadPresenter(UpdateDownloadContract.View view) {
        super(view);
    }

    @Override
    public void download(Fragment fragment, String url, File file) {
        Observable.create(emitter -> {
            OkHttpClient client = OkHttpClientFactory.getInstance().getOkHttpClient(
                    new CustomInterceptor() {
                        @NotNull
                        @Override
                        public Response intercept(@NotNull Chain chain) throws IOException {
                            Response originalResponse = chain.proceed(chain.request());
                            return originalResponse.newBuilder()
                                    .body(new ProgressResponseBody(originalResponse.body(),
                                            (read, count, done) ->
                                                    getView().onProgress(read, count, done))).build();
                        }
                    }.setNetInterceptor(true));
            Request request = new Request.Builder().url(url).build();
            Response response = client.newCall(request).execute();
            InputStream is = null;
            FileOutputStream fos = null;
            byte[] buf = new byte[1024];
            int len;
            try {
                if (response.isSuccessful() && response.body() != null) {
                    is = response.body().byteStream();
                    fos = new FileOutputStream(file);
                    while ((len = is.read(buf)) != -1) {
                        fos.write(buf, 0, len);
                    }
                    fos.flush();
                    emitter.onNext(file);
                } else {
                    emitter.onError(new Exception(response.message()));
                }
            } catch (IOException e) {
                emitter.onError(e);
            } finally {
                try {
                    if (is != null) is.close();
                    if (fos != null) fos.close();
                } catch (IOException e) {
                    Timber.e(e);
                }
            }
            emitter.onComplete();
        })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(aVoid -> getView().onSuccess(),
                        throwable -> getView().onError(throwable.getMessage()));
    }


}
