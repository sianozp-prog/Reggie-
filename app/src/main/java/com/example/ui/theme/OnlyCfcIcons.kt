package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private inline fun buildMaterialVector(
    name: String,
    autoMirror: Boolean = false,
    block: ImageVector.Builder.() -> Unit
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
    autoMirror = autoMirror
).apply(block).build()

private val _helpOutlineAutoMirrored: ImageVector by lazy {
    buildMaterialVector(name = "AutoMirrored.Filled.HelpOutline", autoMirror = true) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(11.0f, 18.0f)
            horizontalLineToRelative(2.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineToRelative(2.0f)
            close()
            moveTo(12.0f, 2.0f)
            curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
            reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
            reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
            reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
            close()
            moveTo(12.0f, 20.0f)
            curveToRelative(-4.41f, 0.0f, -8.0f, -3.59f, -8.0f, -8.0f)
            reflectiveCurveToRelative(3.59f, -8.0f, 8.0f, -8.0f)
            reflectiveCurveToRelative(8.0f, 3.59f, 8.0f, 8.0f)
            reflectiveCurveToRelative(-3.59f, 8.0f, -8.0f, 8.0f)
            close()
            moveTo(12.0f, 6.0f)
            curveToRelative(-2.21f, 0.0f, -4.0f, 1.79f, -4.0f, 4.0f)
            horizontalLineToRelative(2.0f)
            curveToRelative(0.0f, -1.1f, 0.9f, -2.0f, 2.0f, -2.0f)
            reflectiveCurveToRelative(2.0f, 0.9f, 2.0f, 2.0f)
            curveToRelative(0.0f, 2.0f, -3.0f, 1.75f, -3.0f, 5.0f)
            horizontalLineToRelative(2.0f)
            curveToRelative(0.0f, -2.25f, 3.0f, -2.5f, 3.0f, -5.0f)
            curveToRelative(0.0f, -2.21f, -1.79f, -4.0f, -4.0f, -4.0f)
            close()
        }
    }
}
val Icons.AutoMirrored.Filled.HelpOutline: ImageVector
    get() = _helpOutlineAutoMirrored

private val _loginAutoMirrored: ImageVector by lazy {
    buildMaterialVector(name = "AutoMirrored.Filled.Login", autoMirror = true) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(11.0f, 7.0f)
            lineTo(9.6f, 8.4f)
            lineToRelative(2.6f, 2.6f)
            horizontalLineTo(2.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(10.2f)
            lineToRelative(-2.6f, 2.6f)
            lineTo(11.0f, 17.0f)
            lineToRelative(5.0f, -5.0f)
            lineTo(11.0f, 7.0f)
            close()
            moveTo(20.0f, 19.0f)
            horizontalLineToRelative(-8.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(8.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineTo(5.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            horizontalLineToRelative(-8.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(8.0f)
            verticalLineTo(19.0f)
            close()
        }
    }
}
val Icons.AutoMirrored.Filled.Login: ImageVector
    get() = _loginAutoMirrored

private val _logoutAutoMirrored: ImageVector by lazy {
    buildMaterialVector(name = "AutoMirrored.Filled.Logout", autoMirror = true) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17.0f, 7.0f)
            lineToRelative(-1.41f, 1.41f)
            lineTo(18.17f, 11.0f)
            horizontalLineTo(8.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(10.17f)
            lineToRelative(-2.58f, 2.58f)
            lineTo(17.0f, 17.0f)
            lineToRelative(5.0f, -5.0f)
            close()
            moveTo(4.0f, 5.0f)
            horizontalLineToRelative(8.0f)
            verticalLineTo(3.0f)
            horizontalLineTo(4.0f)
            curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
            verticalLineToRelative(14.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            horizontalLineToRelative(8.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineTo(4.0f)
            verticalLineTo(5.0f)
            close()
        }
    }
}
val Icons.AutoMirrored.Filled.Logout: ImageVector
    get() = _logoutAutoMirrored

private val _openInNewAutoMirrored: ImageVector by lazy {
    buildMaterialVector(name = "AutoMirrored.Filled.OpenInNew", autoMirror = true) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19.0f, 19.0f)
            horizontalLineTo(5.0f)
            verticalLineTo(5.0f)
            horizontalLineToRelative(7.0f)
            verticalLineTo(3.0f)
            horizontalLineTo(5.0f)
            curveToRelative(-1.11f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
            verticalLineToRelative(14.0f)
            curveToRelative(0.0f, 1.1f, 0.89f, 2.0f, 2.0f, 2.0f)
            horizontalLineToRelative(14.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineToRelative(-7.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineToRelative(7.0f)
            close()
            moveTo(14.0f, 3.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(3.59f)
            lineToRelative(-9.83f, 9.83f)
            lineToRelative(1.41f, 1.41f)
            lineTo(19.0f, 6.41f)
            verticalLineTo(10.0f)
            horizontalLineToRelative(2.0f)
            verticalLineTo(3.0f)
            horizontalLineToRelative(-7.0f)
            close()
        }
    }
}
val Icons.AutoMirrored.Filled.OpenInNew: ImageVector
    get() = _openInNewAutoMirrored

private val _replyAutoMirrored: ImageVector by lazy {
    buildMaterialVector(name = "AutoMirrored.Filled.Reply", autoMirror = true) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(10.0f, 9.0f)
            verticalLineTo(5.0f)
            lineToRelative(-7.0f, 7.0f)
            lineToRelative(7.0f, 7.0f)
            verticalLineToRelative(-4.1f)
            curveToRelative(5.0f, 0.0f, 8.5f, 1.6f, 11.0f, 5.1f)
            curveToRelative(-1.0f, -5.0f, -4.0f, -10.0f, -11.0f, -11.0f)
            close()
        }
    }
}
val Icons.AutoMirrored.Filled.Reply: ImageVector
    get() = _replyAutoMirrored

private val _addPhotoAlternate: ImageVector by lazy {
    buildMaterialVector(name = "Filled.AddPhotoAlternate", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19.0f, 7.0f)
            verticalLineToRelative(2.99f)
            reflectiveCurveToRelative(-1.99f, 0.01f, -2.0f, 0.0f)
            lineTo(17.0f, 7.0f)
            horizontalLineToRelative(-3.0f)
            reflectiveCurveToRelative(0.01f, -1.99f, 0.0f, -2.0f)
            horizontalLineToRelative(3.0f)
            lineTo(17.0f, 2.0f)
            horizontalLineToRelative(2.0f)
            verticalLineToRelative(3.0f)
            horizontalLineToRelative(3.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(-3.0f)
            close()
            moveTo(16.0f, 11.0f)
            lineTo(16.0f, 8.0f)
            horizontalLineToRelative(-3.0f)
            lineTo(13.0f, 5.0f)
            lineTo(5.0f, 5.0f)
            curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
            verticalLineToRelative(12.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            horizontalLineToRelative(12.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineToRelative(-8.0f)
            horizontalLineToRelative(-3.0f)
            close()
            moveTo(5.0f, 19.0f)
            lineToRelative(3.0f, -4.0f)
            lineToRelative(2.0f, 3.0f)
            lineToRelative(3.0f, -4.0f)
            lineToRelative(4.0f, 5.0f)
            lineTo(5.0f, 19.0f)
            close()
        }
    }
}
val Icons.Filled.AddPhotoAlternate: ImageVector
    get() = _addPhotoAlternate

private val _adminPanelSettings: ImageVector by lazy {
    buildMaterialVector(name = "Filled.AdminPanelSettings", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17.0f, 11.0f)
            curveToRelative(0.34f, 0.0f, 0.67f, 0.04f, 1.0f, 0.09f)
            verticalLineTo(6.27f)
            lineTo(10.5f, 3.0f)
            lineTo(3.0f, 6.27f)
            verticalLineToRelative(4.91f)
            curveToRelative(0.0f, 4.54f, 3.2f, 8.79f, 7.5f, 9.82f)
            curveToRelative(0.55f, -0.13f, 1.08f, -0.32f, 1.6f, -0.55f)
            curveTo(11.41f, 19.47f, 11.0f, 18.28f, 11.0f, 17.0f)
            curveTo(11.0f, 13.69f, 13.69f, 11.0f, 17.0f, 11.0f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(17.0f, 13.0f)
            curveToRelative(-2.21f, 0.0f, -4.0f, 1.79f, -4.0f, 4.0f)
            curveToRelative(0.0f, 2.21f, 1.79f, 4.0f, 4.0f, 4.0f)
            reflectiveCurveToRelative(4.0f, -1.79f, 4.0f, -4.0f)
            curveTo(21.0f, 14.79f, 19.21f, 13.0f, 17.0f, 13.0f)
            close()
            moveTo(17.0f, 14.38f)
            curveToRelative(0.62f, 0.0f, 1.12f, 0.51f, 1.12f, 1.12f)
            reflectiveCurveToRelative(-0.51f, 1.12f, -1.12f, 1.12f)
            reflectiveCurveToRelative(-1.12f, -0.51f, -1.12f, -1.12f)
            reflectiveCurveTo(16.38f, 14.38f, 17.0f, 14.38f)
            close()
            moveTo(17.0f, 19.75f)
            curveToRelative(-0.93f, 0.0f, -1.74f, -0.46f, -2.24f, -1.17f)
            curveToRelative(0.05f, -0.72f, 1.51f, -1.08f, 2.24f, -1.08f)
            reflectiveCurveToRelative(2.19f, 0.36f, 2.24f, 1.08f)
            curveTo(18.74f, 19.29f, 17.93f, 19.75f, 17.0f, 19.75f)
            close()
        }
    }
}
val Icons.Filled.AdminPanelSettings: ImageVector
    get() = _adminPanelSettings

private val _autoAwesome: ImageVector by lazy {
    buildMaterialVector(name = "Filled.AutoAwesome", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19.0f, 9.0f)
            lineToRelative(1.25f, -2.75f)
            lineTo(23.0f, 5.0f)
            lineToRelative(-2.75f, -1.25f)
            lineTo(19.0f, 1.0f)
            lineToRelative(-1.25f, 2.75f)
            lineTo(15.0f, 5.0f)
            lineToRelative(2.75f, 1.25f)
            lineTo(19.0f, 9.0f)
            close()
            moveTo(11.5f, 9.5f)
            lineTo(9.0f, 4.0f)
            lineTo(6.5f, 9.5f)
            lineTo(1.0f, 12.0f)
            lineToRelative(5.5f, 2.5f)
            lineTo(9.0f, 20.0f)
            lineToRelative(2.5f, -5.5f)
            lineTo(17.0f, 12.0f)
            lineToRelative(-5.5f, -2.5f)
            close()
            moveTo(19.0f, 15.0f)
            lineToRelative(-1.25f, 2.75f)
            lineTo(15.0f, 19.0f)
            lineToRelative(2.75f, 1.25f)
            lineTo(19.0f, 23.0f)
            lineToRelative(1.25f, -2.75f)
            lineTo(23.0f, 19.0f)
            lineToRelative(-2.75f, -1.25f)
            lineTo(19.0f, 15.0f)
            close()
        }
    }
}
val Icons.Filled.AutoAwesome: ImageVector
    get() = _autoAwesome

private val _bookmark: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Bookmark", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17.0f, 3.0f)
            horizontalLineTo(7.0f)
            curveToRelative(-1.1f, 0.0f, -1.99f, 0.9f, -1.99f, 2.0f)
            lineTo(5.0f, 21.0f)
            lineToRelative(7.0f, -3.0f)
            lineToRelative(7.0f, 3.0f)
            verticalLineTo(5.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            close()
        }
    }
}
val Icons.Filled.Bookmark: ImageVector
    get() = _bookmark

private val _chatBubbleOutline: ImageVector by lazy {
    buildMaterialVector(name = "Filled.ChatBubbleOutline", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20.0f, 2.0f)
            lineTo(4.0f, 2.0f)
            curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
            verticalLineToRelative(18.0f)
            lineToRelative(4.0f, -4.0f)
            horizontalLineToRelative(14.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            lineTo(22.0f, 4.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            close()
            moveTo(20.0f, 16.0f)
            lineTo(6.0f, 16.0f)
            lineToRelative(-2.0f, 2.0f)
            lineTo(4.0f, 4.0f)
            horizontalLineToRelative(16.0f)
            verticalLineToRelative(12.0f)
            close()
        }
    }
}
val Icons.Filled.ChatBubbleOutline: ImageVector
    get() = _chatBubbleOutline

private val _cleaningServices: ImageVector by lazy {
    buildMaterialVector(name = "Filled.CleaningServices", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(16.0f, 11.0f)
            horizontalLineToRelative(-1.0f)
            verticalLineTo(3.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            horizontalLineToRelative(-2.0f)
            curveTo(9.9f, 1.0f, 9.0f, 1.9f, 9.0f, 3.0f)
            verticalLineToRelative(8.0f)
            horizontalLineTo(8.0f)
            curveToRelative(-2.76f, 0.0f, -5.0f, 2.24f, -5.0f, 5.0f)
            verticalLineToRelative(7.0f)
            horizontalLineToRelative(18.0f)
            verticalLineToRelative(-7.0f)
            curveTo(21.0f, 13.24f, 18.76f, 11.0f, 16.0f, 11.0f)
            close()
            moveTo(19.0f, 21.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineToRelative(-3.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
            verticalLineToRelative(3.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineToRelative(-3.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
            verticalLineToRelative(3.0f)
            horizontalLineTo(9.0f)
            verticalLineToRelative(-3.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
            verticalLineToRelative(3.0f)
            horizontalLineTo(5.0f)
            verticalLineToRelative(-5.0f)
            curveToRelative(0.0f, -1.65f, 1.35f, -3.0f, 3.0f, -3.0f)
            horizontalLineToRelative(8.0f)
            curveToRelative(1.65f, 0.0f, 3.0f, 1.35f, 3.0f, 3.0f)
            verticalLineTo(21.0f)
            close()
        }
    }
}
val Icons.Filled.CleaningServices: ImageVector
    get() = _cleaningServices

private val _cloudOff: ImageVector by lazy {
    buildMaterialVector(name = "Filled.CloudOff", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4.0f, 12.0f, 4.0f)
            curveToRelative(-1.48f, 0.0f, -2.85f, 0.43f, -4.01f, 1.17f)
            lineToRelative(1.46f, 1.46f)
            curveTo(10.21f, 6.23f, 11.08f, 6.0f, 12.0f, 6.0f)
            curveToRelative(3.04f, 0.0f, 5.5f, 2.46f, 5.5f, 5.5f)
            verticalLineToRelative(0.5f)
            horizontalLineTo(19.0f)
            curveToRelative(1.66f, 0.0f, 3.0f, 1.34f, 3.0f, 3.0f)
            curveToRelative(0.0f, 1.13f, -0.64f, 2.11f, -1.56f, 2.62f)
            lineToRelative(1.45f, 1.45f)
            curveTo(23.16f, 18.16f, 24.0f, 16.68f, 24.0f, 15.0f)
            curveToRelative(0.0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
            moveTo(3.0f, 5.27f)
            lineToRelative(2.75f, 2.74f)
            curveTo(2.56f, 8.15f, 0.0f, 10.77f, 0.0f, 14.0f)
            curveToRelative(0.0f, 3.31f, 2.69f, 6.0f, 6.0f, 6.0f)
            horizontalLineToRelative(11.73f)
            lineToRelative(2.0f, 2.0f)
            lineTo(21.0f, 20.73f)
            lineTo(4.27f, 4.0f)
            lineTo(3.0f, 5.27f)
            close()
            moveTo(7.73f, 10.0f)
            lineToRelative(8.0f, 8.0f)
            horizontalLineTo(6.0f)
            curveToRelative(-2.21f, 0.0f, -4.0f, -1.79f, -4.0f, -4.0f)
            reflectiveCurveToRelative(1.79f, -4.0f, 4.0f, -4.0f)
            horizontalLineToRelative(1.73f)
            close()
        }
    }
}
val Icons.Filled.CloudOff: ImageVector
    get() = _cloudOff

private val _compareArrows: ImageVector by lazy {
    buildMaterialVector(name = "Filled.CompareArrows", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(9.01f, 14.0f)
            horizontalLineTo(2.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(7.01f)
            verticalLineToRelative(3.0f)
            lineTo(13.0f, 15.0f)
            lineToRelative(-3.99f, -4.0f)
            verticalLineTo(14.0f)
            close()
            moveTo(14.99f, 13.0f)
            verticalLineToRelative(-3.0f)
            horizontalLineTo(22.0f)
            verticalLineTo(8.0f)
            horizontalLineToRelative(-7.01f)
            verticalLineTo(5.0f)
            lineTo(11.0f, 9.0f)
            lineTo(14.99f, 13.0f)
            close()
        }
    }
}
val Icons.Filled.CompareArrows: ImageVector
    get() = _compareArrows

private val _darkMode: ImageVector by lazy {
    buildMaterialVector(name = "Filled.DarkMode", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.0f, 3.0f)
            curveToRelative(-4.97f, 0.0f, -9.0f, 4.03f, -9.0f, 9.0f)
            reflectiveCurveToRelative(4.03f, 9.0f, 9.0f, 9.0f)
            reflectiveCurveToRelative(9.0f, -4.03f, 9.0f, -9.0f)
            curveToRelative(0.0f, -0.46f, -0.04f, -0.92f, -0.1f, -1.36f)
            curveToRelative(-0.98f, 1.37f, -2.58f, 2.26f, -4.4f, 2.26f)
            curveToRelative(-2.98f, 0.0f, -5.4f, -2.42f, -5.4f, -5.4f)
            curveToRelative(0.0f, -1.81f, 0.89f, -3.42f, 2.26f, -4.4f)
            curveTo(12.92f, 3.04f, 12.46f, 3.0f, 12.0f, 3.0f)
            lineTo(12.0f, 3.0f)
            close()
        }
    }
}
val Icons.Filled.DarkMode: ImageVector
    get() = _darkMode

private val _deleteForever: ImageVector by lazy {
    buildMaterialVector(name = "Filled.DeleteForever", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6.0f, 19.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            horizontalLineToRelative(8.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            lineTo(18.0f, 7.0f)
            lineTo(6.0f, 7.0f)
            verticalLineToRelative(12.0f)
            close()
            moveTo(8.46f, 11.88f)
            lineToRelative(1.41f, -1.41f)
            lineTo(12.0f, 12.59f)
            lineToRelative(2.12f, -2.12f)
            lineToRelative(1.41f, 1.41f)
            lineTo(13.41f, 14.0f)
            lineToRelative(2.12f, 2.12f)
            lineToRelative(-1.41f, 1.41f)
            lineTo(12.0f, 15.41f)
            lineToRelative(-2.12f, 2.12f)
            lineToRelative(-1.41f, -1.41f)
            lineTo(10.59f, 14.0f)
            lineToRelative(-2.13f, -2.12f)
            close()
            moveTo(15.5f, 4.0f)
            lineToRelative(-1.0f, -1.0f)
            horizontalLineToRelative(-5.0f)
            lineToRelative(-1.0f, 1.0f)
            lineTo(5.0f, 4.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(14.0f)
            lineTo(19.0f, 4.0f)
            close()
        }
    }
}
val Icons.Filled.DeleteForever: ImageVector
    get() = _deleteForever

private val _deleteSweep: ImageVector by lazy {
    buildMaterialVector(name = "Filled.DeleteSweep", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15.0f, 16.0f)
            horizontalLineToRelative(4.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(-4.0f)
            close()
            moveTo(15.0f, 8.0f)
            horizontalLineToRelative(7.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(-7.0f)
            close()
            moveTo(15.0f, 12.0f)
            horizontalLineToRelative(6.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(-6.0f)
            close()
            moveTo(3.0f, 18.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            horizontalLineToRelative(6.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            lineTo(13.0f, 8.0f)
            lineTo(3.0f, 8.0f)
            verticalLineToRelative(10.0f)
            close()
            moveTo(14.0f, 5.0f)
            horizontalLineToRelative(-3.0f)
            lineToRelative(-1.0f, -1.0f)
            lineTo(6.0f, 4.0f)
            lineTo(5.0f, 5.0f)
            lineTo(2.0f, 5.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(12.0f)
            close()
        }
    }
}
val Icons.Filled.DeleteSweep: ImageVector
    get() = _deleteSweep

private val _emojiEvents: ImageVector by lazy {
    buildMaterialVector(name = "Filled.EmojiEvents", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19.0f, 5.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineTo(3.0f)
            horizontalLineTo(7.0f)
            verticalLineToRelative(2.0f)
            horizontalLineTo(5.0f)
            curveTo(3.9f, 5.0f, 3.0f, 5.9f, 3.0f, 7.0f)
            verticalLineToRelative(1.0f)
            curveToRelative(0.0f, 2.55f, 1.92f, 4.63f, 4.39f, 4.94f)
            curveToRelative(0.63f, 1.5f, 1.98f, 2.63f, 3.61f, 2.96f)
            verticalLineTo(19.0f)
            horizontalLineTo(7.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(10.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineToRelative(-4.0f)
            verticalLineToRelative(-3.1f)
            curveToRelative(1.63f, -0.33f, 2.98f, -1.46f, 3.61f, -2.96f)
            curveTo(19.08f, 12.63f, 21.0f, 10.55f, 21.0f, 8.0f)
            verticalLineTo(7.0f)
            curveTo(21.0f, 5.9f, 20.1f, 5.0f, 19.0f, 5.0f)
            close()
            moveTo(5.0f, 8.0f)
            verticalLineTo(7.0f)
            horizontalLineToRelative(2.0f)
            verticalLineToRelative(3.82f)
            curveTo(5.84f, 10.4f, 5.0f, 9.3f, 5.0f, 8.0f)
            close()
            moveTo(19.0f, 8.0f)
            curveToRelative(0.0f, 1.3f, -0.84f, 2.4f, -2.0f, 2.82f)
            verticalLineTo(7.0f)
            horizontalLineToRelative(2.0f)
            verticalLineTo(8.0f)
            close()
        }
    }
}
val Icons.Filled.EmojiEvents: ImageVector
    get() = _emojiEvents

private val _flag: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Flag", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(14.4f, 6.0f)
            lineTo(14.0f, 4.0f)
            horizontalLineTo(5.0f)
            verticalLineToRelative(17.0f)
            horizontalLineToRelative(2.0f)
            verticalLineToRelative(-7.0f)
            horizontalLineToRelative(5.6f)
            lineToRelative(0.4f, 2.0f)
            horizontalLineToRelative(7.0f)
            verticalLineTo(6.0f)
            close()
        }
    }
}
val Icons.Filled.Flag: ImageVector
    get() = _flag

private val _forum: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Forum", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(21.0f, 6.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineToRelative(9.0f)
            lineTo(6.0f, 15.0f)
            verticalLineToRelative(2.0f)
            curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
            horizontalLineToRelative(11.0f)
            lineToRelative(4.0f, 4.0f)
            lineTo(22.0f, 7.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            close()
            moveTo(17.0f, 12.0f)
            lineTo(17.0f, 3.0f)
            curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
            lineTo(3.0f, 2.0f)
            curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
            verticalLineToRelative(14.0f)
            lineToRelative(4.0f, -4.0f)
            horizontalLineToRelative(10.0f)
            curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
            close()
        }
    }
}
val Icons.Filled.Forum: ImageVector
    get() = _forum

private val _gavel: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Gavel", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(5.25f, 8.069f)
            lineToRelative(2.83f, -2.827f)
            lineToRelative(14.134f, 14.15f)
            lineToRelative(-2.83f, 2.827f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(9.486f, 3.827f)
            lineToRelative(2.828f, -2.829f)
            lineToRelative(5.658f, 5.656f)
            lineToRelative(-2.828f, 2.829f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(0.999f, 12.315f)
            lineToRelative(2.828f, -2.828f)
            lineToRelative(5.657f, 5.657f)
            lineToRelative(-2.828f, 2.828f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(1.0f, 21.0f)
            horizontalLineToRelative(12.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(-12.0f)
            close()
        }
    }
}
val Icons.Filled.Gavel: ImageVector
    get() = _gavel

private val _groups: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Groups", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.0f, 12.75f)
            curveToRelative(1.63f, 0.0f, 3.07f, 0.39f, 4.24f, 0.9f)
            curveToRelative(1.08f, 0.48f, 1.76f, 1.56f, 1.76f, 2.73f)
            lineTo(18.0f, 18.0f)
            horizontalLineTo(6.0f)
            lineToRelative(0.0f, -1.61f)
            curveToRelative(0.0f, -1.18f, 0.68f, -2.26f, 1.76f, -2.73f)
            curveTo(8.93f, 13.14f, 10.37f, 12.75f, 12.0f, 12.75f)
            close()
            moveTo(4.0f, 13.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            reflectiveCurveToRelative(-2.0f, 0.9f, -2.0f, 2.0f)
            curveTo(2.0f, 12.1f, 2.9f, 13.0f, 4.0f, 13.0f)
            close()
            moveTo(5.13f, 14.1f)
            curveTo(4.76f, 14.04f, 4.39f, 14.0f, 4.0f, 14.0f)
            curveToRelative(-0.99f, 0.0f, -1.93f, 0.21f, -2.78f, 0.58f)
            curveTo(0.48f, 14.9f, 0.0f, 15.62f, 0.0f, 16.43f)
            verticalLineTo(18.0f)
            lineToRelative(4.5f, 0.0f)
            verticalLineToRelative(-1.61f)
            curveTo(4.5f, 15.56f, 4.73f, 14.78f, 5.13f, 14.1f)
            close()
            moveTo(20.0f, 13.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            reflectiveCurveToRelative(-2.0f, 0.9f, -2.0f, 2.0f)
            curveTo(18.0f, 12.1f, 18.9f, 13.0f, 20.0f, 13.0f)
            close()
            moveTo(24.0f, 16.43f)
            curveToRelative(0.0f, -0.81f, -0.48f, -1.53f, -1.22f, -1.85f)
            curveTo(21.93f, 14.21f, 20.99f, 14.0f, 20.0f, 14.0f)
            curveToRelative(-0.39f, 0.0f, -0.76f, 0.04f, -1.13f, 0.1f)
            curveToRelative(0.4f, 0.68f, 0.63f, 1.46f, 0.63f, 2.29f)
            verticalLineTo(18.0f)
            lineToRelative(4.5f, 0.0f)
            verticalLineTo(16.43f)
            close()
            moveTo(12.0f, 6.0f)
            curveToRelative(1.66f, 0.0f, 3.0f, 1.34f, 3.0f, 3.0f)
            curveToRelative(0.0f, 1.66f, -1.34f, 3.0f, -3.0f, 3.0f)
            reflectiveCurveToRelative(-3.0f, -1.34f, -3.0f, -3.0f)
            curveTo(9.0f, 7.34f, 10.34f, 6.0f, 12.0f, 6.0f)
            close()
        }
    }
}
val Icons.Filled.Groups: ImageVector
    get() = _groups

private val _howToVote: ImageVector by lazy {
    buildMaterialVector(name = "Filled.HowToVote", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(18.0f, 13.0f)
            horizontalLineToRelative(-0.68f)
            lineToRelative(-2.0f, 2.0f)
            horizontalLineToRelative(1.91f)
            lineTo(19.0f, 17.0f)
            lineTo(5.0f, 17.0f)
            lineToRelative(1.78f, -2.0f)
            horizontalLineToRelative(2.05f)
            lineToRelative(-2.0f, -2.0f)
            lineTo(6.0f, 13.0f)
            lineToRelative(-3.0f, 3.0f)
            verticalLineToRelative(4.0f)
            curveToRelative(0.0f, 1.1f, 0.89f, 2.0f, 1.99f, 2.0f)
            lineTo(19.0f, 22.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.89f, 2.0f, -2.0f)
            verticalLineToRelative(-4.0f)
            lineToRelative(-3.0f, -3.0f)
            close()
            moveTo(17.0f, 7.95f)
            lineToRelative(-4.95f, 4.95f)
            lineToRelative(-3.54f, -3.54f)
            lineToRelative(4.95f, -4.95f)
            lineTo(17.0f, 7.95f)
            close()
            moveTo(12.76f, 2.29f)
            lineTo(6.39f, 8.66f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
            lineToRelative(4.95f, 4.95f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
            lineToRelative(6.36f, -6.36f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
            lineTo(14.16f, 2.3f)
            curveToRelative(-0.38f, -0.4f, -1.01f, -0.4f, -1.4f, -0.01f)
            close()
        }
    }
}
val Icons.Filled.HowToVote: ImageVector
    get() = _howToVote

private val _leaderboard: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Leaderboard", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7.5f, 21.0f)
            horizontalLineTo(2.0f)
            verticalLineTo(9.0f)
            horizontalLineToRelative(5.5f)
            verticalLineTo(21.0f)
            close()
            moveTo(14.75f, 3.0f)
            horizontalLineToRelative(-5.5f)
            verticalLineToRelative(18.0f)
            horizontalLineToRelative(5.5f)
            verticalLineTo(3.0f)
            close()
            moveTo(22.0f, 11.0f)
            horizontalLineToRelative(-5.5f)
            verticalLineToRelative(10.0f)
            horizontalLineTo(22.0f)
            verticalLineTo(11.0f)
            close()
        }
    }
}
val Icons.Filled.Leaderboard: ImageVector
    get() = _leaderboard

private val _newspaper: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Newspaper", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(22.0f, 3.0f)
            lineToRelative(-1.67f, 1.67f)
            lineTo(18.67f, 3.0f)
            lineTo(17.0f, 4.67f)
            lineTo(15.33f, 3.0f)
            lineToRelative(-1.66f, 1.67f)
            lineTo(12.0f, 3.0f)
            lineToRelative(-1.67f, 1.67f)
            lineTo(8.67f, 3.0f)
            lineTo(7.0f, 4.67f)
            lineTo(5.33f, 3.0f)
            lineTo(3.67f, 4.67f)
            lineTo(2.0f, 3.0f)
            verticalLineToRelative(16.0f)
            curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
            lineToRelative(16.0f, 0.0f)
            curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
            verticalLineTo(3.0f)
            close()
            moveTo(11.0f, 19.0f)
            horizontalLineTo(4.0f)
            verticalLineToRelative(-6.0f)
            horizontalLineToRelative(7.0f)
            verticalLineTo(19.0f)
            close()
            moveTo(20.0f, 19.0f)
            horizontalLineToRelative(-7.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineToRelative(7.0f)
            verticalLineTo(19.0f)
            close()
            moveTo(20.0f, 15.0f)
            horizontalLineToRelative(-7.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineToRelative(7.0f)
            verticalLineTo(15.0f)
            close()
            moveTo(20.0f, 11.0f)
            horizontalLineTo(4.0f)
            verticalLineTo(8.0f)
            horizontalLineToRelative(16.0f)
            verticalLineTo(11.0f)
            close()
        }
    }
}
val Icons.Filled.Newspaper: ImageVector
    get() = _newspaper

private val _privacyTip: ImageVector by lazy {
    buildMaterialVector(name = "Filled.PrivacyTip", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.0f, 1.0f)
            lineTo(3.0f, 5.0f)
            verticalLineToRelative(6.0f)
            curveToRelative(0.0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
            curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
            verticalLineTo(5.0f)
            lineTo(12.0f, 1.0f)
            lineTo(12.0f, 1.0f)
            close()
            moveTo(11.0f, 7.0f)
            horizontalLineToRelative(2.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineTo(7.0f)
            close()
            moveTo(11.0f, 11.0f)
            horizontalLineToRelative(2.0f)
            verticalLineToRelative(6.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineTo(11.0f)
            close()
        }
    }
}
val Icons.Filled.PrivacyTip: ImageVector
    get() = _privacyTip

private val _remove: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Remove", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19.0f, 13.0f)
            horizontalLineTo(5.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineToRelative(14.0f)
            verticalLineToRelative(2.0f)
            close()
        }
    }
}
val Icons.Filled.Remove: ImageVector
    get() = _remove

private val _shield: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Shield", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.0f, 1.0f)
            lineTo(3.0f, 5.0f)
            verticalLineToRelative(6.0f)
            curveToRelative(0.0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
            curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
            verticalLineTo(5.0f)
            lineToRelative(-9.0f, -4.0f)
            close()
        }
    }
}
val Icons.Filled.Shield: ImageVector
    get() = _shield

private val _sportsSoccer: ImageVector by lazy {
    buildMaterialVector(name = "Filled.SportsSoccer", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.0f, 2.0f)
            curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
            curveToRelative(0.0f, 5.52f, 4.48f, 10.0f, 10.0f, 10.0f)
            reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
            curveTo(22.0f, 6.48f, 17.52f, 2.0f, 12.0f, 2.0f)
            close()
            moveTo(13.0f, 5.3f)
            lineToRelative(1.35f, -0.95f)
            curveToRelative(1.82f, 0.56f, 3.37f, 1.76f, 4.38f, 3.34f)
            lineToRelative(-0.39f, 1.34f)
            lineToRelative(-1.35f, 0.46f)
            lineTo(13.0f, 6.7f)
            verticalLineTo(5.3f)
            close()
            moveTo(9.65f, 4.35f)
            lineTo(11.0f, 5.3f)
            verticalLineToRelative(1.4f)
            lineTo(7.01f, 9.49f)
            lineTo(5.66f, 9.03f)
            lineTo(5.27f, 7.69f)
            curveTo(6.28f, 6.12f, 7.83f, 4.92f, 9.65f, 4.35f)
            close()
            moveTo(7.08f, 17.11f)
            lineToRelative(-1.14f, 0.1f)
            curveTo(4.73f, 15.81f, 4.0f, 13.99f, 4.0f, 12.0f)
            curveToRelative(0.0f, -0.12f, 0.01f, -0.23f, 0.02f, -0.35f)
            lineToRelative(1.0f, -0.73f)
            lineTo(6.4f, 11.4f)
            lineToRelative(1.46f, 4.34f)
            lineTo(7.08f, 17.11f)
            close()
            moveTo(14.5f, 19.59f)
            curveTo(13.71f, 19.85f, 12.87f, 20.0f, 12.0f, 20.0f)
            reflectiveCurveToRelative(-1.71f, -0.15f, -2.5f, -0.41f)
            lineToRelative(-0.69f, -1.49f)
            lineTo(9.45f, 17.0f)
            horizontalLineToRelative(5.11f)
            lineToRelative(0.64f, 1.11f)
            lineTo(14.5f, 19.59f)
            close()
            moveTo(14.27f, 15.0f)
            horizontalLineTo(9.73f)
            lineToRelative(-1.35f, -4.02f)
            lineTo(12.0f, 8.44f)
            lineToRelative(3.63f, 2.54f)
            lineTo(14.27f, 15.0f)
            close()
            moveTo(18.06f, 17.21f)
            lineToRelative(-1.14f, -0.1f)
            lineToRelative(-0.79f, -1.37f)
            lineToRelative(1.46f, -4.34f)
            lineToRelative(1.39f, -0.47f)
            lineToRelative(1.0f, 0.73f)
            curveTo(19.99f, 11.77f, 20.0f, 11.88f, 20.0f, 12.0f)
            curveTo(20.0f, 13.99f, 19.27f, 15.81f, 18.06f, 17.21f)
            close()
        }
    }
}
val Icons.Filled.SportsSoccer: ImageVector
    get() = _sportsSoccer

private val _swapHoriz: ImageVector by lazy {
    buildMaterialVector(name = "Filled.SwapHoriz", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6.99f, 11.0f)
            lineTo(3.0f, 15.0f)
            lineToRelative(3.99f, 4.0f)
            verticalLineToRelative(-3.0f)
            horizontalLineTo(14.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineTo(6.99f)
            verticalLineToRelative(-3.0f)
            close()
            moveTo(21.0f, 9.0f)
            lineToRelative(-3.99f, -4.0f)
            verticalLineToRelative(3.0f)
            horizontalLineTo(10.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(7.01f)
            verticalLineToRelative(3.0f)
            lineTo(21.0f, 9.0f)
            close()
        }
    }
}
val Icons.Filled.SwapHoriz: ImageVector
    get() = _swapHoriz

private val _tune: ImageVector by lazy {
    buildMaterialVector(name = "Filled.Tune", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3.0f, 17.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(6.0f)
            verticalLineToRelative(-2.0f)
            lineTo(3.0f, 17.0f)
            close()
            moveTo(3.0f, 5.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(10.0f)
            lineTo(13.0f, 5.0f)
            lineTo(3.0f, 5.0f)
            close()
            moveTo(13.0f, 21.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineToRelative(8.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineToRelative(-8.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineToRelative(6.0f)
            horizontalLineToRelative(2.0f)
            close()
            moveTo(7.0f, 9.0f)
            verticalLineToRelative(2.0f)
            lineTo(3.0f, 11.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(4.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(2.0f)
            lineTo(9.0f, 9.0f)
            lineTo(7.0f, 9.0f)
            close()
            moveTo(21.0f, 13.0f)
            verticalLineToRelative(-2.0f)
            lineTo(11.0f, 11.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(10.0f)
            close()
            moveTo(15.0f, 9.0f)
            horizontalLineToRelative(2.0f)
            lineTo(17.0f, 7.0f)
            horizontalLineToRelative(4.0f)
            lineTo(21.0f, 5.0f)
            horizontalLineToRelative(-4.0f)
            lineTo(17.0f, 3.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineToRelative(6.0f)
            close()
        }
    }
}
val Icons.Filled.Tune: ImageVector
    get() = _tune

private val _verifiedUser: ImageVector by lazy {
    buildMaterialVector(name = "Filled.VerifiedUser", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.0f, 1.0f)
            lineTo(3.0f, 5.0f)
            verticalLineToRelative(6.0f)
            curveToRelative(0.0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
            curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
            lineTo(21.0f, 5.0f)
            lineToRelative(-9.0f, -4.0f)
            close()
            moveTo(10.0f, 17.0f)
            lineToRelative(-4.0f, -4.0f)
            lineToRelative(1.41f, -1.41f)
            lineTo(10.0f, 14.17f)
            lineToRelative(6.59f, -6.59f)
            lineTo(18.0f, 9.0f)
            lineToRelative(-8.0f, 8.0f)
            close()
        }
    }
}
val Icons.Filled.VerifiedUser: ImageVector
    get() = _verifiedUser

private val _bookmarkBorderOutlined: ImageVector by lazy {
    buildMaterialVector(name = "Outlined.BookmarkBorder", autoMirror = false) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17.0f, 3.0f)
            lineTo(7.0f, 3.0f)
            curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
            verticalLineToRelative(16.0f)
            lineToRelative(7.0f, -3.0f)
            lineToRelative(7.0f, 3.0f)
            lineTo(19.0f, 5.0f)
            curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
            close()
            moveTo(17.0f, 18.0f)
            lineToRelative(-5.0f, -2.18f)
            lineTo(7.0f, 18.0f)
            lineTo(7.0f, 5.0f)
            horizontalLineToRelative(10.0f)
            verticalLineToRelative(13.0f)
            close()
        }
    }
}
val Icons.Outlined.BookmarkBorder: ImageVector
    get() = _bookmarkBorderOutlined
