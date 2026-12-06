package om.masjidtimes

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator

/** Plays res/raw/adhan.(mp3|ogg) for the adhan if you add that file (licensed recording of your choice);
 *  otherwise falls back to plain alert tones. Nothing is downloaded. */
class SoundPlayer(private val ctx: Context) {
    enum class Event { PRE, ADHAN, IQAMA }
    private var tone: ToneGenerator? = null
    private var mp: MediaPlayer? = null

    fun play(e: Event) {
        try {
            if (e == Event.ADHAN) {
                val id = ctx.resources.getIdentifier("adhan", "raw", ctx.packageName)
                if (id != 0) {
                    mp?.release()
                    mp = MediaPlayer.create(ctx, id)?.also { p -> p.setOnCompletionListener { it.release(); if (mp === it) mp = null }; p.start() }
                    return
                }
            }
            val tg = tone ?: ToneGenerator(AudioManager.STREAM_ALARM, 100).also { tone = it }
            when (e) {
                Event.PRE -> tg.startTone(ToneGenerator.TONE_PROP_BEEP, 500)
                Event.ADHAN -> tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 3000)
                Event.IQAMA -> tg.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 2000)
            }
        } catch (_: Throwable) { /* never crash the display because of audio */ }
    }

    fun release() { tone?.release(); mp?.release(); tone = null; mp = null }
}
