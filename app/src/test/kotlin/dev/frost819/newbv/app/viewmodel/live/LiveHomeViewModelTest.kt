package dev.frost819.newbv.app.viewmodel.live

import androidx.lifecycle.viewModelScope
import com.google.common.truth.Truth.assertThat
import dev.frost819.newbv.app.data.AccountRepositoryImpl
import dev.frost819.newbv.app.data.AccountUiState
import dev.frost819.newbv.biliapi.repositories.LiveRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LiveHomeViewModelTest {
    @Test
    fun `guest loads public live data and requests follows only after sign in`() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val accounts = MutableStateFlow(AccountUiState())
            val accountRepository = mockk<AccountRepositoryImpl>()
            every { accountRepository.uiState } returns accounts
            val liveRepository = mockk<LiveRepository>()
            coEvery { liveRepository.getLiveAreaList() } returns emptyList()
            coEvery { liveRepository.getLiveRecommend() } returns mockk { every { list } returns emptyList() }
            coEvery { liveRepository.getFollowLive() } returns
                mockk {
                    every { rooms } returns emptyList()
                    every { total } returns 1
                }
            val viewModel = LiveHomeViewModel(liveRepository, accountRepository)
            try {
                advanceUntilIdle()
                viewModel.loadFollowLive()
                advanceUntilIdle()
                coVerify(exactly = 1) { liveRepository.getLiveAreaList() }
                coVerify(exactly = 1) { liveRepository.getLiveRecommend() }
                coVerify(exactly = 0) { liveRepository.getFollowLive(any()) }
                assertThat(viewModel.uiState.value.followError).isFalse()

                accounts.value = AccountUiState(isLogin = true, uid = 42)
                advanceUntilIdle()
                coVerify(exactly = 1) { liveRepository.getFollowLive(any()) }
                assertThat(viewModel.uiState.value.followTotal).isEqualTo(1)

                accounts.value = AccountUiState()
                advanceUntilIdle()
                assertThat(viewModel.uiState.value.followTotal).isEqualTo(0)
                assertThat(viewModel.uiState.value.followError).isFalse()
            } finally {
                viewModel.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }
}
