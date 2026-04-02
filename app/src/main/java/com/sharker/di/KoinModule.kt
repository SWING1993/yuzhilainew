package com.sharker.di

import android.content.ComponentName
import android.content.Context
import androidx.room.Room
import com.common.wheel.DatePickDialogFragment
import com.sharker.BuildConfig
import com.sharker.app.Constant
import com.sharker.db.AppDatabase
import com.sharker.dialog.BottomInputDialog
import com.sharker.dialog.BottomListDialog
import com.sharker.dialog.MessageTipDialog
import com.sharker.dialog.UpdateTipDialog
import com.sharker.http.*
import com.sharker.ui.*
import com.sharker.ui.entry.fragment.MyEntryFragment
import com.sharker.ui.entry.fragment.MySpellGroupFragment
import com.sharker.ui.entry.viewmodel.EntryViewModel
import com.sharker.ui.entry.viewmodel.SpellGroupViewModel
import com.sharker.ui.group.fragment.GroupInfoFragment
import com.sharker.ui.group.fragment.GroupManageFragment
import com.sharker.ui.interperBook.viewmodel.InterperBookModel
import com.sharker.ui.interperBook.viewmodel.MediaItemTeachViewModel
import com.sharker.ui.lesson.ConsultantFragment
import com.sharker.ui.lesson.LectureFragment
import com.sharker.ui.lesson.OfflineCourseFragment
import com.sharker.ui.lesson.RecommendFragment
import com.sharker.ui.lesson.fragment.IntroduceFragment
import com.sharker.ui.lesson.fragment.PositionFragment
import com.sharker.ui.lesson.fragment.SelectionFragment
import com.sharker.ui.lesson.fragment.TestFragment
import com.sharker.ui.live.action.CourseItemFragment
import com.sharker.ui.live.action.InteractItemFragment
import com.sharker.ui.live.action.PptItemFragment
import com.sharker.ui.main.ActionDialogFragment
import com.sharker.ui.main.MainFragment
import com.sharker.ui.main.PolicyDialogFragment
import com.sharker.ui.shop.fragment.BooksFragment
import com.sharker.ui.user.OfflinePurchasedFragment
import com.sharker.ui.user.OnlinePurchasedFragment
import com.sharker.ui.user.dialog.VideoDialogFragment
import com.sharker.ui.user.fragment.BeauticianFragment
import com.sharker.ui.user.fragment.CustomerDataFragment
import com.sharker.ui.user.fragment.StoreFragment
import com.sharker.ui.user.fragment.UserFragment

import com.sharker.viewmodel.*
import com.sharker.voice.AudioService
import com.sharker.voice.MusicServiceConnection
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.fragment.dsl.fragment
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/16 10:28
 */
val networkModule = module {

    fun provideCommonOkHttpClient(context: Context): OkHttpClient {
        return OkHttpClient.Builder()
            .addNetworkInterceptor(HttpLoggingInterceptor(object : HttpLoggingInterceptor.Logger {
                override fun log(message: String) {
                    Timber.tag("OKHTTP").d(message)
                }
            }).apply {
                level = if (BuildConfig.DEBUG)
                    HttpLoggingInterceptor.Level.BODY
                else HttpLoggingInterceptor.Level.NONE
            })
            .authenticator(TokenAuthenticator(context))
            .addNetworkInterceptor(OnlineCacheInterceptor())
            .addInterceptor(OfflineCacheInterceptor(context))
            .addInterceptor(TokenInterceptor(context))
            .addInterceptor(HeaderInterceptor())
            .cache(Cache(context.cacheDir, 20971520L))
            .connectTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
            .build()
    }

    fun provideProgressOkHttpClient(listener: OnProgressListener?): OkHttpClient {
        return OkHttpClient.Builder()
            .addNetworkInterceptor(object : Interceptor {
                override fun intercept(chain: Interceptor.Chain): Response {
                    val originalResponse: Response = chain.proceed(chain.request())
                    return originalResponse.newBuilder()
                        .body(ProgressResponseBody(originalResponse.body) { p1, p2, p3 ->
                            listener?.onProgress(p1, p2, p3)
                        }).build()
                }
            })
            .connectTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
            .build()
    }

    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .client(client)
            .baseUrl(BuildConfig.base_url)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    factory(named("common")) { provideCommonOkHttpClient(androidContext()) }

    factory(named("progress")) { provideProgressOkHttpClient(get()) }

    single { provideRetrofit(get(named("common"))) }

    single { get<Retrofit>().create(RequestService::class.java) }

    single { ApiRepository(get()) }

    single {
        MusicServiceConnection(
            androidContext().applicationContext,
            ComponentName(androidContext().applicationContext, AudioService::class.java)
        )
    }

    single {
        Room.databaseBuilder(
            androidContext().applicationContext,
            AppDatabase::class.java,
            "yuzhilai.db"
        ).fallbackToDestructiveMigration().build()
    }
}

val viewModelModule = module {
    viewModel { MainViewModel(get()) }
    viewModel { AudioBrowseViewModel(get()) }
    viewModel { MediaItemViewModel(get(), get()) }
    viewModel { MediaItemTeachViewModel(get(), get()) }
    viewModel { AboutUsViewModel(get()) }

    viewModel { LiveBrowseViewModel(get(), get()) }

    viewModel { Data58ViewModel(get()) }
    viewModel { CustomerProfileViewModel(get()) }
    viewModel { ConsultDetailViewModel(get()) }
    viewModel { ConsultantViewModel(get()) }
    viewModel { TrainViewModel(get()) }
    viewModel { LectureViewModel(get()) }
    viewModel { PurchasedOnlineViewModel(get()) }
    viewModel { PurchasedOfflineViewModel(get()) }
    viewModel { SearchViewModel(get(), get()) }
    viewModel { ShoppingCartViewModel(get()) }
    viewModel { AlbumDetailViewModel(get(), get()) }
    viewModel { CoursePayViewModel(get()) }
    viewModel { AccountViewModel(get()) }
    viewModel { OrderConfirmViewModel(get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { UserViewModel(get()) }
    viewModel { BookViewModel(get()) }
    viewModel { CollegeViewModel(get()) }
    viewModel { PositionViewModel(get()) }
    viewModel { UnRegisterViewModel(get()) }
    viewModel { LiveCourseViewModel(get()) }
    viewModel { RecommendViewModel(get()) }
    viewModel { ActionViewModel(get()) }
    viewModel { SplashViewModel(get()) }
    viewModel { NoteViewModel(get()) }
    viewModel { MyNoteViewModel(get()) }
    viewModel { SelfModel(get()) }
    viewModel { NoteDeleteViewModel(get()) }
    viewModel { LearnViewModel(get()) }
    viewModel { GroupDetailViewModel(get()) }
    viewModel { GroupNewViewModel(get()) }
    viewModel { GroupContactViewModel(get()) }
    viewModel { GroupViewModel(get()) }
    viewModel { GroupKickViewModel(get()) }
    viewModel { LiveTopicViewModel(get()) }
    viewModel { EntryViewModel(get()) }
    viewModel { SpellGroupViewModel(get()) }
    viewModel { InterperBookModel(get(),get()) }


}

val fragmentModule = module {
    fragment { CourseItemFragment() }
    fragment { PptItemFragment() }
    fragment { InteractItemFragment() }

    fragment { UpdateTipDialog().also { it.setData(get()) } }
    fragment { MessageTipDialog() }

    fragment { BeauticianFragment() }
    fragment { StoreFragment() }
    fragment { CustomerDataFragment() }

    fragment { DatePickDialogFragment() }

    fragment { RecommendFragment() }
    fragment { OfflineCourseFragment() }
    //策略班报名
    fragment { LectureFragment() }
    fragment { MyEntryFragment() }
    fragment { MySpellGroupFragment() }
    fragment { PositionFragment() }
    fragment { ConsultantFragment() }
    fragment { OnlinePurchasedFragment() }
    fragment { OfflinePurchasedFragment() }
    fragment { IntroduceFragment() }
    fragment { SelectionFragment() }
    fragment { TestFragment() }
    fragment { PolicyDialogFragment() }
    fragment { MainFragment() }
    fragment { BooksFragment() }
    fragment { UserFragment() }
    fragment { NowPlayingFragment() }
    fragment { CourseFragment() }
    fragment { OnlineCourseFragment() }
    fragment { LiveCourseFragment() }
    fragment { NewDescDialogFragment() }
    fragment { NoteCourseFragment() }

    fragment { BottomInputDialog() }
    fragment { MyNoteDetailFragment() }
    fragment { MyLearnFragment() }
    fragment { LearnRankFragment() }
    fragment { GroupManageFragment() }
    fragment { GroupInfoFragment() }
    fragment { BottomListDialog() }
    fragment { LiveTopic1stFragment() }
    fragment { LiveTopic2ndFragment() }
    fragment { VideoDialogFragment() }
    fragment { ActionDialogFragment() }

}

val appModules = arrayOf(networkModule, viewModelModule, fragmentModule)