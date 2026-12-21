package com.ctomall.waweb.ui

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ctomall.waweb.R
import com.ctomall.waweb.data.ConnectionState
import com.ctomall.waweb.data.WebUiState
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun LinkDeviceScreen(
    state: WebUiState,
    onRefreshQr: () -> Unit,
    onEnterDemo: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(palette.appBackground),
    ) {
        val wide = maxWidth >= 860.dp
        val horizontalPadding = if (wide) 42.dp else 22.dp
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandLockup()
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                if (wide) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 1080.dp)
                            .padding(horizontal = horizontalPadding, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(66.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        QrStage(
                            state = state,
                            onRefreshQr = onRefreshQr,
                            onEnterDemo = onEnterDemo,
                            modifier = Modifier.weight(1f),
                        )
                        LinkInstructions(
                            onNotify = onNotify,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = horizontalPadding, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        LinkHeading(centered = true)
                        Spacer(Modifier.height(22.dp))
                        QrStage(
                            state = state,
                            onRefreshQr = onRefreshQr,
                            onEnterDemo = onEnterDemo,
                        )
                        Spacer(Modifier.height(26.dp))
                        LinkInstructions(
                            showHeading = false,
                            onNotify = onNotify,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = palette.textMuted,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.link_privacy),
                    style = WaType.bodySmall.copy(fontSize = 12.sp),
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun BrandLockup() {
    val palette = LocalWaPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(31.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(palette.accentButton),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = null,
                tint = palette.onAccentButton,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.brand_title),
            style = WaType.brand,
            color = palette.textPrimary,
        )
    }
}

@Composable
private fun LinkHeading(centered: Boolean = false) {
    val palette = LocalWaPalette.current
    Column(horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
        Text(
            text = stringResource(R.string.link_title),
            style = WaType.pageTitle.copy(fontSize = if (centered) 25.sp else 30.sp),
            color = palette.textPrimary,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.link_intro),
            style = WaType.body.copy(fontSize = 14.5.sp),
            color = palette.textSecondary,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        )
    }
}

@Composable
private fun LinkInstructions(
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
    showHeading: Boolean = true,
) {
    val palette = LocalWaPalette.current
    val phoneUnavailable = stringResource(R.string.phone_link_unavailable)
    Column(modifier = modifier) {
        if (showHeading) {
            LinkHeading()
            Spacer(Modifier.height(28.dp))
        }
        LinkStep(1, stringResource(R.string.link_step1))
        LinkStep(2, stringResource(R.string.link_step2))
        LinkStep(3, stringResource(R.string.link_step3))
        LinkStep(4, stringResource(R.string.link_step4))
        Spacer(Modifier.height(14.dp))
        TextButton(
            onClick = { onNotify(phoneUnavailable) },
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Phone,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = stringResource(R.string.link_with_phone),
                color = palette.accent,
                style = WaType.body.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp),
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.demoBannerBg.copy(alpha = if (palette.isDark) 0.9f else 0.75f))
                .padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = palette.demoBannerFg,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(16.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = stringResource(R.string.wupp_notice),
                style = WaType.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                color = palette.demoBannerFg,
            )
        }
    }
}

@Composable
private fun LinkStep(number: Int, text: String) {
    val palette = LocalWaPalette.current
    Row(
        modifier = Modifier.padding(vertical = 7.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                    if (palette.isDark) {
                        palette.chipSelectedBg
                    } else {
                        palette.chipSelectedBg
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                color = palette.accent,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(13.dp))
        Text(
            text = text,
            style = WaType.body,
            color = palette.textPrimary,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun QrStage(
    state: WebUiState,
    onRefreshQr: () -> Unit,
    onEnterDemo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            tonalElevation = 0.dp,
        ) {
            Box(
                modifier = Modifier
                    .padding(15.dp)
                    .size(248.dp),
                contentAlignment = Alignment.Center,
            ) {
                val payload = state.qrPayload
                when {
                    payload != null -> {
                        val bitmap = remember(payload) { demoQrBitmap(payload) }
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = stringResource(
                                if (state.isDemoTransport) R.string.qr_demo_label else R.string.qr_ready_label
                            ),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp)),
                        )
                    }

                    state.connection == ConnectionState.Error -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = palette.danger,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = state.linkError ?: stringResource(R.string.qr_waiting),
                                color = palette.textSecondary,
                                style = WaType.bodySmall,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = palette.accent,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(30.dp),
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.qr_loading),
                                color = palette.textSecondary,
                                style = WaType.bodySmall,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(13.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = if (state.isDemoTransport) {
                    stringResource(R.string.qr_demo_label)
                } else if (state.qrPayload != null) {
                    stringResource(R.string.qr_ready_label)
                } else {
                    stringResource(R.string.qr_waiting)
                },
                style = WaType.meta.copy(fontSize = 12.sp),
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(16.dp))
        if (state.isDemoTransport) {
            Button(
                onClick = onEnterDemo,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentButton,
                    contentColor = palette.onAccentButton,
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 22.dp,
                    vertical = 12.dp,
                ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.explore_demo),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }
            Spacer(Modifier.height(4.dp))
        }
        TextButton(
            onClick = onRefreshQr,
            enabled = state.connection != ConnectionState.Starting,
        ) {
            Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.retry_qr),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        if (state.linkError != null && state.connection != ConnectionState.Error) {
            Text(
                text = state.linkError,
                color = palette.danger,
                style = WaType.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun demoQrBitmap(payload: String): Bitmap {
    val size = 696
    val matrix = QRCodeWriter().encode(
        payload,
        BarcodeFormat.QR_CODE,
        size,
        size,
        mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8",
        ),
    )
    val pixels = IntArray(size * size)
    for (y in 0 until size) {
        val offset = y * size
        for (x in 0 until size) {
            pixels[offset + x] = if (matrix.get(x, y)) {
                AndroidColor.rgb(17, 27, 33)
            } else {
                AndroidColor.WHITE
            }
        }
    }
    return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
}
