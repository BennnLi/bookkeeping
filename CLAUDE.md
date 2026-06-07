# Bookkeeping Tool - Android 记账 App

## 项目概述
这是一个 Android 记账工具应用，使用 Kotlin + Jetpack Compose 开发。

## 技术栈
- Kotlin + Jetpack Compose + Material3
- Room 数据库 (本地存储)
- Hilt (依赖注入)
- Vico (图表库)
- Retrofit + OkHttp (汇率API)

## 开发规范
- 使用中文注释和文档
- 遵循 MVVM 架构
- 金额存储使用 Long (最小货币单位)
- 日期存储使用 epoch day

## 构建命令
```bash
# 构建 Debug APK
./gradlew assembleDebug

# 运行测试
./gradlew test

# 清理构建
./gradlew clean
```
