package dev.lanterngrove.play

/** A neutral gesture arms one smile. One sustained smile cannot sweep the board. */
class Round {
    var lights = 0
        private set
    var armed = false
        private set
    var progress = 0f
        private set
    private var since = -1L
    private var last = -1L
    fun stale(now: Long) = last < 0 || now - last > 1400
    fun clearSignal() { since = -1; last = -1; armed = false; progress = 0f }
    fun sample(now: Long, smile: Boolean, neutral: Boolean) {
        if (lights == 5 || now <= last) return
        if (stale(now)) clearSignal()
        last = now
        if (!(if (armed) smile else neutral)) { since = -1; progress = 0f; return }
        if (since < 0) since = now
        progress = ((now - since) / (if (armed) 620f else 360f)).coerceIn(0f,1f)
        if (progress >= 1f) {
            if (armed) lights++
            armed = !armed
            since = -1
            progress = 0f
        }
    }
}
