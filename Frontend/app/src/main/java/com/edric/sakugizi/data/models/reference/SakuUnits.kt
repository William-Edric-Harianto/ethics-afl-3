package com.edric.sakugizi.data.models.reference

object SakuUnits {
    const val GRAM = "gram"
    const val MILITER = "militer"
    val ALL: List<String> = listOf(GRAM, MILITER)

    fun fromShortLabel(shortLabel: String): String =
        if (shortLabel.equals("ml", ignoreCase = true) || shortLabel.equals(MILITER, ignoreCase = true)) {
            MILITER
        } else {
            GRAM
        }
}
