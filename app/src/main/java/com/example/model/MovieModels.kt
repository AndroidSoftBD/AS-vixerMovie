package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class LanguageCategory(val label: String) {
    ALL("All"),
    BANGLA("Bangla"),
    HINDI("Hindi"),
    KOREAN("Korean"),
    AMERICAN("American"),
    CANADIAN("Canadian"),
    POLISH("Polish"),
    RUSSIAN("Russian"),
    URDU("Urdu")
}

enum class SortOption(val label: String) {
    LATEST_FIRST("Latest First"),
    TITLE_AZ("A–Z"),
    RELEASE_YEAR("Release Year")
}

data class Movie(
    val id: String,
    val title: String,
    val lang: String,
    val year: Int,
    val duration: String,
    val quality: String,
    val poster: String,
    val videoUrl: String,
    val type: String, // "video" or "embed"
    val isNew: Boolean,
    val addedAt: Long,
    val synopsis: String = "",
    val actors: String = "",
    val premiumOnly: Boolean = false,
    @DrawableRes val fallbackResId: Int = R.drawable.img_poster_drama_1796534365939
)

object MovieSeedCatalog {

    private const val STREAM_BUNNY = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    private const val STREAM_ELEPHANTS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
    private const val STREAM_BLAZES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    private const val STREAM_ESCAPES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
    private const val STREAM_FUN = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"
    private const val STREAM_JOY = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4"
    private const val STREAM_MELTDOWNS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4"
    private const val STREAM_SINTEL = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
    private const val STREAM_SUBARU = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4"
    private const val STREAM_TEARS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"

    fun fallbackDrawableForLanguage(lang: String): Int {
        return when (lang) {
            "Bangla", "Hindi", "Urdu" -> R.drawable.img_poster_drama_1796534365939
            "Korean", "American", "Russian" -> R.drawable.img_poster_scifi_1796534366062
            else -> R.drawable.img_poster_romance_1796534366354
        }
    }

    // 16 initial pre-loaded movies: 2 entries per language across all 8 specific languages
    val initialMovies: List<Movie> = listOf(
        // Bangla (2)
        Movie(
            id = "mov_bd_01",
            title = "Padma Twilight",
            lang = "Bangla",
            year = 2025,
            duration = "2h 08m",
            quality = "1080p HD • Subtitles",
            poster = "local://poster_drama",
            videoUrl = STREAM_BUNNY,
            type = "video",
            isNew = false,
            addedAt = 1764000100L,
            synopsis = "A gentle boatman along the Padma River brings his family back together through songs and resilience.",
            actors = "Chanchal Chowdhury, Jaya Ahsan",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_drama_1796534365939
        ),
        Movie(
            id = "mov_bd_02",
            title = "Dhaka Monsoon Kitchen",
            lang = "Bangla",
            year = 2024,
            duration = "1h 52m",
            quality = "1080p HD • Family",
            poster = "local://poster_romance",
            videoUrl = STREAM_SINTEL,
            type = "video",
            isNew = false,
            addedAt = 1764000200L,
            synopsis = "A mother's heirloom recipe book inspires three generations to revive their neighborhood teahouse.",
            actors = "Mosharraf Karim, Nusrat Imrose",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_romance_1796534366354
        ),
        // Hindi (2)
        Movie(
            id = "mov_hi_01",
            title = "Lanterns of Jaipur",
            lang = "Hindi",
            year = 2025,
            duration = "2h 18m",
            quality = "1080p HD • Subtitles",
            poster = "local://poster_drama",
            videoUrl = STREAM_ESCAPES,
            type = "video",
            isNew = false,
            addedAt = 1764000300L,
            synopsis = "During Diwali week, a grandmother plans a joyful cross-country reunion for her scattered grandchildren.",
            actors = "Pankaj Tripathi, Neena Gupta",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_drama_1796534365939
        ),
        Movie(
            id = "mov_hi_02",
            title = "Mumbai Horizon",
            lang = "Hindi",
            year = 2024,
            duration = "2h 04m",
            quality = "4K Ultra • Karma-1.1",
            poster = "local://poster_scifi",
            videoUrl = STREAM_TEARS,
            type = "video",
            isNew = false,
            addedAt = 1764000400L,
            synopsis = "An inspiring young astronomer builds a community planetarium above a bustling Mumbai apartment block.",
            actors = "Vikrant Massey, Vidya Balan",
            premiumOnly = true,
            fallbackResId = R.drawable.img_poster_scifi_1796534366062
        ),
        // Korean (2)
        Movie(
            id = "mov_ko_01",
            title = "Seoul Midnight Bakery",
            lang = "Korean",
            year = 2025,
            duration = "1h 56m",
            quality = "1080p HD • Subtitles",
            poster = "local://poster_romance",
            videoUrl = STREAM_JOY,
            type = "video",
            isNew = false,
            addedAt = 1764000500L,
            synopsis = "Warm bread and quiet conversations heal weary neighbors in a cozy Hanok alleyway.",
            actors = "Park Bo-gum, Kim Hye-ja",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_romance_1796534366354
        ),
        Movie(
            id = "mov_ko_02",
            title = "Busan Starlight Express",
            lang = "Korean",
            year = 2024,
            duration = "2h 12m",
            quality = "4K Ultra • Karma-1.1",
            poster = "local://poster_scifi",
            videoUrl = STREAM_BLAZES,
            type = "video",
            isNew = false,
            addedAt = 1764000600L,
            synopsis = "A futuristic coastal train connects families separated by sea in a luminous winter adventure.",
            actors = "Lee Je-hoon, Han Hyo-joo",
            premiumOnly = true,
            fallbackResId = R.drawable.img_poster_scifi_1796534366062
        ),
        // American (2)
        Movie(
            id = "mov_en_01",
            title = "Harbor of Tomorrow",
            lang = "American",
            year = 2025,
            duration = "1h 58m",
            quality = "1080p HD • Subtitles",
            poster = "local://poster_scifi",
            videoUrl = STREAM_ELEPHANTS,
            type = "video",
            isNew = false,
            addedAt = 1764000700L,
            synopsis = "An inventive coastal town rallies together to build a clean-energy lighthouse before storm season.",
            actors = "Emma Stone, John Krasinski",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_scifi_1796534366062
        ),
        Movie(
            id = "mov_en_02",
            title = "Sunday Porch Stories",
            lang = "American",
            year = 2024,
            duration = "1h 46m",
            quality = "1080p HD • Family",
            poster = "local://poster_romance",
            videoUrl = STREAM_FUN,
            type = "video",
            isNew = false,
            addedAt = 1764000800L,
            synopsis = "Heartfelt comedy-drama following three sisters renovating their mother's lakeside garden.",
            actors = "Meryl Streep, Greta Gerwig",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_romance_1796534366354
        ),
        // Canadian (2)
        Movie(
            id = "mov_ca_01",
            title = "Maple Ridge Journey",
            lang = "Canadian",
            year = 2025,
            duration = "1h 50m",
            quality = "1080p HD • Subtitles",
            poster = "local://poster_drama",
            videoUrl = STREAM_SUBARU,
            type = "video",
            isNew = false,
            addedAt = 1764000900L,
            synopsis = "A family road trip through autumn Algonquin trails turns into an unforgettable tale of forgiveness.",
            actors = "Sarah Gadon, Ryan Reynolds",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_drama_1796534365939
        ),
        Movie(
            id = "mov_ca_02",
            title = "Montreal Winter Cafe",
            lang = "Canadian",
            year = 2023,
            duration = "1h 42m",
            quality = "1080p HD • Family",
            poster = "local://poster_romance",
            videoUrl = STREAM_MELTDOWNS,
            type = "video",
            isNew = false,
            addedAt = 1764001000L,
            synopsis = "Snowbound travelers discover warmth, music, and friendship inside a historic Old Montreal bistro.",
            actors = "Sandra Oh, Jay Baruchel",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_romance_1796534366354
        ),
        // Polish (2)
        Movie(
            id = "mov_pl_01",
            title = "Krakow Clockmaker",
            lang = "Polish",
            year = 2025,
            duration = "1h 54m",
            quality = "1080p HD • Subtitles",
            poster = "local://poster_romance",
            videoUrl = STREAM_BUNNY,
            type = "video",
            isNew = false,
            addedAt = 1764001100L,
            synopsis = "A master clockmaker passes down secret melodies hidden inside Krakow's oldest square chimes.",
            actors = "Tomasz Kot, Joanna Kulig",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_romance_1796534366354
        ),
        Movie(
            id = "mov_pl_02",
            title = "Baltic Amber Skies",
            lang = "Polish",
            year = 2024,
            duration = "2h 01m",
            quality = "4K Ultra • Karma-1.1",
            poster = "local://poster_drama",
            videoUrl = STREAM_SINTEL,
            type = "video",
            isNew = false,
            addedAt = 1764001200L,
            synopsis = "Along the serene Baltic coast, a marine biologist and her daughter uncover a lost lighthouse journal.",
            actors = "Agata Kulesza, Dawid Ogrodnik",
            premiumOnly = true,
            fallbackResId = R.drawable.img_poster_drama_1796534365939
        ),
        // Russian (2)
        Movie(
            id = "mov_ru_01",
            title = "Neva Symphony",
            lang = "Russian",
            year = 2025,
            duration = "2h 06m",
            quality = "1080p HD • Subtitles",
            poster = "local://poster_romance",
            videoUrl = STREAM_ESCAPES,
            type = "video",
            isNew = false,
            addedAt = 1764001300L,
            synopsis = "A conservatory pianist returns home to lead a youth orchestra through St. Petersburg's White Nights.",
            actors = "Konstantin Khabensky, Chulpan Khamatova",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_romance_1796534366354
        ),
        Movie(
            id = "mov_ru_02",
            title = "Baikal Ice Lantern",
            lang = "Russian",
            year = 2024,
            duration = "1h 55m",
            quality = "1080p HD • Family",
            poster = "local://poster_scifi",
            videoUrl = STREAM_TEARS,
            type = "video",
            isNew = false,
            addedAt = 1764001400L,
            synopsis = "Across Lake Baikal's crystal horizon, scientists and local families safeguard an ancient winter sanctuary.",
            actors = "Yura Borisov, Viktoriya Isakova",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_scifi_1796534366062
        ),
        // Urdu (2)
        Movie(
            id = "mov_ur_01",
            title = "Lahore Courtyard Letters",
            lang = "Urdu",
            year = 2025,
            duration = "2h 02m",
            quality = "1080p HD • Subtitles",
            poster = "local://poster_drama",
            videoUrl = STREAM_JOY,
            type = "video",
            isNew = false,
            addedAt = 1764001500L,
            synopsis = "Handwritten letters discovered in a sunlit Lahore courtyard unite two neighboring families.",
            actors = "Fawad Khan, Mahira Khan",
            premiumOnly = false,
            fallbackResId = R.drawable.img_poster_drama_1796534365939
        ),
        Movie(
            id = "mov_ur_02",
            title = "Hunza Valley Melody",
            lang = "Urdu",
            year = 2024,
            duration = "1h 48m",
            quality = "4K Ultra • Karma-1.1",
            poster = "local://poster_romance",
            videoUrl = STREAM_FUN,
            type = "video",
            isNew = false,
            addedAt = 1764001600L,
            synopsis = "Set amid apricot blossoms in Hunza, a travelling storyteller restores hope to a mountain school.",
            actors = "Sajal Aly, Bilal Abbas",
            premiumOnly = true,
            fallbackResId = R.drawable.img_poster_romance_1796534366354
        )
    )

    // 16 additional "Latest Release" titles across all 8 languages for the 5-minute auto-sync pool
    val syncPoolQueue: List<Movie> = listOf(
        Movie("sync_bd_01", "Sylhet Tea Mist", "Bangla", 2026, "2h 05m", "1080p HD • New", "local://poster_drama", STREAM_BUNNY, "video", true, 1765000100L, "Fresh morning mists over Sylhet tea estates frame a tender family homecoming.", "Afran Nisho, Mehazabien", false, R.drawable.img_poster_drama_1796534365939),
        Movie("sync_hi_01", "Shimla Train Song", "Hindi", 2026, "2h 11m", "1080p HD • New", "local://poster_romance", STREAM_SINTEL, "video", true, 1765000200L, "A musical toy-train journey through snowy pine hills brings unexpected joy.", "Rajkummar Rao, Tabu", false, R.drawable.img_poster_romance_1796534366354),
        Movie("sync_ko_01", "Jeju Tangerine Dawn", "Korean", 2026, "1h 58m", "1080p HD • New", "local://poster_drama", STREAM_ESCAPES, "video", true, 1765000300L, "A mother and daughter tending Jeju orchards discover courage for a fresh start.", "IU, Park Seo-joon", false, R.drawable.img_poster_drama_1796534365939),
        Movie("sync_en_01", "Pacific Neon Echo", "American", 2026, "2h 03m", "4K Ultra • Karma-1.1", "local://poster_scifi", STREAM_TEARS, "video", true, 1765000400L, "An uplifting coastal sci-fi tale about family memory archives.", "Zendaya, Pedro Pascal", true, R.drawable.img_poster_scifi_1796534366062),
        Movie("sync_ca_01", "Vancouver Ferry Lights", "Canadian", 2026, "1h 49m", "1080p HD • New", "local://poster_romance", STREAM_JOY, "video", true, 1765000500L, "Evening commuters share stories that change their lives on a stormy Pacific crossing.", "Simu Liu, Catherine O'Hara", false, R.drawable.img_poster_romance_1796534366354),
        Movie("sync_pl_01", "Warsaw Lantern Garden", "Polish", 2026, "1h 57m", "1080p HD • New", "local://poster_romance", STREAM_FUN, "video", true, 1765000600L, "Botanists and neighborhood elders turn an abandoned lot into Warsaw's brightest winter garden.", "Maja Ostaszewska, Maciej Stuhr", false, R.drawable.img_poster_romance_1796534366354),
        Movie("sync_ru_01", "Volga River Lanterns", "Russian", 2026, "2h 09m", "1080p HD • New", "local://poster_drama", STREAM_ELEPHANTS, "video", true, 1765000700L, "Summer festival boats carry generations of folk tales down the calm Volga.", "Oleg Menshikov, Anna Mikhalkova", false, R.drawable.img_poster_drama_1796534365939),
        Movie("sync_ur_01", "Karachi Sea Breeze", "Urdu", 2026, "1h 53m", "1080p HD • New", "local://poster_romance", STREAM_BLAZES, "video", true, 1765000800L, "A seaside radio host connects families across continents with late-night dedications.", "Humayun Saeed, Ayeza Khan", false, R.drawable.img_poster_romance_1796534366354),
        Movie("sync_bd_02", "Chittagong Harbour", "Bangla", 2026, "2h 14m", "4K Ultra • Karma-1.1", "local://poster_scifi", STREAM_TEARS, "video", true, 1765000900L, "A heartwarming maritime adventure of courage, ships, and family devotion.", "Siam Ahmed, Bidya Sinha", true, R.drawable.img_poster_scifi_1796534366062),
        Movie("sync_hi_02", "Udaipur Lake Palace", "Hindi", 2026, "2h 16m", "1080p HD • New", "local://poster_drama", STREAM_SUBARU, "video", true, 1765001000L, "Wedding bells, friendly misunderstandings, and royal hospitality in sunny Rajasthan.", "Ayushmann Khurrana, Alia Bhatt", false, R.drawable.img_poster_drama_1796534365939),
        Movie("sync_ko_02", "Gyeongbokgung Moon", "Korean", 2026, "2h 01m", "1080p HD • New", "local://poster_romance", STREAM_MELTDOWNS, "video", true, 1765001100L, "A museum restorer finds a royal portrait linked to her grandmother's childhood.", "Kim Tae-ri, Gong Yoo", false, R.drawable.img_poster_romance_1796534366354),
        Movie("sync_en_02", "Vermont Golden Leaves", "American", 2026, "1h 45m", "1080p HD • New", "local://poster_drama", STREAM_BUNNY, "video", true, 1765001200L, "A retired teacher starts a weekend cinema club in her cozy Vermont barn.", "Tom Hanks, Viola Davis", false, R.drawable.img_poster_drama_1796534365939),
        Movie("sync_ca_02", "Banff Starry Cabin", "Canadian", 2026, "1h 52m", "4K Ultra • Karma-1.1", "local://poster_scifi", STREAM_SINTEL, "video", true, 1765001300L, "Northern lights illuminate a father-daughter photography expedition in Banff.", "Elliot Page, Rachel McAdams", true, R.drawable.img_poster_scifi_1796534366062),
        Movie("sync_pl_02", "Gdansk Shipyard Choir", "Polish", 2026, "1h 59m", "1080p HD • New", "local://poster_drama", STREAM_JOY, "video", true, 1765001400L, "Workers and mothers unite through uplifting choral harmony in coastal Gdansk.", "Borys Szyc, Magdalena Cielecka", false, R.drawable.img_poster_drama_1796534365939),
        Movie("sync_ru_02", "Kamchatka Aurora", "Russian", 2026, "2h 04m", "1080p HD • New", "local://poster_scifi", STREAM_ESCAPES, "video", true, 1765001500L, "Volcanic hot springs and aurora skies bring two estranged brothers back together.", "Danila Kozlovsky, Irina Starshenbaum", false, R.drawable.img_poster_scifi_1796534366062),
        Movie("sync_ur_02", "Islamabad Margalla Trail", "Urdu", 2026, "1h 51m", "1080p HD • New", "local://poster_romance", STREAM_FUN, "video", true, 1765001600L, "Morning hikers on the Margalla Hills form a supportive community for elders.", "Hamza Ali Abbasi, Yumna Zaidi", false, R.drawable.img_poster_romance_1796534366354)
    )
}
