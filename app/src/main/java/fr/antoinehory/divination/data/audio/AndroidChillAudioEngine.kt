package fr.antoinehory.divination.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.audio.ChillAudioPlayer
import fr.antoinehory.divination.domain.audio.ChillPcmSynthesizer
import fr.antoinehory.divination.domain.audio.ChillSoundCue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Native procedural PCM audio engine backed by [AudioTrack] (Lot R2.1).
 * Pre-computes all buffers on [AppDispatchers.default], checks [AudioManager.getRingerMode]
 * to respect silent/vibrate profiles, and releases tracks automatically and on lifecycle stop.
 */
@Singleton
class AndroidChillAudioEngine @Inject constructor(
    @param:ApplicationContext private val context: Context,
    dispatchers: AppDispatchers
) : ChillAudioPlayer, DefaultLifecycleObserver {

    private val audioScope = CoroutineScope(SupervisorJob() + dispatchers.default)
    private val pcmCache = ConcurrentHashMap<ChillSoundCue, ShortArray>()
    private val activeTracksLock = Any()
    private val activeTracks = mutableListOf<AudioTrack>()
    private val audioManager: AudioManager? by lazy {
        context.getSystemService(AudioManager::class.java)
    }

    @Volatile
    private var isPrewarmed = false

    private val audioAttributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }

    private val audioFormat: AudioFormat by lazy {
        AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(ChillPcmSynthesizer.SAMPLE_RATE_HZ)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
    }

    override fun prewarm() {
        if (isPrewarmed) return
        isPrewarmed = true
        audioScope.launch {
            ChillSoundCue.entries.forEach { cue ->
                pcmCache.computeIfAbsent(cue) { ChillPcmSynthesizer.synthesize(cue) }
            }
        }
    }

    override fun play(cue: ChillSoundCue) {
        if (!canPlayUnderSystemPolicy()) return
        audioScope.launch {
            val pcm = pcmCache.computeIfAbsent(cue) { ChillPcmSynthesizer.synthesize(cue) }
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(audioAttributes)
                    .setAudioFormat(audioFormat)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * Short.SIZE_BYTES)
                    .build()
            }.getOrNull() ?: return@launch

            val started = runCatching {
                // In MODE_STATIC, a newly built track starts in STATE_NO_STATIC_DATA until write() loads PCM data.
                if (track.state == AudioTrack.STATE_UNINITIALIZED) {
                    return@runCatching false
                }
                val written = track.write(pcm, 0, pcm.size)
                if (written <= 0 || track.state != AudioTrack.STATE_INITIALIZED) {
                    return@runCatching false
                }
                registerActiveTrack(track)
                track.play()
                true
            }.getOrDefault(false)

            if (!started) {
                synchronized(activeTracksLock) {
                    activeTracks.remove(track)
                }
                releaseTrackInternal(track)
                return@launch
            }

            val durationMs = (pcm.size * 1000L) / ChillPcmSynthesizer.SAMPLE_RATE_HZ
            delay(durationMs + 250L)
            releaseTrackSafely(track)
        }
    }

    override fun stopAll() {
        val snapshot: List<AudioTrack>
        synchronized(activeTracksLock) {
            snapshot = activeTracks.toList()
            activeTracks.clear()
        }
        if (snapshot.isEmpty()) return
        audioScope.launch {
            snapshot.forEach { releaseTrackInternal(it) }
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        stopAll()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        stopAll()
    }

    private fun canPlayUnderSystemPolicy(): Boolean {
        val manager = audioManager ?: return true
        return manager.ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    private fun registerActiveTrack(track: AudioTrack) {
        var evicted: AudioTrack? = null
        synchronized(activeTracksLock) {
            if (activeTracks.size >= MAX_CONCURRENT_TRACKS) {
                evicted = activeTracks.removeAt(0)
            }
            activeTracks.add(track)
        }
        evicted?.let(::releaseTrackInternal)
    }

    private fun releaseTrackSafely(track: AudioTrack) {
        val removed = synchronized(activeTracksLock) { activeTracks.remove(track) }
        if (removed) {
            releaseTrackInternal(track)
        }
    }

    private fun releaseTrackInternal(track: AudioTrack) {
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
            track.release()
        }
    }

    private companion object {
        const val MAX_CONCURRENT_TRACKS = 3
    }
}
