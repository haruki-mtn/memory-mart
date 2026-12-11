package jp.ac.memorymart.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.ui.components.illustration.IllustrationStyle
import jp.ac.memorymart.ui.components.illustration.OrangeCrownTop

/**
 * 棚カードの寸法。微調整はここだけを変える。
 *
 * 表示窓は、王冠の上と棚の板の下に同じ余白 [viewportMargin] を取る。
 * 商品の底は y=0.90、棚の板は y=0.985 なので、下端は枠の 1.0 を少し超える。
 * 超えた分は、クロップ前の枠の下にあった余白で、棚の板が切れない。
 */
object ShelfCardStyle {
    const val contentPaddingHorizontal = 12
    const val contentPaddingVertical = 10
    const val contentGap = 6
    const val titleLines = 2

    /** 瓶の上端から窓の上端まで、棚の板から窓の下端まで。0.05〜0.08。 */
    const val viewportMargin = 0.06f

    val viewportTop: Float = OrangeCrownTop - viewportMargin
    val viewportBottom: Float = IllustrationStyle.shelfBoardY + viewportMargin

    /**
     * 棚カードの中だけ、小包を足元（x=0.5, y=0.90）基準で縮める。
     * 0.92 だと上端が y≈0.24 になり、窓の上端（0.14）から約 0.10 空く。
     * 瓶の余白 0.06 より少し広く、王冠より窮屈に見えない。
     */
    const val deliveryScale = 0.92f
    val deliveryPivotX: Float = 0.5f
    val deliveryPivotY: Float = IllustrationStyle.productFootY
}

/** 商品名2行・価格・記録番号が収まる固定の高さ。全カードで共通。 */
@Composable
fun shelfCardTextBlockHeight(): Dp {
    val title = MaterialTheme.typography.titleMedium.lineHeight
    val price = MaterialTheme.typography.bodyMedium.lineHeight
    val record = MaterialTheme.typography.labelSmall.lineHeight
    return with(LocalDensity.current) {
        val gap = ShelfCardStyle.contentGap.dp.toPx()
        val px = title.toPx() * ShelfCardStyle.titleLines + gap + price.toPx() + gap + record.toPx()
        px.toDp()
    }
}
