# Android 记账工具 App 实现计划

## 技术选型

| 决策 | 选择 | 理由 |
|------|------|------|
| 语言 | Kotlin | Android 官方推荐 |
| UI框架 | Jetpack Compose + Material3 | 声明式UI，现代化 |
| 数据库 | Room | 本地存储，类型安全 |
| DI | Hilt | Android 标准，与 Compose 集成好 |
| 图表 | 自定义 Canvas (饼图) + Vico (折线/柱状图) | Vico 不支持饼图 |
| 金额存储 | `Long` (分) | 避免浮点精度问题 |
| 日期存储 | `Long` (epoch day) | 简单范围查询 |
| 月份表示 | `String` "YYYY-MM" | 可排序，查询简单 |
| 偏好存储 | DataStore | 比 SharedPreferences 更现代 |
| 汇率数据 | 本地预置 + 在线API (可选) | 离线可用，联网时可更新 |
| 网络 | Retrofit + OkHttp (仅汇率API) | 仅用于获取汇率，非核心依赖 |
| ABI支持 | armeabi-v7a + arm64-v8a + x86 + x86_64 | 兼容32位和64位设备 |

---

## 项目结构

```
app/src/main/java/com/example/bookkeeping/
├── BookkeepingApp.kt              # Application (@HiltAndroidApp)
├── MainActivity.kt                # 单 Activity
├── data/
│   ├── local/
│   │   ├── BookkeepingDatabase.kt
│   │   ├── dao/ (TransactionDao, CategoryDao, BudgetDao, CurrencyDao)
│   │   ├── entity/ (TransactionEntity, CategoryEntity, BudgetEntity, ExchangeRateEntity)
│   │   ├── converter/Converters.kt
│   │   └── database/ (PredefinedData.kt, PredefinedCurrencies.kt)
│   ├── remote/
│   │   ├── api/ExchangeRateApi.kt         # Retrofit 接口
│   │   └── dto/ExchangeRateResponse.kt    # API 响应 DTO
│   └── repository/ (TransactionRepo, CategoryRepo, BudgetRepo, StatisticsRepo, CurrencyRepo)
├── domain/model/ (Transaction, Category, Budget, TransactionType, Currency, etc.)
├── domain/usecase/ (ConvertCurrencyUseCase, GetExchangeRateUseCase)
├── presentation/
│   ├── navigation/ (AppNavigation, BottomNavItem)
│   ├── common/
│   │   ├── components/ (TransactionCard, CategoryChip, AmountDisplay, CurrencySelector, etc.)
│   │   ├── theme/ (Theme.kt, Color.kt, Type.kt)
│   │   └── util/ (WindowInsetsHelper.kt, ScreenSizeHelper.kt)
│   ├── home/ (HomeScreen, HomeViewModel)
│   ├── transaction/ (ListScreen, AddEditScreen + ViewModels)
│   ├── statistics/ (StatisticsScreen, ViewModel, charts/)
│   ├── budget/ (BudgetScreen, ViewModel, SetBudgetDialog)
│   └── settings/ (SettingsScreen, ViewModel)
├── di/ (DatabaseModule, RepositoryModule)
└── worker/BudgetAlertWorker.kt
```

---

## 数据库设计

### CategoryEntity
- `id`, `name`, `icon`, `color`, `type`(INCOME/EXPENSE), `isPredefined`, `sortOrder`, `createdAt`

### TransactionEntity
- `id`, `amount`(Long/最小单位), `type`, `categoryId`(FK), `note`, `date`(epoch day), `currencyCode`("CNY"/"USD"/etc.), `createdAt`, `updatedAt`

### ExchangeRateEntity
- `id`, `baseCurrency`(基准货币), `targetCurrency`(目标货币), `rate`(汇率, Double), `updatedAt`(最后更新时间)

### BudgetEntity
- `id`, `yearMonth`("YYYY-MM"), `categoryId`(null=总预算), `amountLimit`(Long/分), `createdAt`

### 预置分类
- 支出: 餐饮、交通、购物、住房、娱乐、医疗、教育、通讯、服饰、日用
- 收入: 工资、兼职、投资、红包、其他

### 预置货币 (PredefinedCurrencies)
常见货币列表，每种包含:
- `code`: ISO 4217 货币代码 (如 "CNY", "USD", "EUR")
- `name`: 货币名称 (如 "人民币", "美元", "欧元")
- `symbol`: 货币符号 (如 "¥", "$", "€")
- `decimalPlaces`: 小数位数 (大多数为2，日元为0)

预置货币:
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

预置汇率 (以CNY为基准，初始值，联网后可更新)

---

## 页面设计

### 底部导航 (5个Tab)
| Tab | 图标 | 标签 |
|-----|------|------|
| Home | Home | 首页 |
| Transactions | Receipt | 明细 |
| Statistics | BarChart | 统计 |
| Budget | AccountBalanceWallet | 预算 |
| Settings | Settings | 设置 |

### 各页面功能

**首页 (Dashboard)**
- 当月收入/支出/结余汇总卡片
- 预算进度指示器
- 最近交易记录
- FAB 添加交易

**明细 (交易列表)**
- 月份选择器
- 搜索栏 (按备注搜索)
- 筛选: 全部/收入/支出
- 按日期分组的交易列表
- 左滑删除 + 撤销

**新增/编辑交易**
- 收入/支出切换
- 金额输入
- **货币选择** — 默认使用用户设置的货币，可切换其他货币
- 分类网格选择
- 日期选择器
- 备注输入

**统计**
- 月度/年度切换 + 前后导航
- 收入/支出/结余汇总
- 饼图: 分类支出占比
- 柱状图: 月度对比
- 折线图: 支出趋势
- 分类明细列表

**预算**
- 总预算卡片 + 圆形进度
- 分类预算列表 + 进度条
- 超支高亮
- 设置/编辑预算弹窗

**设置**
- **默认货币选择** — 从常见货币列表中选择记账货币
- **汇率管理**
  - 查看当前汇率
  - 手动刷新汇率 (联网获取最新汇率)
  - 手动编辑汇率 (离线时可自定义)
- 深色模式切换 (跟随系统/浅色/深色)
- 关于/版本
- 清除数据 (确认弹窗)

**汇率转换弹窗 (可在任意金额显示处调用)**
- 输入金额 + 选择源货币
- 实时显示转换后的目标货币金额
- 支持选择任意货币对进行转换

---

## 实现阶段

### Phase 1: 基础框架 (核心)
1. 创建 Android 项目，配置 Gradle (libs.versions.toml + build.gradle.kts)
2. **配置 ABI 支持** (armeabi-v7a, arm64-v8a, x86, x86_64)
3. 实现 Room Entity + DAO + Database + 预置数据
4. 配置 Hilt DI
5. 实现 Repository 层
6. 搭建底部导航 + 占位页面
7. 实现 AddEditTransactionScreen (完整 CRUD)
8. 实现 TransactionListScreen (列表 + 搜索 + 筛选)

**交付:** 可以增删改查交易记录，APK 支持 32 位和 64 位架构

### Phase 2: 首页 + 主题 + 货币
1. HomeScreen + 月度汇总
2. 最近交易展示
3. Material3 主题 + 深色模式
4. SettingsScreen + 暗色模式切换
5. **货币系统**
   - 预置货币数据 + ExchangeRateEntity
   - CurrencyDao + CurrencyRepository
   - 默认货币设置 (DataStore)
   - 交易时的货币选择
   - 金额显示格式化 (带货币符号)
6. **基础适配**
   - WindowInsets 安全区域处理
   - Material3 动态颜色 (Android 12+)
   - 状态栏/导航栏适配

**交付:** 有完整仪表盘，支持深色模式，支持多币种记账，基础设备适配

### Phase 3: 统计图表
1. StatisticsRepository 聚合查询
2. 自定义 DonutChart (Canvas)
3. 集成 Vico 折线图 + 柱状图
4. StatisticsScreen 完整实现

**交付:** 完整统计页面，三种图表

### Phase 4: 预算管理
1. BudgetRepository
2. SetBudgetDialog
3. BudgetScreen + 预算vs实际计算
4. 颜色编码进度 (绿<70%, 黄70-90%, 红>90%)
5. BudgetAlertWorker (WorkManager 每日检查)

**交付:** 完整预算追踪 + 超支提醒

### Phase 5: 汇率转换
1. **Retrofit + OkHttp 配置** (仅用于汇率API)
2. **ExchangeRateApi** — 对接免费汇率API (如 exchangerate-api.com 或 open.er-api.com)
3. **汇率同步逻辑**
   - 联网时自动获取最新汇率
   - 离线时使用本地预置/缓存汇率
   - 汇率缓存 + 过期策略 (如24小时更新一次)
4. **汇率转换弹窗** — CurrencyConverterDialog
   - 金额输入 + 源货币选择
   - 实时显示目标货币转换结果
   - 可在首页、交易详情等处调用
5. **设置页汇率管理**
   - 显示当前汇率列表
   - 手动刷新按钮
   - 手动编辑单个汇率
6. **交易详情增强**
   - 显示原始货币金额
   - 显示转换为默认货币的金额 (可选)

**交付:** 完整汇率转换功能，在线更新 + 离线可用

### Phase 6: 打磨 + 适配
1. 加载状态 + 错误处理
2. 空状态页面
3. 删除确认 + 撤销
4. 边界情况处理
5. 无障碍支持
6. **设备适配完善**
   - WindowInsets 安全区域处理
   - 响应式布局优化 (BoxWithConstraints)
   - 各品牌深色模式兼容性测试
   - 小屏/大屏布局验证
   - 异形屏测试 (刘海/挖孔)

---

## 关键依赖

```toml
# 核心
kotlin = "2.1.0"
agp = "8.7.3"
compose-bom = "2025.05.00"
room = "2.7.1"
hilt = "2.52"
navigation-compose = "2.8.5"

# 图表
vico = "2.0.1"

# 网络 (仅汇率API)
retrofit = "2.11.0"
okhttp = "4.12.0"
kotlinx-serialization-converter = "1.0.0"

# 工具
datastore = "1.1.2"
workmanager = "2.10.0"
coroutines = "1.9.0"

# 适配 (Compose 内置，无需额外依赖)
# - WindowInsets API: compose-foundation
# - Material3 动态颜色: compose-material3
# - 响应式布局: compose-foundation BoxWithConstraints
```

## 架构支持 (ABI)

### 支持的架构

| ABI | 位数 | 说明 |
|-----|------|------|
| `armeabi-v7a` | 32位 | 旧款 ARM 设备 |
| `arm64-v8a` | 64位 | 现代 ARM 设备 (主流) |
| `x86` | 32位 | 模拟器、部分 Intel 设备 |
| `x86_64` | 64位 | 64位模拟器、Chromebook |

### 构建配置

**build.gradle.kts 配置:**
```kotlin
android {
    defaultConfig {
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = true  // 生成通用 APK (包含所有架构)
        }
    }
}
```

### APK 产物

构建后会生成以下 APK:

| APK 文件 | 包含架构 | 适用场景 |
|----------|----------|----------|
| `app-universal.apk` | 所有架构 | 通用安装包 (体积较大) |
| `app-armeabi-v7a.apk` | 32位 ARM | 旧款手机 |
| `app-arm64-v8a.apk` | 64位 ARM | 现代手机 (推荐) |
| `app-x86.apk` | 32位 x86 | 模拟器 |
| `app-x86_64.apk` | 64位 x86 | 64位模拟器 |

### 分发策略

**Google Play:**
- 使用 Android App Bundle (AAB)，自动为用户设备分发对应架构的 APK
- 构建命令: `./gradlew bundleRelease`

**国内应用市场/直接分发:**
- 提供 `app-universal.apk` (通用包) 或
- 提供 `app-arm64-v8a.apk` (覆盖 95%+ 现代设备)

### 构建命令

```bash
# 构建所有架构的 APK
./gradlew assembleRelease

# 构建通用 APK (包含所有架构)
./gradlew assembleRelease -Puniversal

# 构建 AAB (用于 Google Play)
./gradlew bundleRelease
```

---

## 关键实现文件

1. `BookkeepingDatabase.kt` — Room 数据库定义 + 种子数据回调
2. `TransactionDao.kt` — 最复杂的 DAO，聚合查询驱动统计和预算
3. `AppNavigation.kt` — 中央导航图，连接所有页面
4. `DonutChart.kt` — 自定义 Canvas 饼图，技术难度最高
5. `libs.versions.toml` + `build.gradle.kts` — 依赖配置，版本对齐是常见坑
6. `ExchangeRateApi.kt` — Retrofit 汇率 API 接口
7. `CurrencyRepository.kt` — 汇率同步、缓存、转换逻辑
8. `CurrencyConverterDialog.kt` — 汇率转换弹窗 UI
9. `Theme.kt` — Material3 主题 + 深色模式 + Material You 动态颜色
10. `WindowInsetsHelper.kt` — 刘海屏/手势导航安全区域处理

---

## 测试策略

- **DAO 测试:** Room 内存数据库 + runTest
- **Repository 测试:** 手写 Fake DAO
- **ViewModel 测试:** UnconfinedTestDispatcher + Fake Repository
- **UI 测试:** Compose 测试框架，覆盖关键路径
- **迁移测试:** 导出 schema JSON，自动化迁移验证
- **汇率转换测试:**
  - 金额转换精度测试 (不同小数位数货币)
  - 离线模式汇率缓存测试
  - 汇率 API 响应解析测试
- **设备适配测试:**
  - 小屏 (5.5") / 中屏 (6.5") / 大屏 (7"+) 布局验证
  - 刘海屏/挖孔屏安全区域测试
  - 深色模式各品牌兼容性测试
- **架构兼容测试:**
  - 32位设备测试 (armeabi-v7a)
  - 64位设备测试 (arm64-v8a)
  - 模拟器测试 (x86/x86_64)

---

## 设备适配方案

### 1. 屏幕尺寸适配 (Compose 自动处理)

**基础适配:**
- 使用 `Modifier.fillMaxWidth()`、`weight()` 自动适应不同宽度
- 使用 `BoxWithConstraints` 根据屏幕宽度切换布局
- 支持系统字体大小设置

**响应式布局策略:**
```
屏幕宽度 < 600dp  → 手机单列布局
屏幕宽度 >= 600dp → 可选双栏布局 (平板)
```

**具体实现:**
- 交易列表: 小屏单列，大屏可显示更多内容
- 统计图表: 小屏纵向排列，大屏横向并排
- 分类网格: 小屏 4 列，大屏 6-8 列

### 2. 刘海屏/挖孔屏/异形屏适配

**使用 WindowInsets API:**
```kotlin
// 在 Scaffold 中自动处理
Scaffold(
    contentWindowInsets = WindowInsets.systemBars
) { paddingValues ->
    // 内容区域自动避让刘海和手势区域
    Box(Modifier.padding(paddingValues)) {
        // 页面内容
    }
}
```

**需要处理的场景:**
- 顶部状态栏避让 (刘海屏)
- 底部导航栏避让 (手势导航)
- 横屏时左右两侧避让 (挖孔屏)

### 3. 不同品牌手机兼容性

| 品牌 | 特殊问题 | 解决方案 |
|------|----------|----------|
| **小米/红米** | MIUI 通知渠道限制 | 引导用户开启通知权限 |
| **OPPO/Realme** | ColorOS 后台限制 | 使用 WorkManager 保证后台任务 |
| **Vivo/iQOO** | OriginOS 权限管理 | 标准权限请求，无需特殊处理 |
| **华为/荣耀** | HarmonyOS 兼容 | 使用标准 Android API |
| **三星** | One UI 深色模式差异 | Material3 标准实现兼容 |

**通用兼容策略:**
- 使用 Material3 标准组件，各品牌兼容性最好
- 遵循 Android 官方设计规范
- 不依赖厂商私有 API

### 4. 深色模式适配

**实现方案:**
```kotlin
// Theme.kt
@Composable
fun BookkeepingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Android 12+ Material You
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    // ...
}
```

**各品牌深色模式兼容:**
- Android 10+ 系统级深色模式: 标准支持
- Android 12+ Material You 动态颜色: 自动适配主题色
- 旧版本: 使用应用内深色模式开关

### 5. 屏幕密度适配

**Compose 自动处理:**
- 使用 `dp` 单位，自动适配不同密度
- 图标使用 Material Icons (矢量)，自动缩放
- 文字使用 `sp` 单位，跟随系统字体缩放

**资源适配:**
- 提供 `mipmap-hdpi` 到 `mipmap-xxxhdpi` 应用图标
- 使用矢量图标 (VectorDrawable) 避免位图缩放问题

### 6. 适配测试矩阵

| 测试维度 | 测试项 |
|----------|--------|
| **屏幕尺寸** | 小屏 (5.5") / 中屏 (6.5") / 大屏 (7"+) |
| **屏幕密度** | mdpi / hdpi / xhdpi / xxhdpi / xxxhdpi |
| **异形屏** | 刘海屏 / 挖孔屏 / 水滴屏 / 全面屏 |
| **品牌** | 小米 / OPPO / Vivo / 三星 / 华为 |
| **Android版本** | Android 10 / 11 / 12 / 13 / 14 |
| **深色模式** | 浅色 / 深色 / 跟随系统 / Material You |
| **CPU架构** | armeabi-v7a (32位) / arm64-v8a (64位) / x86 / x86_64 |

### 7. 适配实施阶段

**Phase 1-2 (基础适配):**
- 使用 WindowInsets 处理安全区域
- Material3 标准组件实现
- 基础深色模式支持

**Phase 6 (完善适配):**
- 响应式布局优化
- 各品牌兼容性测试
- 边界情况处理

---

## 开始实施

确认计划后，将从 Phase 1 开始：创建项目结构 → 配置 Gradle → 实现数据层 → 搭建导航 → 实现交易 CRUD。
