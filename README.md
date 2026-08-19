# 时晴 —— 个人成长助手 App

> 一款集天气服务、技能规划、心得沉淀与用户管理于一体的 Android 应用，助你晴雨皆宜，稳步前行。

---

## 📌 项目简介

“时晴”是一款轻量级 Android 原生应用（Java 11），面向个人成长场景设计。通过整合实时天气信息与个性化建议，结合技能目标管理与反思记录功能，为用户提供「环境感知 + 行动引导 + 成长复盘」三位一体的日常支持。

应用采用模块化架构，代码清晰分层，适合 Android 初学者学习与二次开发。

---

## 🧩 功能模块

| 模块 | 描述 |
|------|------|
| **天气中心** | 调用第三方 API 获取广州实时天气与7日预报；根据天气类型（晴/云/雨）动态切换背景图，并展示舒适度、穿衣、学习三类生活建议。 |
| **技能规划** | 支持创建技能学习计划，设定起止时间与目标名称；以列表形式展示所有规划，支持增删操作。 |
| **心得沉淀** | 记录每日反思与感悟，支持标题、正文、日期录入；数据持久化至本地 SQLite 数据库。 |
| **用户系统** | 提供注册与登录功能，用户名密码校验，用户数据本地存储（SQLite）。 |

---

## ⚙️ 技术选型

- **构建工具**：Gradle Kotlin DSL (`build.gradle.kts`)
- **语言**：Java 11（`compileOptions.sourceCompatibility = JavaVersion.VERSION_11`）
- **SDK**：Android SDK 36（`targetSdk = 36`，`minSdk = 24`）
- **网络层**：OkHttp 4.12 + Gson 2.10.1（异步请求 + JSON 解析）
- **UI 导航**：ViewPager2 + TabLayout 实现主界面四标签页切换
- **数据存储**：SQLite（自定义 `BaseDbHelper` 封装，含 `UsersDatabaseHelper` / `ReflectionDbHelper` / `SkillPlanDbHelper`）
- **依赖库**：
  - `androidx.appcompat`, `material`, `constraintlayout`
  - `androidx.viewpager2:viewpager2:1.0.0`
  - `androidx.recyclerview:recyclerview:1.3.2`
  - `com.github.PhilJay:MPAndroidChart:v3.1.0`（声明但暂未使用）

---

## 🛠️ 构建与运行

### 前置条件
- Android Studio ≥ 2022.3
- JDK 11+
- Android 模拟器（API 24+）或真机调试设备

### 构建步骤
```bash
# 克隆后进入项目根目录
./gradlew assembleDebug
# 或直接在 Android Studio 中点击 Run
```

### 运行说明
1. 首次启动需完成注册 → 登录；
2. 主界面底部 Tab 可切换四大功能模块；
3. 天气模块自动加载广州数据（API Key 已内置，仅限测试）；
4. 所有用户数据与规划/心得均本地存储，卸载即清除。

---

## 📂 项目结构概览

```
repo-1/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/my_app/
│   │   │   ├── MainActivity.java               # 主入口
│   │   │   ├── base/                           # 基础抽象类（BaseFragment, BaseDbHelper等）
│   │   │   ├── register/                       # 用户注册登录模块
│   │   │   ├── weather/                        # 天气模块（含网络请求与 UI）
│   │   │   ├── skill/plan/                     # 技能规划模块
│   │   │   └── reflection/                     # 心得沉淀模块
│   │   └── res/                                # 资源文件（布局、drawable、strings等）
│   └── build.gradle.kts                        # 模块构建配置
├── build.gradle.kts                            # 项目级构建配置
├── settings.gradle.kts
└── gradle/                                     # Gradle 配置与 wrapper
```

---

> ✅ 本 README 基于当前代码库（截至 2025-04）生成，内容准确反映项目现状。  
> 📝 如需扩展功能（如图表可视化、离线地图、多城市支持），欢迎贡献 PR！