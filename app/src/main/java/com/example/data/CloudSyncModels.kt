package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PrayerStatus(
    val code: String,
    val arabicLabel: String,
    val shortLabel: String
) {
    NONE("NONE", "لم أصلِّ بعد", "لم أصلِّ"),
    QADA("QADA", "قضاء", "قضاء"),
    INDIVIDUAL("INDIVIDUAL", "منفرد", "فرد"),
    JAMAAT("JAMAAT", "جماعة", "جماعة"),
    MASJID("MASJID", "جماعة في المسجد", "بالمسجد");

    companion object {
        fun fromCode(code: String?): PrayerStatus {
            return entries.firstOrNull { it.code == code } ?: NONE
        }
    }
}

enum class TrackedPrayer(val id: String, val arabicName: String) {
    DUHA("duha", "الضحى"),
    FAJR("fajr", "الفجر"),
    DHUHR("dhuhr", "الظهر"),
    ASR("asr", "العصر"),
    MAGHRIB("maghrib", "المغرب"),
    ISHA("isha", "العشاء")
}

@Keep
@IgnoreExtraProperties
data class UserAccountDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val friendCode: String = "",
    val totalTasbeeh: Int = 0,
    val homeLat: Double = 0.0,
    val homeLng: Double = 0.0,
    val homeSaved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrayerLogDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val dateKey: String = "",
    val duha: String = PrayerStatus.NONE.code,
    val fajr: String = PrayerStatus.NONE.code,
    val dhuhr: String = PrayerStatus.NONE.code,
    val asr: String = PrayerStatus.NONE.code,
    val maghrib: String = PrayerStatus.NONE.code,
    val isha: String = PrayerStatus.NONE.code,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusFor(prayer: TrackedPrayer): PrayerStatus = when (prayer) {
        TrackedPrayer.DUHA -> PrayerStatus.fromCode(duha)
        TrackedPrayer.FAJR -> PrayerStatus.fromCode(fajr)
        TrackedPrayer.DHUHR -> PrayerStatus.fromCode(dhuhr)
        TrackedPrayer.ASR -> PrayerStatus.fromCode(asr)
        TrackedPrayer.MAGHRIB -> PrayerStatus.fromCode(maghrib)
        TrackedPrayer.ISHA -> PrayerStatus.fromCode(isha)
    }
}

@Keep
@IgnoreExtraProperties
data class PublicProfileDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val friendCode: String = "",
    val photoUrl: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendRequestDoc(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val toUid: String = "",
    val toName: String = "",
    val memberUids: List<String> = emptyList(),
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameMatchDoc(
    @DocumentId val id: String = "",
    val gameType: String = "chess",
    val hostUid: String = "",
    val hostName: String = "",
    val guestUid: String = "",
    val guestName: String = "",
    val memberUids: List<String> = emptyList(),
    val boardState: String = "",
    val turnUid: String = "",
    val moveCount: Int = 0,
    val status: String = "active",
    val winnerUid: String = "",
    val lastMoveNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
