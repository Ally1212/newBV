package dev.frost819.newbv.app.viewmodel.search

import com.google.common.truth.Truth.assertThat
import dev.frost819.newbv.data.db.entity.SearchHistoryEntity
import dev.frost819.newbv.data.repository.SearchHistoryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.Date

/** [SearchInputViewModel] 的搜索输入和历史记录测试。 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchInputViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var historyRepo: SearchHistoryRepository
    private lateinit var viewModel: SearchInputViewModel

    private fun fakeHistory(keyword: String) =
        SearchHistoryEntity(
            id = null,
            keyword = keyword,
            searchDate = Date(),
        )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        historyRepo = mockk()
        coEvery { historyRepo.getHistories(any()) } returns emptyList()
        coEvery { historyRepo.addHistory(any()) } returns Unit
        coEvery { historyRepo.deleteHistory(any()) } returns Unit
        coEvery { historyRepo.clearAll() } returns Unit
        viewModel = SearchInputViewModel(historyRepo)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init loads histories`() =
        runTest(testDispatcher) {
            val history = fakeHistory("历史词")
            coEvery { historyRepo.getHistories(any()) } returns listOf(history)

            viewModel = SearchInputViewModel(historyRepo)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            val loadedHistory = state.histories.single()
            val loadedKeyword = loadedHistory.keyword
            assertThat(loadedKeyword).isEqualTo(history.keyword)
        }

    @Test
    fun `updateKeyword only updates local input`() =
        runTest(testDispatcher) {
            viewModel.updateKeyword("测试")
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.keyword).isEqualTo("测试")
            coVerify(exactly = 1) { historyRepo.getHistories(any()) }
        }

    @Test
    fun `commitSearch adds history and reloads`() =
        runTest(testDispatcher) {
            coEvery { historyRepo.getHistories(any()) } returns listOf(fakeHistory("搜索词"))

            viewModel.commitSearch("搜索词")
            advanceUntilIdle()

            coVerify { historyRepo.addHistory("搜索词") }
            assertThat(viewModel.uiState.value.histories).hasSize(1)
        }

    @Test
    fun `commitSearch calls completion after history is persisted`() =
        runTest(testDispatcher) {
            var completed = false

            viewModel.commitSearch("搜索词") { completed = true }
            advanceUntilIdle()

            coVerify { historyRepo.addHistory("搜索词") }
            assertThat(completed).isTrue()
        }

    @Test
    fun `commitSearch with blank keyword does nothing`() =
        runTest(testDispatcher) {
            advanceUntilIdle()
            viewModel.commitSearch("")
            advanceUntilIdle()

            coVerify(exactly = 0) { historyRepo.addHistory(any()) }
        }

    @Test
    fun `deleteHistory removes and reloads`() =
        runTest(testDispatcher) {
            coEvery { historyRepo.getHistories(any()) } returns listOf(fakeHistory("词2"))

            viewModel.deleteHistory("词1")
            advanceUntilIdle()

            coVerify { historyRepo.deleteHistory("词1") }
            val state = viewModel.uiState.value
            val remainingHistory = state.histories.single()
            val remainingKeyword = remainingHistory.keyword
            assertThat(remainingKeyword).isEqualTo("词2")
        }

    @Test
    fun `clearAllHistories clears and reloads`() =
        runTest(testDispatcher) {
            coEvery { historyRepo.getHistories(any()) } returns emptyList()

            viewModel.clearAllHistories()
            advanceUntilIdle()

            coVerify { historyRepo.clearAll() }
            assertThat(viewModel.uiState.value.histories).isEmpty()
        }
}
