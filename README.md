#### 与后台返回数据默认配置：

1. ##### 接口资源域名：

- 文件域名：oss.yuzhilai.com
- 接口域名：app.yuzhilai.com
- 网页域名：api.yuzhilai.com
- 媒体域名：vod.yuzhilai.com

#### 项目架构

1. 模式：MVP
2. 网络请求：Retrofit+OkHttp+Rxjava2+Gson+Autodispose
3. 数据库：GreenDao
4. 视频播放器： dkplayer([github地址](https://github.com/Doikki/DKVideoPlayer))
5. 阿里相关：

- 阿里云推送
- 小米、华为辅助推送
- 阿里云反馈
- 阿里热更新

6.友盟统计与社会化分享

7.bugly日志统计

#### 项目结构

​		[libs](app/libs):第三方lib包

​		[bitubi.jks](app/bitubi.jks):签名文件（密钥信息保存在[gradle.properties](gradle.properties)文件中）

[^mapping.txt:混淆生成文件]: 打基准包时生成，在打补丁包之前需要将基准包生成的该文件复制到app目录下

[^proguard-rules.pro:混淆配置文件]: 打基准包时需要打开`-printmapping mapping.txt`打补丁包时要切换`-applymapping mapping.txt`

​	config:配置文件

​		app.gradle：配置的是各项版本号与依赖

​		source.gradle：配置的是资源文件的分包

​			res：资源文件是系统资源存储位置

​			 res-lib：资源文件下

#### 项目主体

包名：com.sharker

[app](app/src/main/java/com/sharker/app)包：Application，常量表与阿里热更新所必要的类SophixStubApplication（具体请查看[文档](https://help.aliyun.com/product/51340.html?spm=a2c4g.11186623.6.540.6f1b6399OhXE6G)）

[base](app/src/main/java/com/sharker/base)：各种基类

bean：各种实体类

[http](app/src/main/java/com/sharker/http)：数据库相关类，网络请求相关类封装

[image](app/src/main/java/com/sharker/image)：图片浏览器，图片加载器，图片选择器

player：自定义音频播放类（本来翻新项目想使用基于MediaSessionCompat的构造音乐播放器，奈何水平有限，本项目音频又属于次要地位，故常规封装了下使用，待优化）

provider:声明的ContentProvider——FileProvider类

receiver：BroadCastReceiver相关类，包括阿里推送的receiver，热更新状态receiver,网络变化receiver和receiver工具类

service:应用内更新相关类

> ui:

- ​	[account](app/src/main/java/com/sharker/ui/account):登陆


- ​	[commmon](app/src/main/java/com/sharker/ui/common):公用项


- ​	[consult](app/src/main/java/com/sharker/ui/consult):咨询案例


- ​	[group](app/src/main/java/com/sharker/ui/group):小组


- ​	[lesson](app/src/main/java/com/sharker/ui/lesson):课程


- ​	[live](app/src/main/java/com/sharker/ui/live):直播


- ​	[main](app/src/main/java/com/sharker/ui/main):splash,main,update,action,H5,深度链接


- ​	[shop](app/src/main/java/com/sharker/ui/shop)：书城


- ​	[user](app/src/main/java/com/sharker/ui/user):用户中心


[util](app/src/main/java/com/sharker/util):帮助类

[video](app/src/main/java/com/sharker/video):播放器相关类

[view](app/src/main/java/com/sharker/view),[widget](app/src/main/java/com/sharker/widget):自定义控件

[wxapi](app/src/main/java/com/sharker/wxapi):你懂的

#### 打包

未分渠道，目前上綫的平臺有小米開放平臺、華爲開發者聯盟，騰訊開放平臺

