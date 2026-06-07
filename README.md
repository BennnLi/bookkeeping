# 记账工具 (Bookkeeping Tool)

一个简洁易用的 Android 记账应用，帮助您轻松管理个人财务。

## 功能特性

### 核心功能
- ✅ **记账管理** - 记录收入和支出，支持分类、备注、日期
- ✅ **分类系统** - 预置 15 个常用分类（10 支出 + 5 收入）
- ✅ **统计图表** - 月度/年度收支统计，饼图、柱状图、折线图
- ✅ **预算管理** - 设置月度预算，超支提醒
- ✅ **多币种支持** - 支持 11 种常见货币
- ✅ **汇率转换** - 实时汇率转换（需联网）

### 特色功能
- 🌙 深色模式支持
- 📱 Material Design 3 设计
- 🔒 纯本地存储，数据安全
- 🚀 支持 32 位和 64 位架构

## 技术栈

- **语言**: Kotlin
- **UI 框架**: Jetpack Compose + Material3
- **数据库**: Room
- **依赖注入**: Hilt
- **图表**: Vico + 自定义 Canvas
- **网络**: Retrofit + OkHttp（仅汇率 API）
- **架构**: MVVM

## 系统要求

- Android 8.0 (API 26) 及以上
- 支持 ARM 和 x86 架构

## 构建与运行

### 前提条件
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK 35

### 构建步骤

1. 克隆项目
```bash
git clone <repository-url>
cd bookkeeping-tool
```

2. 使用 Android Studio 打开项目

3. 等待 Gradle 同步完成

4. 运行应用
```bash
./gradlew assembleDebug
```

### 构建 APK

```bash
# 构建 Debug APK
./gradlew assembleDebug

# 构建 Release APK
./gradlew assembleRelease

# 构建所有架构的 APK
./gradlew assembleRelease

# 构建 AAB (用于 Google Play)
./gradlew bundleRelease
```

## 项目结构

```
app/src/main/java/com/example/bookkeeping/
├── BookkeepingApp.kt              # Application
├── MainActivity.kt                # 主 Activity
├── data/                          # 数据层
│   ├── local/                     # 本地数据库
│   ├── remote/                    # 网络 API
│   └── repository/                # 仓库
├── domain/                        # 领域层
│   ├── model/                     # 数据模型
│   └── usecase/                   # 用例
├── presentation/                  # 表现层
│   ├── navigation/                # 导航
│   ├── common/                    # 公共组件
│   ├── home/                      # 首页
│   ├── transaction/               # 交易
│   ├── statistics/                # 统计
│   ├── budget/                    # 预算
│   └── settings/                  # 设置
├── di/                            # 依赖注入
└── worker/                        # 后台任务
```

## 支持的货币

| 代码 | 名称 | 符号 |
|------|------|------|
| CNY | 人民币 | ¥ |
| USD | 美元 | $ |
| EUR | 欧元 | € |
| GBP | 英镑 | £ |
| JPY | 日元 | ¥ |
| KRW | 韩元 | ₩ |
| HKD | 港币 | HK$ |
| TWD | 新台币 | NT$ |
| SGD | 新加坡元 | S$ |
| AUD | 澳元 | A$ |
| CAD | 加元 | C$ |

## 许可证

本项目采用 Apache License 2.0 许可证。

## 联系方式

如有问题或建议，请提交 Issue 或 Pull Request。
