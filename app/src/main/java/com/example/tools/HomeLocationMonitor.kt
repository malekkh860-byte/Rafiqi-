package com.example.tools

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppLanguage
import com.example.data.HomeZoneState
import com.example.data.PreferencesRepository
import com.example.worship.AdhkarCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object HomeNotificationHelper {
    const val CHANNEL_ID = "rafeeqi_home_adhkar_channel"
    private const val NOTIF_ID_ENTER = 4101
    private const val NOTIF_ID_EXIT = 4102

    fun ensureChannel(context: Context, language: AppLanguage = AppLanguage.ARABIC) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val name = if (language == AppLanguage.ENGLISH) {
                "Home Entry & Exit Adhkar"
            } else {
                "أذكار الخروج والدخول من المنزل"
            }
            val desc = if (language == AppLanguage.ENGLISH) {
                "Automatic remembrances when leaving or returning home"
            } else {
                "إشعارات تلقائية بأذكار الخروج والعودة إلى المنزل عند تغير الموقع"
            }
            val channel = NotificationChannel(
                CHANNEL_ID,
                name,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = desc
            }
            manager.createNotificationChannel(channel)
        }
    }

    @SuppressLint("MissingPermission")
    fun postHomeAdhkarNotification(
        context: Context,
        entering: Boolean,
        language: AppLanguage = AppLanguage.ARABIC
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannel(context, language)
        val dhikr = AdhkarCatalog.allAdhkar.firstOrNull {
            it.id == if (entering) "home_enter" else "home_exit"
        } ?: return

        val en = language == AppLanguage.ENGLISH
        val title = if (en) {
            if (entering) "Welcome Back — Home Entry Dua" else "Safe Travels — Home Exit Dua"
        } else {
            if (entering) "عودة ميمونة — أذكار دخول المنزل" else "في حفظ الله — أذكار الخروج من المنزل"
        }
        val body = if (en) "${dhikr.englishTranslation}\n${dhikr.arabicText}" else dhikr.arabicText

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            if (entering) 11 else 12,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(
                if (entering) NOTIF_ID_ENTER else NOTIF_ID_EXIT,
                notification
            )
        }
    }
}

class HomeProximityReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val entering = intent.getBooleanExtra(LocationManager.KEY_PROXIMITY_ENTERING, false)
        val prefsRepo = PreferencesRepository(context.applicationContext)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = prefsRepo.preferencesFlow.first()
                if (prefs.homeSaved && prefs.homeAlertsEnabled) {
                    val targetZone = if (entering) HomeZoneState.INSIDE else HomeZoneState.OUTSIDE
                    if (prefs.homeZoneState != targetZone) {
                        prefsRepo.setHomeZoneState(targetZone)
                        HomeNotificationHelper.postHomeAdhkarNotification(
                            context.applicationContext,
                            entering,
                            prefs.language
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class HomeLocationMonitor(private val context: Context) {

    companion object {
        const val HOME_RADIUS_METERS = 150.0
        private const val PROXIMITY_REQUEST_CODE = 7721
    }

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private var activeListener: LocationListener? = null

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun registerProximityFence(homeLat: Double, homeLng: Double) {
        val lm = locationManager ?: return
        if (!hasFineLocationPermission()) return
        val intent = Intent(context, HomeProximityReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            PROXIMITY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        runCatching {
            lm.removeProximityAlert(pendingIntent)
            lm.addProximityAlert(
                homeLat,
                homeLng,
                HOME_RADIUS_METERS.toFloat(),
                -1L,
                pendingIntent
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun unregisterProximityFence() {
        val lm = locationManager ?: return
        val intent = Intent(context, HomeProximityReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            PROXIMITY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        runCatching { lm.removeProximityAlert(pendingIntent) }
        stopForegroundUpdates()
    }

    @SuppressLint("MissingPermission")
    fun startForegroundUpdates(onLocationUpdated: (GeoCoordinates) -> Unit) {
        val lm = locationManager ?: return
        if (!hasLocationPermission()) return
        stopForegroundUpdates()

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                onLocationUpdated(
                    GeoCoordinates(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        sourceLabel = "موقع GPS المباشر",
                        englishSourceLabel = "Live GPS Location"
                    )
                )
            }

            @Deprecated("Deprecated in Android API")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }
        activeListener = listener

        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        for (provider in providers) {
            runCatching {
                if (lm.isProviderEnabled(provider)) {
                    lm.requestLocationUpdates(provider, 15_000L, 25f, listener, Looper.getMainLooper())
                }
            }
        }
    }

    fun stopForegroundUpdates() {
        val lm = locationManager ?: return
        val listener = activeListener ?: return
        runCatching { lm.removeUpdates(listener) }
        activeListener = null
    }

    fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
