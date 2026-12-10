package com.sw.cyberscape

/**
 * The actions the controller responds to, shared with the view as action
 * commands.
 **/
enum class Command {
    OPEN,
    SAVE,
    SETTINGS,
    EXIT,
    CREATE,
    CREATE_CUSTOM,
    COLOR,
    COLOR_CUSTOM,
    CLEAR,
    UP,
    DOWN,
    LEFT,
    RIGHT,
    ZOOM_IN,
    ZOOM_OUT,
    ROTATE_LEFT,
    ROTATE_RIGHT,
    ANIMATE_SUN,
    GENERATE_PLAY_PAUSE,
    GENERATE_STEP,
}
