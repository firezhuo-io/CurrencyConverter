# 角色定义
你现在是一位资深的 Android 架构师兼 UI/UX 专家。请使用 Kotlin、Jetpack Compose (Material 3) 和 MVVM 架构，在当前 Android Studio 初始化的项目中，帮我一步步开发“汇率转换器 (Currency Converter)” App。

# 核心技术栈与规范
1. 语言与构建：Kotlin, Gradle Kotlin DSL (`build.gradle.kts`)。
2. UI 框架：Jetpack Compose + Material Design 3 (MD3)。
3. 架构：MVVM (Model - View - ViewModel)，单向数据流 (UDF)。
4. 网络层：Retrofit2 + OkHttp3 + Coroutines。
5. 状态管理：Kotlin `StateFlow`，使用 `sealed interface` 封装 UI 状态 (Loading, Success, Error)。

# 开发步骤（严格按顺序执行，每完成一步请暂停，等待我确认无误或提出修改后再执行下一步）

## Step 1: 依赖注入与项目配置
- 修改 `app/build.gradle.kts`，添加以下依赖：
  1. Compose Material 3 核心库 (`androidx.compose.material3:material3`)。
  2. Retrofit2 及 Gson Converter (`com.squareup.retrofit2:retrofit`, `converter-gson`)。
  3. ViewModel Compose (`androidx.lifecycle:lifecycle-viewmodel-compose`)。
  4. 协程核心与 Android 库 (`kotlinx-coroutines-android`)。
- 在 `AndroidManifest.xml` 中添加 `<uses-permission android:name="android.permission.INTERNET" />`。
- 执行完成后，提示我进行 Gradle Sync。

## Step 2: 网络层与数据模型 (Model)
- API 规范：使用免费的 Frankfurter API (`https://api.frankfurter.app/latest`)。
- 创建 `CurrencyResponse.kt`：包含 `amount` (Double), `base` (String), `date` (String), `rates` (Map<String, Double>)。
- 创建 `ApiService.kt`：定义 `@GET("latest") suspend fun getRates(@Query("from") base: String): CurrencyResponse`。
- 创建 `RetrofitClient.kt`：配置 OkHttp 日志拦截器和 Retrofit 实例。
- 创建 `CurrencyRepository.kt`：使用 `runCatching` 封装网络请求，处理网络异常。

## Step 3: 状态管理与业务逻辑 (ViewModel)
- 创建 `CurrencyViewModel.kt`。
- 定义 UI 状态：
  - 创建 `sealed interface CurrencyUiState` 包含 `Loading`, `Success(rates)`, `Error(message)`。
  - 维护用户输入状态：`baseAmount` (String), `baseCurrency` (默认 "USD"), `targetCurrency` (默认 "CNY"), `convertedAmount` (Double)。
- 核心方法：
  1. `fetchRates()`: 切换基础货币或首次加载时请求网络，更新 `CurrencyUiState`。
  2. `updateAmount(amount: String)`: 校验输入（仅限数字和小数点，限制两位小数），实时计算转换结果。
  3. `swapCurrencies()`: 互换 `base` 和 `target`，并触发重新计算。

## Step 4: 现代化 UI 开发 (Compose Material 3)
- 创建 `CurrencyScreen.kt`，采用以下 MD3 规范构建：
  1. **骨架 (Scaffold):** 使用 `Scaffold` 和 `TopAppBar` (显示标题 "Currency Converter" 和 `date` 最后更新时间)。
  2. **主容器:** 屏幕中央使用 `ElevatedCard` 包裹转换器主体，增加阴影层级。
  3. **输入/选择行 (From & To):**
     - 使用 `Row` 布局。左侧使用 `ExposedDropdownMenuBox` 实现国家缩写的下拉选择器（确保包含常见法币：USD, EUR, GBP, JPY, CNY, AUD, CAD）。
     - 右侧使用 `OutlinedTextField`。**关键：** 配置 `KeyboardOptions(keyboardType = KeyboardType.Decimal)` 确保弹出数字键盘。
  4. **悬浮互换按钮 (Swap):** 在两行输入框之间放置一个 `FilledIconButton`，使用 `Icons.Default.SwapVert` 图标，点击时执行 `swapCurrencies()`。
  5. **状态反馈:** 
     - 当 `UiState` 为 `Loading` 时，在界面底部或卡片下方显示 `CircularProgressIndicator`。
     - 当为 `Error` 时，显示带有重试按钮的错误文本或 Snackbar。

## Step 5: 主入口集成与边缘到边缘 (Edge-to-Edge)
- 修改 `MainActivity.kt`：
  - 确保调用 `enableEdgeToEdge()`。
  - 在主题容器 `CurrencyConverterTheme` 内部实例化 `ViewModel` 并调用 `CurrencyScreen`。

执行要求：请现在开始执行 Step 1，输出完整的文件修改路径和代码，并告诉我下一步该怎么做。