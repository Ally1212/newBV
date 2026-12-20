package dev.frost819.newbv.app.ui.screen.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import dev.frost819.newbv.R
import dev.frost819.newbv.app.ui.component.LoadingTip
import dev.frost819.newbv.app.ui.component.RetryButton
import dev.frost819.newbv.app.viewmodel.login.LoginViewModel
import dev.frost819.newbv.biliapi.entity.login.QrLoginState
import io.github.g0dkar.qrcode.QRCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 扫码登录页面。
 *
 * 页面只保留二维码、当前状态和重试入口，减少电视端阅读负担。
 *
 * @param viewModel 登录 ViewModel。
 * @param onLoginSuccess 登录成功回调（用于导航返回）。
 */
@Composable
fun QrLoginContent(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.requestAppQrCode()
    }

    LaunchedEffect(uiState.state) {
        if (uiState.state == QrLoginState.Success) {
            onLoginSuccess()
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.cancelPolling() }
    }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(18.dp))
            when (uiState.state) {
                QrLoginState.Ready, QrLoginState.RequestingQRCode ->
                    LoadingTip(label = stringResource(R.string.login_requesting))
                QrLoginState.WaitingForScan, QrLoginState.WaitingForConfirm ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        key(uiState.qrUrl) {
                            QrCodeImage(
                                url = uiState.qrUrl,
                                modifier = Modifier.size(220.dp),
                            )
                        }
                        Text(
                            text =
                                stringResource(
                                    if (uiState.state == QrLoginState.WaitingForScan) {
                                        R.string.login_wait_for_scan
                                    } else {
                                        R.string.login_wait_for_confirm
                                    },
                                ),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                QrLoginState.Success ->
                    Text(
                        text = stringResource(R.string.login_success),
                        style = MaterialTheme.typography.titleLarge,
                    )
                QrLoginState.Expired, QrLoginState.Error, QrLoginState.Unknown -> {
                    val retryFocusRequester = remember { FocusRequester() }
                    val expired = uiState.state == QrLoginState.Expired
                    val title = stringResource(if (expired) R.string.login_expired else R.string.login_error)
                    LaunchedEffect(uiState.state) {
                        retryFocusRequester.requestFocus()
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(text = title, style = MaterialTheme.typography.titleLarge)
                        RetryButton(
                            onClick = { viewModel.requestAppQrCode() },
                            focusRequester = retryFocusRequester,
                        )
                    }
                }
            }
        }
    }
}

/** 将 URL 渲染为二维码图片。 */
@Composable
private fun QrCodeImage(
    url: String,
    modifier: Modifier = Modifier,
) {
    if (url.isEmpty()) return
    val qrImage by produceState<ImageBitmap?>(null, url) {
        value =
            withContext(Dispatchers.Default) {
                val graphics = QRCode(url).render()
                val bitmap = graphics.nativeImage() as android.graphics.Bitmap
                bitmap.asImageBitmap()
            }
    }
    Box(
        modifier =
            modifier
                .clip(MaterialTheme.shapes.large)
                .border(2.dp, MaterialTheme.colorScheme.border, MaterialTheme.shapes.large)
                .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        val image = qrImage
        if (image == null) {
            LoadingTip(label = stringResource(R.string.login_requesting))
        } else {
            Image(
                modifier = Modifier.size(184.dp),
                bitmap = image,
                contentDescription = "QR Code",
            )
        }
    }
}
