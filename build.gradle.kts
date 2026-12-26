plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    // 同时把 AGP 内置 Kotlin 对齐到同版本，否则会用自带的 2.2.x，读不了 theme 的 Kotlin 2.5.0 元数据
    alias(libs.plugins.compose.compiler) apply false
}
