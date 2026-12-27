package com.manu.stride
import android.app.*
import android.content.Context
import android.content.Intent
import android.hardware.*
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import java.time.LocalTime
class StepService : Service(), SensorEventListener {
  private var lastNotify = 0L
  private val handler = Handler(Looper.getMainLooper())
  private val tick = object : Runnable { override fun run() { streakCheck(); handler.postDelayed(this, 15 * 60 * 1000L) } }
  override fun onBind(i: Intent?): IBinder? = null
  override fun onCreate() {
    super.onCreate()
    val nm = getSystemService(NotificationManager::class.java)
    nm.createNotificationChannel(NotificationChannel("steps", "Step tracking", NotificationManager.IMPORTANCE_LOW))
    nm.createNotificationChannel(NotificationChannel("goal", "Goals and streaks", NotificationManager.IMPORTANCE_DEFAULT))
    val n = notif(StepStore.today(this))
    if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, 256) else startForeground(1, n)
    val sm = getSystemService(Context.SENSOR_SERVICE) as SensorManager
    sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    handler.postDelayed(tick, 60 * 1000L)
  }
  private fun notif(steps: Long): Notification {
    val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
    return Notification.Builder(this, "steps").setSmallIcon(R.drawable.ic_stat).setContentTitle("%,d steps today".format(steps))
      .setContentText("Stride is counting in the background").setOngoing(true).setContentIntent(pi).build()
  }
  private fun note(id: Int, title: String, text: String) {
    val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
    getSystemService(NotificationManager::class.java).notify(id, Notification.Builder(this, "goal").setSmallIcon(R.drawable.ic_stat)
      .setContentTitle(title).setContentText(text).setAutoCancel(true).setContentIntent(pi).build())
  }
  /** Same formulas as the app: stride = height * 0.415, kcal = steps * 0.78 * kg * stride(m) / 1000. */
  private fun checkGoals() {
    val c = StepStore.cfg(this); if (!c.optBoolean("gn", true)) return
    val steps = StepStore.today(this).toDouble(); val w = c.optDouble("weight", 70.0); val h = c.optDouble("height", 170.0)
    val stride = h * 0.415 / 100.0
    fun chk(k: String, v: Double, g: Double, title: String, id: Int) {
      if (g > 0 && v >= g && !StepStore.flag(this, k)) { StepStore.setFlag(this, k); note(id, title, "You hit your daily goal. Great job.") }
    }
    chk("steps", steps, c.optDouble("goal", StepStore.goal(this).toDouble()), "Step goal reached!", 2)
    chk("kcal", steps * 0.78 * w * stride / 1000.0, c.optDouble("cg", 0.0), "Calorie goal reached!", 3)
    chk("dist", steps * stride / 1000.0, c.optDouble("dg", 0.0), "Distance goal reached!", 4)
    chk("time", StepStore.actMin(this).toDouble(), c.optDouble("tg", 0.0), "Duration goal reached!", 5)
  }
  private fun streakCheck() {
    val c = StepStore.cfg(this); val streak = c.optInt("streak", 0)
    if (!c.optBoolean("sn", false) || streak <= 0 || LocalTime.now().hour < 20 || StepStore.flag(this, "streak")) return
    val left = c.optDouble("goal", StepStore.goal(this).toDouble()) - StepStore.today(this)
    if (left <= 0) return
    StepStore.setFlag(this, "streak"); note(20, "Keep your $streak-day streak!", "%,d steps to go today.".format(left.toLong()))
  }
  override fun onSensorChanged(e: SensorEvent) {
    StepStore.onCounter(this, e.values[0].toLong())
    checkGoals()
    val now = System.currentTimeMillis()
    if (now - lastNotify > 5000) { lastNotify = now; getSystemService(NotificationManager::class.java).notify(1, notif(StepStore.today(this))) }
  }
  override fun onAccuracyChanged(s: Sensor?, a: Int) {}
  override fun onStartCommand(i: Intent?, f: Int, id: Int) = START_STICKY
  override fun onDestroy() { handler.removeCallbacks(tick); (getSystemService(Context.SENSOR_SERVICE) as SensorManager).unregisterListener(this); super.onDestroy() }
}
