package com.cropguard.ai.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DeviceClass {
    SmallPhone,
    Phone,
    Foldable,
    Tablet,
}

@Composable
fun rememberDeviceClass(): DeviceClass {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return when {
        widthDp < 360 -> DeviceClass.SmallPhone
        widthDp < 600 -> DeviceClass.Phone
        widthDp < 840 -> DeviceClass.Foldable
        else -> DeviceClass.Tablet
    }
}

fun DeviceClass.screenHorizontalPadding(): Dp = when (this) {
    DeviceClass.SmallPhone -> 12.dp
    DeviceClass.Phone -> 16.dp
    DeviceClass.Foldable -> 24.dp
    DeviceClass.Tablet -> 32.dp
}

fun DeviceClass.maxReadableContentWidth(): Dp = when (this) {
    DeviceClass.SmallPhone -> 560.dp
    DeviceClass.Phone -> 640.dp
    DeviceClass.Foldable -> 760.dp
    DeviceClass.Tablet -> 920.dp
}
