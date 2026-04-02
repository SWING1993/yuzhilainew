//val snapshotVersion : String? = System.getenv("COMPOSE_SNAPSHOT_ID")

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

//dependencyResolutionManagement {
//    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
//    repositories {
//        snapshotVersion?.let {
//            println("https://androidx.dev/snapshots/builds/$it/artifacts/repository/")
//            maven { url = uri("https://androidx.dev/snapshots/builds/$it/artifacts/repository/") }
//        }

//        google()
//        mavenCentral()
//        maven {
//            url = uri("https://jitpack.io")
//        }
//        maven {
//            url = uri("https://maven.aliyun.com/nexus/content/groups/public/")
//        }
//        // 配置HMS Core SDK的Maven仓地址。
//        maven { url = uri("https://developer.huawei.com/repo/") }
//        maven { url = uri("https://repo1.maven.org/maven2/") }
//    }
//}
include("app","common","imagewatcher")

