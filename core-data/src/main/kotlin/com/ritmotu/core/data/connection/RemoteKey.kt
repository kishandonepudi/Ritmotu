package com.ritmotu.core.data.connection

/** The remote keys of spec F5, exactly. Each protocol module maps them to its own key codes. */
enum class RemoteKey {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    OK,
    BACK,
    HOME,
    MENU,
    VOL_UP,
    VOL_DOWN,
    MUTE,
    POWER,
    PLAY_PAUSE,
    REWIND,
    FAST_FORWARD,

    /** Opens the TV's assistant and search screen. */
    ASSISTANT
}
