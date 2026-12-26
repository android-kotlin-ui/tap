package net.ankio.tap.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import net.ankio.tap.TapBackDetector
import net.ankio.tap.TapDeviceModelResolver
import net.ankio.theme.AnkioTheme
import net.ankio.theme.BaseComposeActivity
import net.ankio.theme.compat.ThemeCard
import net.ankio.theme.compat.ThemePrimaryButton
import net.ankio.theme.compat.ThemeText

/** tap 库 demo：双击手机背部，看次数有没有增加。 */
class MainActivity : BaseComposeActivity() {
    @Composable
    override fun Content() {
        TapScreen()
    }
}

@Composable
private fun TapScreen() {
    val d = AnkioTheme.design
    val context = LocalContext.current
    val model = remember { TapDeviceModelResolver.resolve(context) }
    var count by remember { mutableIntStateOf(0) }
    val detector = remember { TapBackDetector(context) { count++ } }
    var started by remember { mutableStateOf(false) }
    var unavailable by remember { mutableStateOf(false) }
    DisposableEffect(detector) { onDispose { detector.stop() } }

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ThemeCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ThemeText("检测到 $count 次双击", d.type.rowTitle, d.colors.text)
                ThemeText(
                    when {
                        unavailable -> "这台设备没有加速度计或陀螺仪，无法检测"
                        started -> "正在检测，请双击手机背部"
                        else -> "还没有开始检测"
                    },
                    d.type.body,
                    d.colors.text,
                )
                ThemeText("自动选用的模型：${model.id}", d.type.body, d.colors.text)
            }
        }
        ThemePrimaryButton(
            onClick = {
                if (started) detector.stop() else detector.start()
                unavailable = !started && !detector.isStarted()
                started = detector.isStarted()
            },
            text = if (started) "停止检测" else "开始检测",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
