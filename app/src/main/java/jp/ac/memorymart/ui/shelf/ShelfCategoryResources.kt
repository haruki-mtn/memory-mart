package jp.ac.memorymart.ui.shelf

import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MemoryCategory

fun MemoryCategory.titleRes(): Int = when (this) {
    MemoryCategory.DRINK -> R.string.category_drink
    MemoryCategory.SNACK -> R.string.category_snack
    MemoryCategory.CAN -> R.string.category_can
    MemoryCategory.DELIVERY -> R.string.category_delivery
}

fun MemoryCategory.labelRes(): Int = when (this) {
    MemoryCategory.DRINK -> R.string.category_drink_label
    MemoryCategory.SNACK -> R.string.category_snack_label
    MemoryCategory.CAN -> R.string.category_can_label
    MemoryCategory.DELIVERY -> R.string.category_delivery_label
}

internal fun MemoryCategory.popRes(): Int = when (this) {
    MemoryCategory.DRINK -> R.string.category_drink_pop
    MemoryCategory.SNACK -> R.string.category_snack_pop
    MemoryCategory.CAN -> R.string.category_can_pop
    MemoryCategory.DELIVERY -> R.string.category_delivery_pop
}

internal fun MemoryCategory.chipRes(): Int = when (this) {
    MemoryCategory.DRINK -> R.string.chip_drink
    MemoryCategory.SNACK -> R.string.chip_snack
    MemoryCategory.CAN -> R.string.chip_can
    MemoryCategory.DELIVERY -> R.string.chip_delivery
}
