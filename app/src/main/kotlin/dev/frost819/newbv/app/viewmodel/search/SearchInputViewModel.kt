package dev.frost819.newbv.app.viewmodel.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.frost819.newbv.app.ui.state.search.SearchInputUiState
import dev.frost819.newbv.core.log.Loggers
import dev.frost819.newbv.data.repository.SearchHistoryRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * 搜索输入页 ViewModel。
 *
 * 管理搜索关键词输入和搜索历史增删。搜索页只在用户提交后请求结果，
 * 避免打开页面和输入过程中产生热搜、建议网络请求。
 *
 * @param searchHistoryRepository 搜索历史持久化仓库
 */
@HiltViewModel
class SearchInputViewModel
    @Inject
    constructor(
        private val searchHistoryRepository: SearchHistoryRepository,
    ) : ViewModel() {
        private val logger = Loggers.get("SearchInputViewModel")
        private val _uiState = MutableStateFlow(SearchInputUiState())
        val uiState = _uiState.asStateFlow()

        init {
            loadHistories()
        }

        /** 更新搜索关键词。 */
        fun updateKeyword(keyword: String) {
            _uiState.update { it.copy(keyword = keyword) }
        }

        /**
         * 提交搜索并记录历史。
         *
         * @param keyword 搜索关键词
         * @param onCompleted 历史写入后的回调
         */
        fun commitSearch(
            keyword: String,
            onCompleted: () -> Unit = {},
        ) {
            if (keyword.isBlank()) return
            viewModelScope.launch {
                withContext(NonCancellable) {
                    searchHistoryRepository.addHistory(keyword)
                }
                loadHistories()
                onCompleted()
            }
        }

        /** 删除指定搜索历史。 */
        fun deleteHistory(keyword: String) {
            viewModelScope.launch {
                searchHistoryRepository.deleteHistory(keyword)
                loadHistories()
            }
        }

        /** 清空全部搜索历史。 */
        fun clearAllHistories() {
            viewModelScope.launch {
                searchHistoryRepository.clearAll()
                loadHistories()
            }
        }

        private fun loadHistories() {
            viewModelScope.launch {
                runCatching {
                    searchHistoryRepository.getHistories(20)
                }.onSuccess { histories ->
                    _uiState.update { it.copy(histories = histories) }
                }.onFailure { error ->
                    logger.warn { "Failed to load histories: $error" }
                }
            }
        }
    }
