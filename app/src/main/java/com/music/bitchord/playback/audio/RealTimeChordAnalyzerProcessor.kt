package com.music.bitchord.playback.audio

import com.music.bitchord.ui.SpotifyModState
import com.music.bitchord.ui.TimedChordEntry
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Enhanced Local Real-Time Audio Chord Detector (read-only DSP tap, bit-exact audio pass-through).
 *
 * Based on Adam Stark's Chromagram & Chord Recognition (ICMC 2009) with musical improvements:
 * - Zero overhead bypass when [SpotifyModState.chordsEnabled] is false (0% CPU)
 * - Log-compressed 3-harmonic HPCP (C2..B5) so vocal peaks never overpower guitar/piano harmony
 * - Real-time Key Tracker boosting diatonic chords in the active key for rock-solid accuracy
 * - Adaptive Markov + diatonic Next-Chord Predictor powering the 3-Row Bold Carousel (Prev / Now / Next)
 */
class RealTimeChordAnalyzerProcessor : FloatAudioProcessor {

    private var sampleRate = 48000
    private var channels = 2

    private var dsAcc = 0f
    private var dsCount = 0
    private val ring = FloatArray(FFT_SIZE)
    private var ringWrite = 0
    private var hopCounter = 0

    private val workBuf = FloatArray(FFT_SIZE)
    private val analyzing = AtomicBoolean(false)

    private val fftRe = FloatArray(FFT_SIZE)
    private val fftIm = FloatArray(FFT_SIZE)
    private val window = FloatArray(FFT_SIZE) { i ->
        (0.54 - 0.46 * cos(2.0 * PI * i / (FFT_SIZE - 1))).toFloat()
    }
    private val smoothedChroma = FloatArray(12)
    private val smoothedBass = FloatArray(12)
    private val longTermChroma = FloatArray(12)

    private var estimatedKeyRoot = -1
    private var candidateChord = ""
    private var candidateRoot = -1
    private var candidateMinor = false
    private var candidateHits = 0
    private var publishedChord = ""
    private val history = ArrayDeque<String>(6)
    // Song-local learned chord transitions (Markov) for accurate Next-Chord prediction
    private val transitionMap = HashMap<String, MutableMap<String, Int>>()

    private val worker = Executors.newSingleThreadExecutor { r ->
        Thread(r, "BitChord-LocalChords").apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY + 1
        }
    }

    override fun configure(sampleRate: Int, channelCount: Int) {
        this.sampleRate = sampleRate.coerceAtLeast(8000)
        this.channels = channelCount.coerceAtLeast(1)
        resetInternal()
    }

    override fun process(block: AudioBlock) {
        if (!SpotifyModState.chordsEnabled.value) return
        val frames = block.frameCount
        if (frames <= 0) return

        val ch = block.channelCount.coerceAtLeast(1)
        val data = block.samples
        val invCh = 1f / ch.toFloat()

        var idx = 0
        for (f in 0 until frames) {
            var mono = 0f
            for (c in 0 until ch) {
                mono += data[idx + c]
            }
            idx += ch
            mono *= invCh

            dsAcc += mono
            dsCount++
            if (dsCount == DOWNSAMPLE) {
                ring[ringWrite] = dsAcc * INV_DOWNSAMPLE
                ringWrite = (ringWrite + 1) and FFT_MASK
                dsAcc = 0f
                dsCount = 0
                hopCounter++
                if (hopCounter >= HOP_SIZE) {
                    hopCounter = 0
                    if (analyzing.compareAndSet(false, true)) {
                        val start = ringWrite
                        val firstLen = FFT_SIZE - start
                        System.arraycopy(ring, start, workBuf, 0, firstLen)
                        if (start > 0) {
                            System.arraycopy(ring, 0, workBuf, firstLen, start)
                        }
                        val dsRate = sampleRate.toFloat() / DOWNSAMPLE
                        worker.execute {
                            try {
                                analyzeFrame(dsRate)
                            } finally {
                                analyzing.set(false)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun analyzeFrame(dsRate: Float) {
        var energy = 0.0
        for (i in 0 until FFT_SIZE) {
            val s = workBuf[i]
            energy += s * s
            fftRe[i] = s * window[i]
            fftIm[i] = 0f
        }
        val rms = sqrt(energy / FFT_SIZE)
        if (rms < 0.004) return

        fftRadix2(fftRe, fftIm)

        val chroma = FloatArray(12)
        val bass = FloatArray(12)
        val binHz = dsRate / FFT_SIZE
        val maxBin = (FFT_SIZE / 2) - 2

        // Log-compressed 3-harmonic HPCP (C2..B5) so vocal spikes don't drown out guitar/piano chords
        for (pc in 0 until 12) {
            var sum = 0f
            var bassSum = 0f
            for (oct in 2..5) {
                val midi = (oct + 1) * 12 + pc
                val freq = 440.0 * 2.0.pow((midi - 69) / 12.0)
                val octWeight = when (oct) {
                    2 -> 1.05f
                    3 -> 1.20f
                    4 -> 0.95f
                    else -> 0.65f
                }
                // Auvalys 5.0.0 Params: harmonics=6, harmonicDecay=0.6
                for (h in 1..6) {
                    val f = freq * h
                    val centerBin = (f / binHz).roundToInt()
                    if (centerBin < 2 || centerBin >= maxBin) continue
                    var peak = 0f
                    for (d in -1..1) {
                        val b = centerBin + d
                        val re = fftRe[b]
                        val im = fftIm[b]
                        val mag = sqrt(re * re + im * im)
                        if (mag > peak) peak = mag
                    }
                    val logMag = ln(1.0 + 10.0 * peak).toFloat()
                    val hw = 0.6.pow(h - 1).toFloat()
                    sum += logMag * octWeight * hw
                    if (oct <= 3 && h == 1 && freq <= 250.0) bassSum += logMag
                }
            }
            chroma[pc] = sum
            bass[pc] = bassSum
        }

        var maxC = 1e-6f
        var maxB = 1e-6f
        for (i in 0 until 12) {
            if (chroma[i] > maxC) maxC = chroma[i]
            if (bass[i] > maxB) maxB = bass[i]
        }

        val sens = SpotifyModState.chordSensitivity.value
        val alpha = when (sens) {
            "FAST" -> 0.58f
            "STABLE" -> 0.34f
            else -> 0.46f
        }
        val requiredHits = when (sens) {
            "FAST" -> 1
            "STABLE" -> 3
            else -> 2
        }

        for (i in 0 until 12) {
            val nc = chroma[i] / maxC
            val nb = bass[i] / maxB
            smoothedChroma[i] = smoothedChroma[i] * (1f - alpha) + nc * alpha
            smoothedBass[i] = smoothedBass[i] * (1f - alpha) + nb * alpha
            longTermChroma[i] = longTermChroma[i] * 0.96f + nc * 0.04f
        }

        // Update real-time Key estimate (major scale profile)
        var bestKey = -1
        var bestKeyScore = Float.NEGATIVE_INFINITY
        for (k in 0 until 12) {
            var ks = 0f
            for (iv in MAJOR_SCALE) ks += longTermChroma[(k + iv) % 12]
            if (ks > bestKeyScore) {
                bestKeyScore = ks
                bestKey = k
            }
        }
        if (bestKey >= 0 && bestKeyScore > 1.8f) {
            estimatedKeyRoot = bestKey
            val keyLabel = NOTE_NAMES[bestKey]
            if (SpotifyModState.liveDetectedKey.value != keyLabel) {
                SpotifyModState.liveDetectedKey.value = keyLabel
            }
        }

        // Template matching across 60 chords with Bass Root & Diatonic Key priority
        var bestChord = ""
        var bestRoot = 0
        var bestMinor = false
        var bestScore = Float.NEGATIVE_INFINITY
        var secondScore = Float.NEGATIVE_INFINITY

        for (root in 0 until 12) {
            // Auvalys 5.0.0 Params: bassWeight=0.22, rootWeight=1.5, seventhBias=-0.03, stay=0.82
            val bassBoost = smoothedBass[root] * 0.22f
            for (tIdx in TEMPLATES.indices) {
                val tpl = TEMPLATES[tIdx]
                var match = 0f
                var penalty = 0f
                for (iv in 0 until 12) {
                    val v = smoothedChroma[(root + iv) % 12]
                    val w = if (iv == 0 && tpl.weights[iv] > 0f) tpl.weights[iv] * 1.15f else tpl.weights[iv]
                    if (w > 0f) match += v * w else penalty += v * 0.44f
                }
                val chordName = NOTE_NAMES[root] + tpl.suffix
                val stayBonus = if (chordName == publishedChord) 0.045f else 0f
                val seventhAdj = if (tpl.suffix.contains("7")) -0.03f else 0f
                val diatonicBoost = if (estimatedKeyRoot >= 0 && isDiatonicChord(root, tpl.isMinor, estimatedKeyRoot)) 0.085f else 0f
                val score = (match / tpl.norm) - (penalty / (12f - tpl.noteCount)) + bassBoost + diatonicBoost + stayBonus + seventhAdj - tpl.complexityPenalty
                if (score > bestScore) {
                    secondScore = bestScore
                    bestScore = score
                    bestChord = NOTE_NAMES[root] + tpl.suffix
                    bestRoot = root
                    bestMinor = tpl.isMinor
                } else if (score > secondScore) {
                    secondScore = score
                }
            }
        }

        if (bestChord.isBlank() || bestScore < 0.18f || (bestScore - secondScore) < 0.012f) {
            return
        }

        if (bestChord == candidateChord) {
            candidateHits++
        } else {
            candidateChord = bestChord
            candidateRoot = bestRoot
            candidateMinor = bestMinor
            candidateHits = 1
        }

        if (candidateHits >= requiredHits && candidateChord != publishedChord) {
            val prev = publishedChord
            if (prev.isNotBlank()) {
                val nextCounts = transitionMap.getOrPut(prev) { HashMap() }
                nextCounts[candidateChord] = (nextCounts[candidateChord] ?: 0) + 1
            }
            publishedChord = candidateChord
            SpotifyModState.livePrevChord.value = prev
            SpotifyModState.liveDetectedChord.value = publishedChord
            SpotifyModState.liveNextChord.value = predictNextChord(publishedChord, candidateRoot, candidateMinor)
            if (history.lastOrNull() != publishedChord) {
                if (history.size >= 4) history.removeFirst()
                history.addLast(publishedChord)
                SpotifyModState.liveChordHistory.value = history.toList()
            }
            // Record timed ChordSegment (Auvalys ChordSegment(startMs, endMs, chord)) for inline-over-lyrics alignment
            val posMs = SpotifyModState.livePlaybackPositionMs.value
            if (posMs >= 0L) {
                val currentList = SpotifyModState.liveChordTimeline.value.toMutableList()
                if (currentList.isNotEmpty()) {
                    val last = currentList.last()
                    if (posMs < last.startMs - 4000L) {
                        // Track restarted or seeked far backward -> keep clean timeline
                        currentList.removeAll { it.startMs > posMs }
                    } else if (last.endMs <= last.startMs) {
                        currentList[currentList.lastIndex] = last.copy(endMs = posMs.coerceAtLeast(last.startMs + 250L))
                    }
                }
                if (currentList.size >= 400) currentList.removeAt(0)
                if (currentList.lastOrNull()?.chord != publishedChord) {
                    currentList.add(TimedChordEntry(startMs = posMs, endMs = posMs + 2500L, chord = publishedChord))
                    SpotifyModState.liveChordTimeline.value = currentList
                }
            }
        }
    }

    private fun isDiatonicChord(root: Int, isMinor: Boolean, keyRoot: Int): Boolean {
        val deg = (root - keyRoot + 12) % 12
        return if (!isMinor) {
            deg == 0 || deg == 5 || deg == 7 // I, IV, V
        } else {
            deg == 2 || deg == 4 || deg == 9 // ii, iii, vi
        }
    }

    private fun predictNextChord(current: String, root: Int, isMinor: Boolean): String {
        // 1. Prefer learned transition from earlier verses/chorus of THIS exact song!
        val learned = transitionMap[current]?.maxByOrNull { it.value }?.key
        if (!learned.isNullOrBlank() && learned != current) return learned

        // 2. Otherwise predict natural pop/rock diatonic resolution in the detected key
        val k = if (estimatedKeyRoot >= 0) estimatedKeyRoot else root
        val deg = (root - k + 12) % 12
        return when {
            !isMinor && deg == 0 -> NOTE_NAMES[(k + 7) % 12]            // I -> V
            !isMinor && deg == 7 -> NOTE_NAMES[(k + 9) % 12] + "m"      // V -> vi
            isMinor && deg == 9 -> NOTE_NAMES[(k + 5) % 12]             // vi -> IV
            !isMinor && deg == 5 -> NOTE_NAMES[k]                       // IV -> I
            isMinor && deg == 2 -> NOTE_NAMES[(k + 7) % 12]             // ii -> V
            isMinor && deg == 4 -> NOTE_NAMES[(k + 9) % 12] + "m"       // iii -> vi
            else -> NOTE_NAMES[(root + 7) % 12]
        }
    }

    @Suppress("DEPRECATION")
    override fun flush() {
        resetInternal()
    }

    override fun reset() {
        resetInternal()
    }

    private fun resetInternal() {
        dsAcc = 0f
        dsCount = 0
        ringWrite = 0
        hopCounter = 0
        ring.fill(0f)
        smoothedChroma.fill(0f)
        smoothedBass.fill(0f)
        longTermChroma.fill(0f)
        estimatedKeyRoot = -1
        candidateChord = ""
        candidateHits = 0
        publishedChord = ""
        history.clear()
        transitionMap.clear()
        if (SpotifyModState.liveDetectedChord.value.isNotEmpty()) {
            SpotifyModState.livePrevChord.value = ""
            SpotifyModState.liveDetectedChord.value = ""
            SpotifyModState.liveNextChord.value = ""
            SpotifyModState.liveDetectedKey.value = ""
            SpotifyModState.liveChordHistory.value = emptyList()
        SpotifyModState.liveChordTimeline.value = emptyList()
        }
    }

    private fun fftRadix2(re: FloatArray, im: FloatArray) {
        val n = re.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while ((j and bit) != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = re[i]; re[i] = re[j]; re[j] = tr
                val ti = im[i]; im[i] = im[j]; im[j] = ti
            }
        }
        var len = 2
        while (len <= n) {
            val half = len shr 1
            val ang = -2.0 * PI / len
            val wLenRe = cos(ang).toFloat()
            val wLenIm = sin(ang).toFloat()
            var i = 0
            while (i < n) {
                var wRe = 1f
                var wIm = 0f
                for (k in 0 until half) {
                    val uRe = re[i + k]
                    val uIm = im[i + k]
                    val vRe = re[i + k + half] * wRe - im[i + k + half] * wIm
                    val vIm = re[i + k + half] * wIm + im[i + k + half] * wRe
                    re[i + k] = uRe + vRe
                    im[i + k] = uIm + vIm
                    re[i + k + half] = uRe - vRe
                    im[i + k + half] = uIm - vIm
                    val nextWRe = wRe * wLenRe - wIm * wLenIm
                    wIm = wRe * wLenIm + wIm * wLenRe
                    wRe = nextWRe
                }
                i += len
            }
            len = len shl 1
        }
    }

    private data class ChordTemplate(
        val suffix: String,
        val isMinor: Boolean,
        val weights: FloatArray,
        val norm: Float,
        val noteCount: Float,
        val complexityPenalty: Float,
    )

    companion object {
        private const val DOWNSAMPLE = 4
        private const val INV_DOWNSAMPLE = 1f / DOWNSAMPLE
        private const val FFT_SIZE = 4096
        private const val FFT_MASK = FFT_SIZE - 1
        private const val HOP_SIZE = 1536

        private val MAJOR_SCALE = intArrayOf(0, 2, 4, 5, 7, 9, 11)
        private val NOTE_NAMES = arrayOf(
            "C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B",
        )

        private fun makeTemplate(suffix: String, isMinor: Boolean, intervals: Map<Int, Float>, penalty: Float): ChordTemplate {
            val w = FloatArray(12)
            var sum = 0f
            for ((iv, weight) in intervals) {
                w[iv % 12] = weight
                sum += weight
            }
            return ChordTemplate(suffix, isMinor, w, sum, intervals.size.toFloat(), penalty)
        }

        private val TEMPLATES = arrayOf(
            makeTemplate("", false, mapOf(0 to 1.0f, 4 to 0.88f, 7 to 0.90f), 0.00f),
            makeTemplate("m", true, mapOf(0 to 1.0f, 3 to 0.88f, 7 to 0.90f), 0.00f),
            makeTemplate("7", false, mapOf(0 to 1.0f, 4 to 0.82f, 7 to 0.80f, 10 to 0.76f), 0.055f),
            makeTemplate("maj7", false, mapOf(0 to 1.0f, 4 to 0.82f, 7 to 0.80f, 11 to 0.76f), 0.060f),
            makeTemplate("m7", true, mapOf(0 to 1.0f, 3 to 0.82f, 7 to 0.80f, 10 to 0.76f), 0.055f),
        )
    }
}
