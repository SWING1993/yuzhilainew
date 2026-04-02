buildscript {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
        maven { url = uri("https://maven.aliyun.com/nexus/content/groups/public/") }
        maven { url = uri("https://maven.aliyun.com/nexus/content/repositories/releases/") }
        // 配置HMS Core SDK的Maven仓地址。
        maven { url = uri("https://developer.huawei.com/repo/") }
        maven { url = uri("https://repo1.maven.org/maven2/") }
    }
//    dependencies {
//        classpath(libs.android.gradlePlugin)
//        classpath(libs.kotlin.gradlePlugin)
//    }
}

subprojects {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
        maven { url = uri("https://maven.aliyun.com/nexus/content/groups/public/") }
        maven { url = uri("https://maven.aliyun.com/nexus/content/repositories/releases/") }
        // 配置HMS Core SDK的Maven仓地址。
        maven { url = uri("https://developer.huawei.com/repo/") }
        maven { url = uri("https://repo1.maven.org/maven2/") }
    }
}

plugins {
    id("com.android.application") version "7.4.2" apply false
    id("com.android.library") version "7.4.2" apply false
    id("org.jetbrains.kotlin.android") version "1.7.20" apply false
}
