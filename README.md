# 时晴 - 天气与个人成长管理应用

## 项目简介
"时晴"是一款集天气预报、技能规划、心得沉淀与用户管理于一体的 Android 应用。应用名称"时晴"寓意着对天气变化的关注以及对个人成长过程中的"晴雨"变化的记录与反思。

## 核心功能

### 1. 天气预报
- 实时天气数据获取与展示
- 未来天气预报（基于天气API）
- 天气图标可视化（晴天、多云、雨天等）

### 2. 技能规划
- 个人技能目标设定与跟踪
- 时间规划与进度管理
- 技能成长可视化图表

### 3. 心得沉淀
- 日常反思与经验记录
- 心得分类与标签管理
- 历史记录查看与检索

### 4. 用户系统
- 用户注册与登录
- 个人信息管理
- 数据本地存储与持久化

## 技术栈

- **开发语言**: Java
- **构建工具**: Gradle (Kotlin DSL)
- **UI框架**: ViewPager2, RecyclerView
- **网络通信**: OkHttp
- **数据解析**: Gson
- **图表展示**: MPAndroidChart
- **数据库**: SQLite (通过自定义 DbHelper 实现)

## 项目结构

```
repo-1/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/my_app/
│   │   │   │   ├── MainActivity.java          # 主界面
│   │   │   │   ├── ProfileFragment.java       # 个人资料页
│   │   │   │   ├── ViewPagerAdapter.java      # 页面适配器
│   │   │   │   ├── base/                      # 基础组件
│   │   │   │   ├── reflection/                # 心得沉淀模块
│   │   │   │   ├── register/                  # 注册登录模块
│   │   │   │   ├── skill/plan/                # 技能规划模块
│   │   │   │   └── weather/                   # 天气预报模块
│   │   │   └── res/                           # 资源文件
│   │   │       ├── drawable/                  # 图片资源
│   │   │       ├── layout/                    # 布局文件
│   │   │       └── values/                    # 字符串、颜色等资源
│   ├── build.gradle.kts                       # 模块构建配置
├── build.gradle.kts                           # 项目级构建配置
├── settings.gradle.kts                        # 项目设置
└── gradle/                                    # Gradle 配置
    ├── libs.versions.toml                     # 版本管理
    ── wrapper/                               # Gradle Wrapper
```

## 构建方式

项目采用 Gradle + Kotlin DSL 进行构建管理，支持标准的 Android 项目构建流程：
- 使用 `./gradlew assembleDebug` 构建调试版本
- 使用 `./gradlew assembleRelease` 构建发布版本
- 依赖管理通过 `libs.versions.toml` 统一维护

## 开发环境

- Android Studio 最新稳定版
- JDK 11+
- Android SDK API 28+

---
*项目持续迭代中，欢迎贡献与反馈*