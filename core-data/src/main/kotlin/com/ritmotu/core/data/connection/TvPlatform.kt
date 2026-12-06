package com.ritmotu.core.data.connection

/** The TV family, which selects the protocol (Hilt multibinding key in `app`, ADR-0001). */
enum class TvPlatform {
    /** Android TV / Google TV, controlled over ATV Remote v2. */
    ANDROID_TV,

    /** Fire TV (Fire OS), controlled over ADB-over-TCP. */
    FIRE_TV
}
