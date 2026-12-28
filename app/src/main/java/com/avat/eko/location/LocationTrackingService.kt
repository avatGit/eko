package com.avat.eko.location

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.avat.eko.data.local.EkoDatabase
import com.avat.eko.data.local.LocationSampleEntity
import com.avat.eko.data.repository.EkoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class LocationTrackingService: Service() {

    private  val serviceScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private lateinit var locationManager: LocationManager
    private lateinit var repository: EkoRepository

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location){
            saveLocation(location)
        }
    }

    override fun onCreate() {
        super.onCreate()

        locationManager =
            getSystemService(Context.LOCATION_SERVICE) as LocationManager

        val dao = EkoDatabase.getDatabase(applicationContext).locationDao()
        repository = EkoRepository(dao)

        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action){
            ACTION_STOP -> {
                stopLocationUpdates()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }

            else -> {
                startAsForegroundService()
                startLocationUpdates()
            }
        }

        // La reprise sera controller par l'etat de protection dans une etape suivante
        return START_STICKY
    }

    private fun startAsForegroundService(){
        val notification = buildNotification()

        startForeground(
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
        )
    }

    private fun startLocationUpdates() {
        stopLocationUpdates()

        val hasFineLocation =
            checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED

        val hasCoarseLocation =
            checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED

        if(!hasFineLocation && !hasCoarseLocation){
            stopSelf()
            return
        }

        val providers = locationManager
            .getProviders(true)
            .filter { provider ->
                provider == LocationManager.GPS_PROVIDER ||
                        provider == LocationManager.NETWORK_PROVIDER
            }

        if (providers.isEmpty()) {
            stopSelf()
            return
        }

        providers.forEach { provider ->
            try {
                locationManager.requestLocationUpdates(
                    provider,
                    LOCATION_INTERVAL_MILLIS,
                    0f,
                    locationListener,
                    Looper.getMainLooper()
                )
            } catch (_: SecurityException) {
                stopSelf()
                return
            }
        }
    }

    private fun saveLocation(location: Location){
        val sample = LocationSampleEntity(
            timestamp = location.time,
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = if (location.hasAccuracy()){
                location.accuracy
            } else {
                null
            },
            source = location.provider,
            batteryLevelPercent = readBatteryLevel()
        )

        serviceScope.launch {
            repository.insert(sample)
        }
    }

    private fun readBatteryLevel(): Int? {
        val batteryIntent = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ) ?: return null

        val level = batteryIntent.getIntExtra("level", -1)
        val scale = batteryIntent.getIntExtra("scale", -1)

        if (level < 0 || scale <= 0) return null
        return (level * 100) / scale
    }

    private fun stopLocationUpdates() {
        if (::locationManager.isInitialized){
            locationManager.removeUpdates(locationListener)
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Suivi de position",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Indique qu'EKO enregistre les positions."
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification{
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("EKO - Suivi actif")
            .setContentText("Enregistrement des positions en cours")
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    override fun onDestroy() {
        stopLocationUpdates()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START =
            "com.avat.eko.location.ACTION_START_LOCATION_TRACKING"

        const val ACTION_STOP =
            "com.avat.eko.location.ACTION_STOP_LOCATION_TRACKING"

        private const val CHANNEL_ID = "eko_location_tracking"
        private const val NOTIFICATION_ID = 1001

        // Cadence initiale choisie pour limiter la consommation de batterie.
        private const val LOCATION_INTERVAL_MILLIS = 15 * 60 * 1000L
    }
}
