package net.ankio.tap.demo

import android.app.Application
import net.ankio.theme.ThemeSettings
import net.ankio.theme.toast.ThemeToast

class DemoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // theme 组件要求：Application 初始化后才能读取主题设置
        ThemeSettings.init(this)
        ThemeToast.init(this)
    }
}
