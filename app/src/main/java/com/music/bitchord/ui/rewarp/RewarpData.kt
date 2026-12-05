// what the yearly story shows past the usual stats: your top albums, the artist that stayed on top for months, your genres and the pictures behind each page

package com.music.bitchord.ui.rewarp

import android.content.Context
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Immutable
internal class RewarpAlbum(val title: String, val artist: String?, val coverUrl: String, val plays: Int, val firstPlay: LocalDate?)

// one artist on top of every month from [firstMonth] to [lastMonth] (1..12)
@Immutable
internal class RewarpStreak(val name: String, val thumbnailUrl: String?, val firstMonth: Int, val lastMonth: Int) {
    val months: Int get() = lastMonth - firstMonth + 1
}

@Immutable
internal class RewarpExtras(val topAlbum: RewarpAlbum?, val topAlbums: List<RewarpAlbum>, val albumCovers: List<String>, val streak: RewarpStreak?)

@Immutable
internal class RewarpGenres(val shares: List<GenreShare>, val covers: List<String>)

// the pictures behind a page, one after another: each slides in from the right, drifts left and fades into the next
@Immutable
internal class PhotoTrack(
    val urls: List<String>,
    val enterAt: Float,
    val leaveAt: Float,
    val hold: Float,
    // keep going round the list until the page leaves, or stop on the last picture
    val loop: Boolean,
)

// a month only counts as someone's when they got at least this much of it
private const val StreakMonthMinMs = 20 * 60_000L

// a year only gets its story once it had this many different songs and artists
internal const val RewrapMinSongs = 15
internal const val RewrapMinArtists = 7

internal data class RewarpBundle(
    val stats: ListeningStats,
    val extras: RewarpExtras,
    val genres: RewarpGenres?,
) {
    val year: Int get() = stats.range.year
    val heroArtist: RecapArtist? get() = stats.topArtists.firstOrNull()
    val heroSong: RecapSong? get() = stats.topSongs.firstOrNull()
    val totalMinutes: Long get() = (stats.totalMs / 60_000L).coerceAtLeast(1L)

    // the covers that stream behind the year rows and fill the song decks
    val songCovers: List<String> = stats.topSongs.mapNotNull { it.thumbnailUrl }.filter { it.isNotBlank() }.distinct()
    val yearCovers: List<String> = (songCovers + stats.topArtists.mapNotNull { it.thumbnailUrl })
        .filter { it.isNotBlank() }
        .distinct()
        .take(10)

    // the album cascade, padded with song covers when the year had few albums
    val cascadeCovers: List<String> = (extras.albumCovers + songCovers).distinct().take(12)

    // the artists that float up past "again and again", the winner kept for its own reveal
    val bubbleArtists: List<String> = (stats.topArtists.drop(1).mapNotNull { it.thumbnailUrl } + songCovers)
        .filter { it.isNotBlank() }
        .distinct()
        .take(13)
        .ifEmpty { listOfNotNull(heroArtist?.thumbnailUrl) }

    val listArtists: List<RecapArtist> = stats.topArtists.take(5)

    // where the streak's artist sits in the top artists list, so its circle can grow out of that row
    val streakListIndex: Int = extras.streak?.let { streak ->
        listArtists.indexOfFirst { it.name.trim().lowercase() == streak.name.trim().lowercase() }
    } ?: -1

    // the biggest day as the concept writes it, "sep 12", or the busiest month when days weren't kept
    val biggestDayLabel: String
        get() {
            val day = stats.habits?.biggestDay
            if (day != null) return day.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())).lowercase(Locale.getDefault())
            val peak = stats.bucketMs.indices.maxByOrNull { stats.bucketMs[it] } ?: 0
            return Month.of(peak + 1).getDisplayName(TextStyle.SHORT, Locale.getDefault()).lowercase(Locale.getDefault())
        }

    val chapters: List<RewarpChapter> = buildList {
        add(RewarpChapter.INTRO)
        add(RewarpChapter.SMALL_PART)
        add(RewarpChapter.MINUTES)
        if (heroArtist != null) {
            add(RewarpChapter.ARTIST)
            if (stats.topArtists.size >= 2) add(RewarpChapter.ARTIST_LIST)
            if (extras.streak != null) add(RewarpChapter.STREAK)
        }
        if (heroSong != null) {
            add(RewarpChapter.SONGS)
            add(RewarpChapter.TOP_SONG)
        }
        if (extras.topAlbum != null) {
            add(RewarpChapter.ALBUM_INTRO)
            add(RewarpChapter.TOP_ALBUM)
        }
        if (genres != null) add(RewarpChapter.GENRE)
        add(RewarpChapter.OUTRO)
    }

    // what runs behind each highlight page; the story opens and closes on your top songs going by
    fun photoTrack(chapter: RewarpChapter): PhotoTrack? {
        fun track(urls: List<String?>, enterAt: Float, leaveAt: Float, hold: Float, loop: Boolean): PhotoTrack? {
            val clean = urls.filterNotNull().filter { it.isNotBlank() }.distinct()
            return if (clean.isEmpty()) null else PhotoTrack(clean, enterAt, leaveAt, hold, loop)
        }
        val topSongCovers = songCovers.take(6)
        return when (chapter) {
            RewarpChapter.INTRO -> track(topSongCovers, 0f, 4.9f, 1.6f, loop = true)
            RewarpChapter.MINUTES -> track(stats.topArtists.drop(1).take(5).map { it.thumbnailUrl } + songCovers.drop(1).take(3), 0f, chapter.durationSec, 2.4f, loop = true)
            RewarpChapter.ARTIST -> track(bubbleArtists.take(3) + heroArtist?.thumbnailUrl, 0f, chapter.durationSec, 1.6f, loop = false)
            RewarpChapter.STREAK -> track(listOf(extras.streak?.thumbnailUrl ?: heroArtist?.thumbnailUrl), 0.2f, chapter.durationSec, 10f, loop = false)
            RewarpChapter.TOP_SONG -> track(listOf(heroSong?.thumbnailUrl), 0.2f, chapter.durationSec, 10f, loop = false)
            RewarpChapter.TOP_ALBUM -> track(listOf(extras.topAlbum?.coverUrl), 0.3f, chapter.durationSec, 10f, loop = false)
            RewarpChapter.OUTRO -> track(topSongCovers, 0.2f, Float.POSITIVE_INFINITY, 1.8f, loop = true)
            else -> null
        }
    }

    fun photoUrls(): List<String> = chapters.flatMap { photoTrack(it)?.urls.orEmpty() }.distinct()

    // your top artist's favourite song through the artist pages, your top song from the songs on
    fun snippetFor(chapter: RewarpChapter): String? = when (chapter) {
        RewarpChapter.ARTIST, RewarpChapter.ARTIST_LIST, RewarpChapter.STREAK -> heroArtist?.topSong?.id ?: heroSong?.id
        RewarpChapter.SONGS, RewarpChapter.TOP_SONG, RewarpChapter.ALBUM_INTRO, RewarpChapter.TOP_ALBUM,
        RewarpChapter.GENRE, RewarpChapter.OUTRO -> heroSong?.id
        else -> null
    }

    // every picture the pages show, warmed before they're needed
    fun allPictureUrls(): List<String> =
        (yearCovers + bubbleArtists + listArtists.mapNotNull { it.thumbnailUrl } + songCovers.take(10) + cascadeCovers +
            listOfNotNull(extras.topAlbum?.coverUrl, extras.streak?.thumbnailUrl) + genres?.covers.orEmpty())
            .filter { it.isNotBlank() }
            .distinct()
}
