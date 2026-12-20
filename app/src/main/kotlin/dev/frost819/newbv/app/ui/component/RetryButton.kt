package dev.frost819.newbv.app.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import dev.frost819.newbv.core.theme.BVTheme

/**
 * 统一的「重试」按钮。
 *
 * 供列表底部错误提示、播放器错误覆盖层、
 * 详情页错误页共用，避免各页面各写一份导致视觉漂移。
 *
 * 支持 D-Pad 确认键与触屏点击。
 *
 * @param onClick 点击回调。
 * @param modifier 修饰符。
 * @param focusRequester 可选的焦点请求器，用于页面进入/错误出现时自动聚焦。
 */
@Composable
fun RetryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    StateActionButton(
        label = "重试",
        icon = Icons.Default.Refresh,
        modifier =
            modifier
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
        onClick = onClick,
    )
}

@Preview(showBackground = true)
@Composable
private fun RetryButtonPreview() {
    BVTheme {
        RetryButton(onClick = {})
    }
}
