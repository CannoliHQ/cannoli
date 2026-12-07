package dev.cannoli.scorza.launcher

import android.view.KeyEvent
import android.view.MotionEvent
import dev.cannoli.igm.IgmInputMapping
import dev.cannoli.scorza.input.DeviceMapping
import dev.cannoli.scorza.input.HatDirection
import dev.cannoli.scorza.input.InputBinding

fun DeviceMapping?.toIgmInputMapping(): IgmInputMapping? {
    val mapping = this ?: return null
    val hatKeycodes = mapping.bindings.mapValues { (_, bindings) ->
        bindings.filterIsInstance<InputBinding.Hat>().mapNotNull { it.synthesizedKeycode() }
    }
    val claimedByHat = hatKeycodes.values.flatten().toSet()
    val buttonKeycodes = mapping.bindings
        .mapValues { (canonical, bindings) ->
            val keys = bindings.filterIsInstance<InputBinding.Button>()
                .map { it.keyCode }
                .filterNot { it in claimedByHat }
            (keys + hatKeycodes[canonical].orEmpty()).distinct()
        }
        .filterValues { it.isNotEmpty() }
    return IgmInputMapping(
        buttonKeycodes = buttonKeycodes,
        menuConfirm = mapping.menuConfirm,
        menuBack = mapping.menuBack,
    )
}

private fun InputBinding.Hat.synthesizedKeycode(): Int? {
    if (axis != MotionEvent.AXIS_HAT_X && axis != MotionEvent.AXIS_HAT_Y) return null
    return when (direction) {
        HatDirection.UP -> KeyEvent.KEYCODE_DPAD_UP
        HatDirection.DOWN -> KeyEvent.KEYCODE_DPAD_DOWN
        HatDirection.LEFT -> KeyEvent.KEYCODE_DPAD_LEFT
        HatDirection.RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT
    }
}