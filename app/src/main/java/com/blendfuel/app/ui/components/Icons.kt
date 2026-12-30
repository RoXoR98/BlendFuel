package com.blendfuel.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Single outline icon family on a 24 dp grid:
 * 1.5 dp stroke width, rounded caps & joins, inheriting text color via Icon tint.
 * Zero emojis anywhere in the application.
 */
object OutlineIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }

    private fun ImageVector.Builder.strokePath(block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    val Menu: ImageVector by lazy {
        icon("Menu") {
            strokePath {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(20f, 12f)
                moveTo(4f, 17f); lineTo(14f, 17f)
            }
        }
    }

    val Droplet: ImageVector by lazy {
        icon("Droplet") {
            strokePath {
                moveTo(12f, 3f)
                curveTo(12f, 3f, 6f, 10f, 6f, 14.5f)
                curveTo(6f, 17.8f, 8.7f, 20.5f, 12f, 20.5f)
                curveTo(15.3f, 20.5f, 18f, 17.8f, 18f, 14.5f)
                curveTo(18f, 10f, 12f, 3f, 12f, 3f)
                close()
            }
        }
    }

    val History: ImageVector by lazy {
        icon("History") {
            strokePath {
                moveTo(4f, 12f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 6.3f, 17.7f)
                moveTo(4f, 7f); lineTo(4f, 12f); lineTo(9f, 12f)
                moveTo(12f, 8f); lineTo(12f, 12f); lineTo(15f, 14f)
            }
        }
    }

    val MapPin: ImageVector by lazy {
        icon("MapPin") {
            strokePath {
                moveTo(12f, 21f)
                curveTo(12f, 21f, 6f, 14.5f, 6f, 10f)
                arcTo(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = true, 18f, 10f)
                curveTo(18f, 14.5f, 12f, 21f, 12f, 21f)
                close()
                moveTo(14.5f, 10f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 9.5f, 10f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 14.5f, 10f)
            }
        }
    }

    val User: ImageVector by lazy {
        icon("User") {
            strokePath {
                moveTo(16f, 8f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 8f, 8f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 16f, 8f)
                moveTo(5f, 20f)
                curveTo(5f, 16.7f, 8.1f, 14f, 12f, 14f)
                curveTo(15.9f, 14f, 19f, 16.7f, 19f, 20f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        icon("ChevronDown") {
            strokePath {
                moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f)
            }
        }
    }

    val ChevronUp: ImageVector by lazy {
        icon("ChevronUp") {
            strokePath {
                moveTo(6f, 15f); lineTo(12f, 9f); lineTo(18f, 15f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        icon("Refresh") {
            strokePath {
                moveTo(20f, 11f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = false, isPositiveArc = false, 6.3f, 6.3f)
                lineTo(4f, 8.5f)
                moveTo(4f, 4f); lineTo(4f, 8.5f); lineTo(8.5f, 8.5f)
                moveTo(4f, 13f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = false, isPositiveArc = false, 17.7f, 17.7f)
                lineTo(20f, 15.5f)
                moveTo(20f, 20f); lineTo(20f, 15.5f); lineTo(15.5f, 15.5f)
            }
        }
    }

    val Check: ImageVector by lazy {
        icon("Check") {
            strokePath {
                moveTo(5f, 12.5f); lineTo(9.5f, 17f); lineTo(19f, 7.5f)
            }
        }
    }

    val CheckCircle: ImageVector by lazy {
        icon("CheckCircle") {
            strokePath {
                moveTo(20f, 12f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 4f, 12f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 20f, 12f)
                moveTo(8.5f, 12.2f); lineTo(10.8f, 14.5f); lineTo(15.5f, 9.5f)
            }
        }
    }

    val Search: ImageVector by lazy {
        icon("Search") {
            strokePath {
                moveTo(17f, 11f)
                arcTo(6f, 6f, 0f, isMoreThanHalf = true, isPositiveArc = true, 5f, 11f)
                arcTo(6f, 6f, 0f, isMoreThanHalf = true, isPositiveArc = true, 17f, 11f)
                moveTo(15.5f, 15.5f); lineTo(20f, 20f)
            }
        }
    }

    val Crosshair: ImageVector by lazy {
        icon("Crosshair") {
            strokePath {
                moveTo(18f, 12f)
                arcTo(6f, 6f, 0f, isMoreThanHalf = true, isPositiveArc = true, 6f, 12f)
                arcTo(6f, 6f, 0f, isMoreThanHalf = true, isPositiveArc = true, 18f, 12f)
                moveTo(12f, 3f); lineTo(12f, 6f)
                moveTo(12f, 18f); lineTo(12f, 21f)
                moveTo(3f, 12f); lineTo(6f, 12f)
                moveTo(18f, 12f); lineTo(21f, 12f)
            }
        }
    }

    val Navigation: ImageVector by lazy {
        icon("Navigation") {
            strokePath {
                moveTo(4f, 11f); lineTo(20f, 4f); lineTo(13f, 20f); lineTo(11f, 13f); close()
            }
        }
    }

    val Trash: ImageVector by lazy {
        icon("Trash") {
            strokePath {
                moveTo(5f, 7f); lineTo(19f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(15f, 7f)
                moveTo(7f, 7f); lineTo(8f, 19.5f); lineTo(16f, 19.5f); lineTo(17f, 7f)
                moveTo(10f, 11f); lineTo(10f, 16f)
                moveTo(14f, 11f); lineTo(14f, 16f)
            }
        }
    }

    val Gauge: ImageVector by lazy {
        icon("Gauge") {
            strokePath {
                moveTo(5f, 16f)
                arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 19f, 16f)
                moveTo(12f, 13f); lineTo(15.5f, 9.5f)
                moveTo(13.2f, 13f)
                arcTo(1.2f, 1.2f, 0f, isMoreThanHalf = true, isPositiveArc = true, 10.8f, 13f)
                arcTo(1.2f, 1.2f, 0f, isMoreThanHalf = true, isPositiveArc = true, 13.2f, 13f)
            }
        }
    }

    val Camera: ImageVector by lazy {
        icon("Camera") {
            strokePath {
                moveTo(4f, 8.5f); lineTo(7.5f, 8.5f); lineTo(9f, 6f); lineTo(15f, 6f); lineTo(16.5f, 8.5f); lineTo(20f, 8.5f)
                lineTo(20f, 19f); lineTo(4f, 19f); close()
                moveTo(15f, 13.5f)
                arcTo(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = true, 9f, 13.5f)
                arcTo(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = true, 15f, 13.5f)
            }
        }
    }

    val Info: ImageVector by lazy {
        icon("Info") {
            strokePath {
                moveTo(20f, 12f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 4f, 12f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 20f, 12f)
                moveTo(12f, 11f); lineTo(12f, 16f)
                moveTo(12f, 8f); lineTo(12f, 8.1f)
            }
        }
    }

    val Close: ImageVector by lazy {
        icon("Close") {
            strokePath {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val FuelPump: ImageVector by lazy {
        icon("FuelPump") {
            strokePath {
                moveTo(5f, 20f); lineTo(5f, 5f); lineTo(14f, 5f); lineTo(14f, 20f)
                moveTo(3.5f, 20f); lineTo(15.5f, 20f)
                moveTo(7.5f, 8.5f); lineTo(11.5f, 8.5f); lineTo(11.5f, 11.5f); lineTo(7.5f, 11.5f); close()
                moveTo(14f, 9f); lineTo(17f, 9f); lineTo(18.5f, 11f); lineTo(18.5f, 16.5f)
                curveTo(18.5f, 17.6f, 17.6f, 18.5f, 16.5f, 18.5f)
                curveTo(15.4f, 18.5f, 14f, 17.6f, 14f, 16.5f)
            }
        }
    }

    val Layers: ImageVector by lazy {
        icon("Layers") {
            strokePath {
                moveTo(12f, 4f); lineTo(20f, 8.5f); lineTo(12f, 13f); lineTo(4f, 8.5f); close()
                moveTo(4f, 12.5f); lineTo(12f, 17f); lineTo(20f, 12.5f)
                moveTo(4f, 16f); lineTo(12f, 20.5f); lineTo(20f, 16f)
            }
        }
    }
}
