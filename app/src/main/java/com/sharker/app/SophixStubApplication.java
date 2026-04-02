package com.sharker.app;

import android.content.Context;
import android.content.pm.PackageManager;

import androidx.annotation.Keep;

import com.taobao.sophix.PatchStatus;
import com.taobao.sophix.SophixApplication;
import com.taobao.sophix.SophixEntry;
import com.taobao.sophix.SophixManager;

/**
 * Sophix入口类，专门用于初始化Sophix，不应包含任何业务逻辑。
 * 此类必须继承自SophixApplication，onCreate方法不需要实现。
 * 此类不应与项目中的其他类有任何互相调用的逻辑，必须完全做到隔离。
 * AndroidManifest中设置application为此类，而SophixEntry中设为原先Application类。
 * 注意原先Application里不需要再重复初始化Sophix，并且需要避免混淆原先Application类。
 * 如有其它自定义改造，请咨询官方后妥善处理。
 */
public class SophixStubApplication extends SophixApplication {
    public static boolean HOTFIX_NEED_RESTART = false;
    public static final String ALI_APP_ID = "24708088-1";
    public static final String ALI_SECRET = "fa44907bcfc4db07e9b652472cc47fd6";
    public static final String ALI_RSA = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQC2xQpklQbmJDz2wThccLdDIScrFObmIQGX/dTotybLJHtwpQU6yhfT/WWWynmjhHp47kr6XkKLnOKCs4xazAesKOTH5ZYrBs8IQajqc5ljM5IDQgPAYYFQgRiz3J4QzBNGIj1s4VSQpy0BqQO3ylAllSmof2Pwxuxft+yEa14gSgqgKnajAxffngHPxP7VdstSD/uEt29zmQ9OyFDxCGlU5v0XGal2tZg26905U5xCZb3fT+PEgie06BJJW+uRPFjiy1iGJvh+Gu7Wrhn2KjLeVI4DZjSQkFjBoGch/K7Xl8iFU4MaeqpGRfEcr3VYx5823cipGR3qoGJ3GIok9/BBAgMBAAECggEAWq5Ajc7y8VSherw7PoIeKwxT5qgkN6HArKyf6iaU9M1RAX6eraB/WgqrULl8yIh+S2nPgZEq6yIXsEltJc99LwnLGPLsIsTqC2qoaEqanAGGPF+QhO7bvhmPLA4VzreyCGYMm+zgjDSlu+Ejmxih00PCu3sZFulbddJHYxvyQ4oiPoZcj4afkq6fwwfZjNJaHQZ39aEVVZJM3EMToEJW0hViB9DfCbtrc5cuyoAiXn8EXjkGdnOlUo8SHwUxRIgkJd/M7FgupKaxHo5urUm0DPpFkUGwLurQlPIK8N34AqEjugh0QZRuS8J2BaqWvuQ5emjLRKJCTxhXct9scM40wQKBgQDYj8qNT75ewD7HZMrc//My4d3Zi0M58nNz+N5YbFfzQICDrIDjrSCUENeYwNnyTscaZzQZERhgYUVGGRVXdUQG6NdRrTDR6icZJNJfXU7dtFvnypao4qms6UUSMBV/klc3i/TeRGYxPmgE/hNJMCdIrWXmEMCmupHDJELpwk2cJQKBgQDYDdm6/EMPpx4VRosuPJa4OAJZ725kH55UJKERNqLdJnmm8dU3E2l0BEx+Zym615y5+fCcUSQWkz8+1c3V0eOn7ybdVvP8VyFr5xVpsiRaPpyj/Vv9TGCtCzIsI79/YcZrydCouasp88znDF8K/Fs9w21ysS5OTNoCp/d8a2Y67QKBgQCAxD7z906CmFy7wrq83ZOF1bdL+vpmIjtz4a6TdRh2kwvXP2MD/ZU5dSo8sa7l3OGWWXco0HlmFXBTVebSse9ZDGm7LvewWUIWOUa9XYXfXbaoBFXA5cVuAuYHAoBF8oXZiWZ4IsOA1FKVZV2iTveMx02nlp52hMjW92CyDc6H4QKBgQCxcK6hIwzwjg/m6UjlcF1Ybqd/tWS0VkNyV6LwwC6B8ld3BKZX1VmGLwGjzpY3HV1aYCt8NietYsFOmcmzEe4mvgLtRbycQfLw65hqdiPk+gcrp6klHtVHSSqrlbBwrZyIafc0m0g37EMcfsyP+TH2R8pbp6igJf3msIxRYuNTAQKBgCTXEvihBJTV4GKXiUT1/ohR7thVKPGg5QEPlDmllUiFpJ2UR0FMV+BbmJnh75gFzGoPRJ3n0vtcyb/bzYwochfv8qzUb1Ho2yzo8Yv+Nol7VmNuOx78ogw9gKcuAOBwIbrl4e9xGj66ikrSmWIKh/2cUBpHv/Dbwx4UB8fge7+K";
    public static SophixStubApplication mInstance;
    // 此处SophixEntry应指定真正的Application，并且保证RealApplicationStub类名不被混淆。
    @Keep
    @SophixEntry(App.class)
    public static class RealApplicationStub {
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        initSophix();
        mInstance = this;
    }

    private void initSophix() {
        String appVersion = "0.0.0";
        try {
            appVersion = this.getPackageManager()
                    .getPackageInfo(this.getPackageName(), 0)
                    .versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        SophixManager.getInstance().setContext(this)
                .setAppVersion(appVersion)
                .setAesKey(null)
                .setSecretMetaData(ALI_APP_ID, ALI_SECRET, ALI_RSA)
                .setEnableDebug(true)
                .setEnableFullLog()
                .setPatchLoadStatusStub((i, i1, s, i2) -> {
                    if (i1 == PatchStatus.CODE_LOAD_SUCCESS) {
                        // 表明补丁加载成功
                    } else if (i1 == PatchStatus.CODE_LOAD_RELAUNCH) {
                        // 表明新补丁生效需要重启. 开发者可提示用户或者强制重启;
                        // 建议: 用户可以监听进入后台事件, 然后应用自杀
                        HOTFIX_NEED_RESTART = true;
                    } else {
                        // 其它错误信息, 查看PatchStatus类说明
                    }
                })
                .initialize();
    }

}