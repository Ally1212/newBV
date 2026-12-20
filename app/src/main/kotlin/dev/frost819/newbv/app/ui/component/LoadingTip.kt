package dev.frost819.newbv.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.frost819.newbv.R

/**
 * 加载中提示组件。
 *
 * 圆形进度指示器 + "加载中…" 文本，用于列表底部加载更多。
 */
@Composable
fun LoadingTip(
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.loading),
) {
    val colors = MaterialTheme.colorScheme
    val selection = navigationSelectionColors(colors.surface)
    Row(
        modifier =
            modifier
                .background(selection.background, CircleShape)
                .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(21.dp),
            color = selection.content,
            trackColor = selection.content.copy(alpha = 0.2f),
            strokeWidth = 2.dp,
        )
        Text(
            text = label,
            color = selection.content,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/**
 * 加载失败提示组件。
 *
 * 显示 "加载失败" 文本，用于网络超时或请求报错场景。
 */
@Composable
fun ErrorTip(modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = stringResource(id = R.string.load_failed),
        color = MaterialTheme.colorScheme.onSurface,
    )
}

/**
 * 列表底部统一提示组件。
 *
 * 封装加载/错误/无更多三种状态的判断逻辑，供所有分页列表页复用。
 *
 * 状态优先级：loading > error > noMore。
 * - [isLoading] 为 true 时显示 [LoadingTip]；重试请求进行中也走这里，
 *   所以**重试期间不显示重试键**。
 * - [isError] 为 true 时显示 [ErrorTip]；传入 [onRetry] 时在文本下方居中显示
 *   [RetryButton]，让用户无需依赖「继续滚动」这种隐式重试（错误态下继续滚动
 *   并不会再次触发加载，`distinctUntilChanged` 后可见项索引不再变化）。
 * - [hasMore] 为 false 时显示空状态或列表结束提示。
 *
 * 焦点处理：点击重试后按钮会随加载态卸载，Compose 会在聚焦节点被移除时清空
 * 整棵焦点树，因此先尝试把焦点交给 footer 上方的列表卡片再触发请求。
 * 列表为空（上方没有可聚焦目标）时这一步会失败，焦点回到内容区入口。
 *
 * @param isLoading 是否正在加载。
 * @param isError 是否加载失败（超时或报错）。
 * @param hasMore 是否还有更多数据。
 * @param itemsIsEmpty 列表是否为空（空列表时不显示"没有更多"）。
 * @param onRetry 点击重试的回调；为 null 时错误态只显示文本（兼容旧调用）。
 */
@Composable
fun ListFooterTip(
    isLoading: Boolean,
    isError: Boolean,
    hasMore: Boolean,
    itemsIsEmpty: Boolean,
    modifier: Modifier = Modifier,
    emptyTitle: String = "这里还没有内容",
    onRetry: (() -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current

    when {
        isLoading -> {
            // 列表已有数据（分页加载）时只占一行高度：否则 footer 会撑满整个视口，
            // 把列表底部刷成一大片空白。列表为空时保持居中，兼容未接骨架屏的页面。
            Box(
                modifier =
                    modifier
                        .then(
                            if (itemsIsEmpty) {
                                Modifier.fillMaxSize()
                            } else {
                                Modifier.fillMaxWidth().padding(vertical = 24.dp)
                            },
                        ),
                contentAlignment = Alignment.Center,
            ) {
                LoadingTip()
            }
        }

        isError -> {
            ContentStatePanel(
                kind = ContentStateKind.Error,
                title = stringResource(R.string.load_failed),
                modifier = modifier,
                description = if (itemsIsEmpty) "请检查网络连接后重试" else null,
                action =
                    onRetry?.let { retry ->
                        {
                            RetryButton(onClick = {
                                // 重试按钮随加载态卸载，先将焦点移回列表。
                                focusManager.moveFocus(FocusDirection.Up)
                                retry()
                            })
                        }
                    },
            )
        }

        !hasMore && itemsIsEmpty -> {
            ContentStatePanel(ContentStateKind.Empty, emptyTitle, modifier)
        }

        !hasMore && !itemsIsEmpty -> {
            Text(
                modifier = modifier.fillMaxWidth().padding(vertical = 12.dp),
                textAlign = TextAlign.Center,
                text = "已显示全部内容",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

// region Previews

@Preview(showBackground = true)
@Composable
private fun LoadingTipPreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        LoadingTip()
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorTipPreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        ErrorTip()
    }
}

@Preview(showBackground = true)
@Composable
private fun ListFooterTipLoadingPreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        ListFooterTip(isLoading = true, isError = false, hasMore = true, itemsIsEmpty = true)
    }
}

@Preview(showBackground = true)
@Composable
private fun ListFooterTipErrorPreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        ListFooterTip(isLoading = false, isError = true, hasMore = true, itemsIsEmpty = true)
    }
}

@Preview(showBackground = true)
@Composable
private fun ListFooterTipErrorWithRetryPreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        ListFooterTip(
            isLoading = false,
            isError = true,
            hasMore = true,
            itemsIsEmpty = true,
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ListFooterTipNoMorePreview() {
    dev.frost819.newbv.core.theme.BVTheme {
        ListFooterTip(isLoading = false, isError = false, hasMore = false, itemsIsEmpty = false)
    }
}

// endregion
