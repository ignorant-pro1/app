# 时晴（my_app）

一个集 **天气查询、技能规划、心得沉淀、注册登录** 于一体的 Android 应用。

- 应用名称：时晴
- 包名：`com.example.my_app`
- 最低系统要求：Android 7.0（API 24）及以上
- 构建语言：Java 11 + Kotlin DSL（Gradle）

## 项目简介

「时晴」是一个面向个人学习与生活管理的 Android 应用，围绕「天气」与「学习」两条主线设计：

- **天气查询**：实时获取今日天气与未来多日预报，并根据天气情况自动切换背景、给出舒适度 / 穿衣 / 学习建议；
- **技能规划**：为技能学习制定带起止时间的学习计划，支持按日期搜索与完成状态管理，并以图表直观统计每周 / 每月的学习时长；
- **心得沉淀**：随时记录学习心得与感悟，支持新增、编辑、批量删除，并展示最后更新时间；
- **注册登录**：本地账号注册与登录，支持记住账号密码、忘记密码（重置）等功能。

## 主要功能

### 1. 注册登录（register）
- 用户注册与登录，使用本地 SQLite 保存账号信息；
- 支持「记住账号密码」；
- 支持忘记密码，重置为默认密码 `123456`。

### 2. 天气查询（weather）
- 通过 OkHttp 异步请求天气 API，Gson 解析 JSON；
- 展示今日天气、温度、城市与日期；
- 展示未来多日预报列表；
- 根据天气（晴 / 多云 / 阴 / 雨）自动更换背景图；
- 根据天气给出对应的舒适度、穿衣、学习生活建议。

### 3. 技能规划（skill/plan）
- 创建技能学习计划：标题、内容、开始 / 结束时间（日期 + 时间选择器），自动计算持续时间；
- 计划列表支持编辑、删除、按开始时间（年 / 月 / 日）搜索；
- 支持计划完成状态切换；
- 使用 MPAndroidChart 绘制统计图表：
  - 本周学习时长柱状图（周一到周日）；
  - 本月学习时长折线图（1 号到月末）。

### 4. 心得沉淀（reflection）
- 新增、编辑、删除学习心得记录（标题 + 内容 + 日期）；
- 列表支持多选批量删除；
- 展示最近一次更新的时间。

## 技术栈

| 分类 | 技术 |
| --- | --- |
| 开发语言 | Java 11 |
| UI 框架 | AndroidX（AppCompat、Activity、ConstraintLayout）、Material Components |
| 页面导航 | ViewPager2 + TabLayout（TabLayoutMediator） |
| 列表展示 | RecyclerView |
| 本地存储 | SQLite（自封装 DAO / DatabaseHelper） |
| 网络请求 | OkHttp 4.12.0（异步回调） |
| JSON 解析 | Gson 2.10.1 |
| 图表统计 | MPAndroidChart v3.1.0 |
| 构建工具 | Gradle（Kotlin DSL，AGP 9.0.0），Gradle Wrapper |

## 项目目录结构

```
repo-1
├── app/
│   ├── build.gradle.kts          # 应用模块构建配置（依赖、SDK 版本等）
│   ├── proguard-rules.pro        # 混淆规则
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/my_app/
│       │   │   ├── MainActivity.java          # 主界面（ViewPager2 + TabLayout）
│       │   │   ├── ViewPagerAdapter.java      # 页面适配器（天气/技能规划/心得沉淀）
│       │   │   ├── ProfileFragment.java       # 个人中心（预留，未启用）
│       │   │   ├── base/                      # 通用基类（BaseFragment、BaseAdapter、BaseDbHelper 等）
│       │   │   ├── weather/                   # 天气模块（WeatherFragment、WeatherResponse、WeatherForecast）
│       │   │   ├── skill/plan/                # 技能规划模块（SkillPlansFragment、PlanActivity、TimeActivity、DAO 等）
│       │   │   ├── reflection/                # 心得沉淀模块（ReflectionFragment、ListActivity、DAO 等）
│       │   │   ├── register/                  # 注册登录模块（LoginActivity、RegisterActivity、UsersDao 等）
│       │   │   └── util/                      # 工具类（DateTimePickerHelper、SpUtil）
│       │   └── res/                           # 布局、图片、颜色、字符串等资源
│       ├── test/                              # 单元测试
│       └── androidTest/                       # 仪器测试
├── build.gradle.kts              # 项目级构建配置
├── settings.gradle.kts           # 项目设置（仓库、模块声明）
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml        # 依赖版本目录
│   └── wrapper/                  # Gradle Wrapper
├── gradlew / gradlew.bat         # Gradle 包装脚本
└── local.properties
```

## 如何构建与运行

本项目依赖 **Gradle**（已内置 Gradle Wrapper），推荐使用 **Android Studio** 直接打开 `repo-1` 目录即可完成构建与运行：

1. 使用 Android Studio 打开本项目根目录 `repo-1`（File → Open，选择 `repo-1` 文件夹）；
2. 等待 Gradle 同步完成（首次同步需联网下载依赖）；
3. 连接 Android 设备或启动模拟器（Android 7.0 / API 24 及以上）；
4. 点击 **Run ▶**（或执行 `./gradlew assembleDebug`）构建并安装应用；
5. 应用启动后进入注册 / 登录页，注册账号登录后即可使用天气查询、技能规划与心得沉淀等功能。

> 提示：天气数据通过 HTTP 接口获取，应用已开启 `usesCleartextTraffic`，模拟器 / 真机需具备网络访问权限。

### 命令行构建

```bash
# 在 repo-1 目录下
./gradlew assembleDebug        # 构建 Debug 包
./gradlew installDebug         # 安装到已连接的设备
./gradlew test                 # 运行单元测试
```
