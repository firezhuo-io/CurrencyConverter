# 汇率转换器 · Currency Converter

基于 **Jetpack Compose + Material Design 3** 的 Android 汇率转换应用，支持 31 种货币实时兑换、多语言界面与双向金额输入。

## ✨ 功能

- **31 种货币全覆盖** — Frankfurter API 全部支持币种，带国旗与本地化名称
- **货币搜索过滤** — 按代码或名称快速查找
- **双向金额输入** — 在源货币或目标货币任意一栏输入，实时联动计算
- **多语言** — 简体中文 / English / 日本語 / 한국어 四语言，运行时切换
- **Material Design 3** — 金融绿配色，支持深色模式与 Android 12+ 动态取色
- **一键互换** — 带旋转动画的 Swap 按钮

## 🏗️ 技术栈

| 类别 | 技术 |
|---|---|
| 语言 | Kotlin 2.2 |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM + Unidirectional Data Flow |
| 网络 | Retrofit2 + OkHttp3 + Coroutines |
| 状态管理 | StateFlow + Compose `mutableStateOf` |
| 序列化 | Gson |

## 📁 项目结构

```
com.firezhuo.currencyconverter/
├── data/                    # 数据层
│   ├── ApiService.kt        # Retrofit 接口
│   ├── Currency.kt          # 31 种货币数据模型
│   ├── CurrencyRepository.kt
│   ├── CurrencyResponse.kt
│   └── RetrofitClient.kt
├── viewmodel/
│   └── CurrencyViewModel.kt # 状态管理 + 双向计算逻辑
├── ui/screen/
│   └── CurrencyScreen.kt    # 主界面
├── ui/theme/                # Material 3 主题
├── util/
│   └── LocaleHelper.kt       # 运行时语言切换
└── MainActivity.kt
```

## 🚀 构建

```bash
./gradlew assembleDebug     # Debug APK
./gradlew assembleRelease   # Release APK
./gradlew testDebugUnitTest # 运行测试
./gradlew installDebug      # 安装到设备
```

**环境：** Android Studio / JDK 21 / Android SDK 37+

## 🌐 数据来源

汇率由 [Frankfurter API](https://www.frankfurter.app/) 免费提供，基于欧洲央行参考汇率。
