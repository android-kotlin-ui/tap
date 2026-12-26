# tap

Android 背部双击检测库。双击手机背面，触发一个回调。不需要 Root，也不需要特殊硬件，靠加速度计和陀螺仪加端侧模型识别。

```kotlin
val detector = TapBackDetector(context) { /* 双击了背部，默认在主线程回调 */ }
detector.start()
```

从 [AutoAccounting](https://github.com/AutoAccountingOrg/AutoAccounting) 拆分而来，识别管线和模型移植自 [TapTap](https://github.com/KieronQuinn/TapTap)。

## 接入

要求 `minSdk` 29、Java 11。

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// build.gradle.kts
dependencies {
    implementation("com.github.android-kotlin-ui:tap:<commit>")
}
```

`<commit>` 换成某次提交的 10 位短哈希，有 [tag](https://github.com/android-kotlin-ui/tap/tags) 之后也可以用 tag。

`HIGH_SAMPLING_RATE_SENSORS` 权限随 AAR 合并，不用自己声明，也不需要用户授权。模型都在 AAR 里，运行时依赖 [LiteRT](https://ai.google.dev/edge/litert)。

## 使用

```kotlin
class TapService : Service() {
    private lateinit var detector: TapBackDetector

    override fun onCreate() {
        super.onCreate()
        detector = TapBackDetector(this) { onBackDoubleTap() }
        detector.start()
        if (!detector.isStarted()) {
            // 设备没有加速度计或陀螺仪，或者传感器注册失败
        }
    }

    override fun onDestroy() {
        detector.stop()
        super.onDestroy()
    }
}
```

使用前要知道：

- **只识别双击**，不识别单击和三击。
- **检测期间传感器以最高频率运行，会增加耗电**，不用时要调用 `stop()`。停止后可以再次 `start()`。
- **要在后台检测，应用得自己保持运行**，例如使用前台服务。

### 可选参数

| 参数 | 默认值 | 说明 |
| --- | --- | --- |
| `forcedBuiltinModel` | `null` | 指定模型；为空时按机型自动选择 |
| `sensitivity` | `0.05f` | 噪声门限，越小越灵敏，也越容易误触 |
| `sensorLooper` | `null` | 处理传感器数据的线程；为空时自动创建 |
| `callbackLooper` | 主线程 | 回调所在的线程 |

### 模型怎么选

`TapDeviceModelResolver` 按下面的顺序自动选择，不联网：

1. 三星设备用三星的模型。
2. 认识的 Pixel 机型用对应的模型，其他 Google 设备用默认模型。
3. 其余设备按屏幕高度，选尺寸最接近的 Pixel 模型。

第 3 种情况是近似匹配，不同机型的识别效果会有差别。效果不好时，可以用 `forcedBuiltinModel` 换一个 `TapBuiltinModel`，或者调整 `sensitivity`。

### 日志

默认写到 logcat，标签是 `Tap`。可以转发到自己的日志系统：

```kotlin
TapLogger.hook = { priority, line, throwable -> MyLogger.log(priority, line, throwable) }
```

## 开发

- `lib/`：库
- `app/`：示例应用，显示检测到的双击次数和自动选用的模型

```bash
./gradlew :lib:testDebugUnitTest          # 单元测试，不需要设备
./gradlew :lib:connectedDebugAndroidTest  # 在设备上加载全部模型
./gradlew :app:installDebug               # 安装示例应用，识别效果要用真机试
```

需要 JDK 17 或更高版本，以及 `ANDROID_HOME` 或 `local.properties` 指向的 Android SDK。

## 许可证

[GPL-3.0](LICENSE)，与 TapTap 一致。
