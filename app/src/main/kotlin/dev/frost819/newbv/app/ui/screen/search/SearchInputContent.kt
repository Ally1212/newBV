package dev.frost819.newbv.app.ui.screen.search

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.IconButton
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.frost819.newbv.app.ui.component.ContentStateKind
import dev.frost819.newbv.app.ui.component.ContentStatePanel
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.TvControlScale
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.search.SearchKeyword
import dev.frost819.newbv.app.ui.component.search.SoftKeyboard
import dev.frost819.newbv.app.ui.component.tvIconButtonColors
import dev.frost819.newbv.app.viewmodel.search.SearchInputViewModel
import dev.frost819.newbv.core.focus.TvFocus
import dev.frost819.newbv.core.focus.touchClickable

/**
 * 搜索输入页内容。
 *
 * 两列水平布局：搜索框+软键盘 | 搜索历史。
 * 所有可聚焦元素接入 [FocusSaver]，从搜索结果页返回后恢复焦点。
 *
 * @param focusRequester 内容区入口焦点请求器（由 MainScreen 传入）。
 * @param railFocusRequester 搜索布局左边缘的导航栏焦点目标。
 * @param focusSaver 焦点恢复器（由 MainScreen 共享传入）。
 * @param onSearch 点击搜索回调。
 */
@Composable
fun SearchInputContent(
    modifier: Modifier = Modifier,
    viewModel: SearchInputViewModel,
    focusRequester: FocusRequester,
    focusSaver: FocusSaver,
    railFocusRequester: FocusRequester,
    onSearch: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Row(
        modifier =
            modifier
                .fillMaxSize()
                .padding(start = 24.dp, top = 24.dp, end = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        // 列 1：搜索框 + 软键盘
        SearchInputColumn(
            focusRequester = focusRequester,
            railFocusRequester = railFocusRequester,
            searchButtonModifier = Modifier.focusSaverItem(focusSaver, "search_button"),
            keyword = uiState.keyword,
            onKeywordChange = { viewModel.updateKeyword(it) },
            onSearch = { onSearch(uiState.keyword) },
        )

        SearchHistoryColumn(
            modifier = Modifier.weight(1f),
            histories = uiState.histories,
            onSearch = onSearch,
            onDelete = { viewModel.deleteHistory(it) },
            onDeleteAll = { viewModel.clearAllHistories() },
            focusSaver = focusSaver,
        )
    }
}

@Composable
private fun SearchInputColumn(
    focusRequester: FocusRequester,
    railFocusRequester: FocusRequester,
    searchButtonModifier: Modifier,
    keyword: String,
    onKeywordChange: (String) -> Unit,
    onSearch: () -> Unit,
) {
    BoxWithConstraints(
        modifier =
            Modifier
                .width(280.dp)
                .fillMaxHeight()
                .focusGroup(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val compact = maxHeight < 365.dp
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp),
        ) {
            OutlinedTextField(
                modifier = Modifier.width(258.dp).focusProperties { left = railFocusRequester },
                value = keyword,
                onValueChange = onKeywordChange,
                maxLines = 1,
                shape = MaterialTheme.shapes.large,
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TvFocus.Blue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.border,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary,
                    ),
                placeholder = { Text("搜索") },
            )
            SoftKeyboard(
                firstButtonFocusRequester = focusRequester,
                leftExitFocusRequester = railFocusRequester,
                compact = compact,
                searchButtonModifier = searchButtonModifier,
                onClick = { onKeywordChange(keyword + it) },
                onClear = { onKeywordChange("") },
                onDelete = {
                    if (keyword.isNotEmpty()) {
                        onKeywordChange(keyword.dropLast(1))
                    }
                },
                onSearch = onSearch,
            )
        }
    }
}

@Composable
private fun SearchHistoryColumn(
    modifier: Modifier = Modifier,
    histories: List<dev.frost819.newbv.data.db.entity.SearchHistoryEntity>,
    onSearch: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDeleteAll: () -> Unit,
    focusSaver: FocusSaver,
) {
    var deleteMode by remember { mutableStateOf(false) }

    Column(
        modifier =
            modifier
                .fillMaxHeight()
                .widthIn(min = 280.dp, max = 420.dp)
                .focusGroup(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                text = "搜索历史",
                style = MaterialTheme.typography.titleLarge,
            )
            if (histories.isNotEmpty() || deleteMode) {
                Row {
                    if (deleteMode && histories.isNotEmpty()) {
                        IconButton(
                            modifier = Modifier.touchClickable(onClick = onDeleteAll),
                            onClick = onDeleteAll,
                            scale = TvControlScale.Button,
                            colors = tvIconButtonColors(),
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "清空全部",
                            )
                        }
                    }
                    IconButton(
                        modifier = Modifier.touchClickable(onClick = { deleteMode = !deleteMode }),
                        onClick = { deleteMode = !deleteMode },
                        scale = TvControlScale.Button,
                        colors = tvIconButtonColors(),
                    ) {
                        if (deleteMode) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "退出删除模式",
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "进入删除模式",
                            )
                        }
                    }
                }
            }
        }

        if (histories.isEmpty()) {
            ContentStatePanel(ContentStateKind.Empty, "暂无搜索历史")
            return@Column
        }
        LazyColumn(
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            itemsIndexed(histories) { index, history ->
                SearchKeyword(
                    modifier = Modifier.focusSaverItem(focusSaver, "search_history_$index"),
                    keyword = history.keyword,
                    onClick = {
                        if (deleteMode) {
                            onDelete(history.keyword)
                        } else {
                            onSearch(history.keyword)
                        }
                    },
                    trailingIcon =
                        if (deleteMode) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                )
                            }
                        } else {
                            null
                        },
                )
            }
        }
    }
}
