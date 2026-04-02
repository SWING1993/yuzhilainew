package com.sharker.app;

public class Constant {
    /**
     * 是否需要重启
     */
    public static final String PLATFORM = "Android";
    public static final String SP_NAME = "yuzhilai_sharedpreferences";
    public static final String GUIDE_SHOW = "guide_show";
    public static final String OPERATOR = "operator_play";
    public static final int NOTIFY_ID = 0x005;
    public static final String NOTIFICATION_CHANNEL_ID = "yuzhilai";
    public static final String NOTIFICATION_CHANNEL_NAME = "yuzhilai_channel";
    public static final String ALI_APPCODE = "3c9cce65cffc40758397781e8ee6b858";

    public static final String WX_APP_ID = "wx77e6e1d9067a98f6";
    public static final String WX_APP_SECRET = "b89710e0c0594308f09b57395a7fa37e";
    public static final String QQ_APP_ID = "1106119330";
    public static final String QQ_APP_SECRET = "MXEM5K6LAYNvmDAf";
    public static final String ALI_KEY = "24708088";
    public static final String ALI_SECRET = "fa44907bcfc4db07e9b652472cc47fd6";
    public static final String UM_APP_KEY = "5a990c3da40fa351b20002a6";
    public static final String XIAOMI_ID = "2882303761517595840";
    public static final String XIAOMI_KEY = "5151759520840";
    public static final String LINKED_KEY = "91c688e378385393e0f644b4ad32c1e1";

    public static final String DOMAIN_URL = "https://oss.yuzhilai.com/";
    public static final String SEARCH_HISTORY = "search_history";


    public static final int REQUEST_PHONE = 1000;
    public static final int REQUEST_CAPTCHA = 1001;
    public static final int REQUEST_ADD_EDIT_ADDRESS = 1002;
    public static final int REQUEST_ADDRESS = 1003;
    public static final int REQUEST_ADD_MEMBER = 1004;
    public static final int REQUEST_CREATE_GROUP = 1005;
    public static final int REQUEST_SCREEN = 1006;
    public static final int REQUEST_INVOICE = 1007;
    public static final int REQUEST_INSTALL_REQUEST = 1008;
    public static final int REQUEST_GET_ALI = 1009;
    public static final int REQUEST_TABSELECT = 1010;
    public static final int REQUEST_COURSE_PAY = 1011;

    public static final int TYPE_PROVINCE = 0;
    public static final int TYPE_CITY = 1;
    public static final int TYPE_DISTRICT = 2;

    public static final String CACHE_FILE_VALUE = "Cache";
    //查询缓存的Cache-Control设置，为if-only-cache时只查询缓存而不会请求服务器，max-stale可以配合设置缓存失效时间
    public static final String CACHE_CONTROL_CACHE = "public, only-if-cached, max-stale=36000";
    public static final String CACHE_CONTROL_NETWORK = "public, max-age=180";
    public static final long TIMEOUT = 10L;

    public static final String SUPER_PRICE = "888";
    public static final String SKILL_PRICE = "998.0";
    public static final String _58_PRICE = "998.0";
    public static final String MANAGE_PRICE = "1998.0";
    public static final String MARKET_PRICE = "1998.0";

    public static final String ACTION_DOWNLOAD_PROGRESS = "action_download_progress";
    public static final String ACTION_DOWNLOAD_COMPLETE = "action_download_complete";
    public static final String ACTION_DOWNLOAD_ERROR = "action_download_error";

    public static final String ACTION_WX_PAY_SUCCESS = "action_wx_pay_success";
    /**
     * 首页直播预约成功
     */
    public static final String LIVE_RESERVE = "live_reserve";

    /**
     * 2.1 腾讯云 SDKAppId，需要替换为您自己账号下的 SDKAppId。
     * <p>
     * 进入腾讯云直播[控制台-直播SDK-应用管理](https://console.cloud.tencent.com/live/license/appmanage) 创建应用，即可看到 SDKAppId，
     * 它是腾讯云用于区分客户的唯一标识。
     */
    public static final int SDKAPPID = 1400288768;

    /**
     * 2.2 计算签名用的加密密钥，获取步骤如下：
     * <p>
     * step1. 进入腾讯云直播[控制台-直播SDK-应用管理](https://console.cloud.tencent.com/live/license/appmanage)，如果还没有应用就创建一个，
     * step2. 单击您的应用，进入"应用管理"页面。
     * step3. 点击“查看密钥”按钮，就可以看到计算 UserSig 使用的加密的密钥了，请将其拷贝并复制到如下的变量中。
     * 如果提示"请先添加管理员才能生成公私钥"，点击"编辑"，输入管理员名称，如"admin"，点"确定"添加管理员。然后再查看密钥。
     * <p>
     * 注意：该方案仅适用于调试Demo，正式上线前请将 UserSig 计算代码和密钥迁移到您的后台服务器上，以避免加密密钥泄露导致的流量盗用。
     * 文档：https://cloud.tencent.com/document/product/647/17275#Server
     */
    public static final String SECRETKEY = "b7ce67bdc270fdd1bb560e6413fcff0fe6baf74f99ce3d7b7c5afd3f3311e2f2";

    /**
     * 2.3 签名过期时间，建议不要设置的过短
     * <p>
     * 时间单位：秒
     * 默认时间：7 x 24 x 60 x 60 = 604800 = 7 天
     */
    public static final int EXPIRETIME = 604800;
    public static final int IM_TIP = 2;
    public static final int IM_TEXT_TYPE = 3;
    public static final int IM_LOGIN_EXCEPTION = 4;
    public static final int IM_INIT_EXCEPTION = 5;

    public static final String KEY_REAL_NAME = "real_name";
    public static final String KEY_ALI = "key_ali";

    public static final String KEY_URL= "url";
    public static final String KEY_LOG="com.sharker.key_log";
    public static final String KEY_MSG="com.sharker.key_msg";
    public static final String LOGIN="com.sharker.login";
    public static final String LOGOUT="com.sharker.key_logout";
    public static final String PERSONAL_UPDATE="com.sharker.personal_update";
    public static final String PERSONAL_BADGE="com.sharker.badgeTime";
}
