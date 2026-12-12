package dev.instrument.search

/** Which instrument layout fits a given widget width. Pure so it can be unit-tested. */
enum class WidgetLayout(val layoutRes: Int, val minWidthDp: Float, val hasBrand: Boolean) {
    COMPACT(R.layout.widget_compact, 0f, hasBrand = false),
    MEDIUM(R.layout.widget_medium, 250f, hasBrand = true),
    FULL(R.layout.widget_full, 340f, hasBrand = true);

    companion object {
        /** Widest layout whose minimum fits; unknown width (0) means "assume full". */
        fun forWidth(widthDp: Int): WidgetLayout =
            if (widthDp <= 0) FULL else entries.last { widthDp >= it.minWidthDp }
    }
}
