package com.manu.stride
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import org.json.JSONObject
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebView
class Bridge(private val a: Activity) {
  @JavascriptInterface fun days(): String = StepStore.days(a)
  @JavascriptInterface fun today(): Int = StepStore.today(a).toInt()
  @JavascriptInterface fun setGoal(g: Int) = StepStore.setGoal(a, g)
  @JavascriptInterface fun hours(d: String): String = StepStore.hours(a, d)
  @JavascriptInterface fun acts(): String = StepStore.acts(a)
  @JavascriptInterface fun setConfig(j: String) = StepStore.setCfg(a, j)
  @JavascriptInterface fun status(): String {
    val o = JSONObject()
    o.put("activity", a.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED)
    o.put("notif", Build.VERSION.SDK_INT < 33 || a.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    o.put("battery", a.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(a.packageName))
    o.put("sensor", (a.getSystemService(Context.SENSOR_SERVICE) as SensorManager).getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null)
    return o.toString()
  }
  @JavascriptInterface fun openAppSettings() { a.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + a.packageName))) }
  @JavascriptInterface fun openBattery() {
    try { a.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + a.packageName))) }
    catch (e: Exception) { a.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
  }
  @JavascriptInterface fun share(t: String) { a.runOnUiThread { a.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, t), "Export steps")) } }
}
class MainActivity : Activity() {
  private lateinit var web: WebView
  private var gCb: GeolocationPermissions.Callback? = null
  private var gOrigin: String? = null
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    window.statusBarColor = 0xFF0B1020.toInt(); window.navigationBarColor = 0xFF0B1020.toInt()
    web = WebView(this); web.setBackgroundColor(0xFF0B1020.toInt()); setContentView(web)
    web.settings.javaScriptEnabled = true; web.settings.domStorageEnabled = true
    web.addJavascriptInterface(Bridge(this), "StrideNative")
    web.settings.setGeolocationEnabled(true)
    web.webChromeClient = object : WebChromeClient() {
      override fun onGeolocationPermissionsShowPrompt(o: String?, cb: GeolocationPermissions.Callback?) {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) cb?.invoke(o, true, false)
        else { gCb = cb; gOrigin = o; requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 2) }
      }
    }
    web.loadUrl("file:///android_asset/www/index.html")
    val need = mutableListOf<String>()
    if (checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) need += Manifest.permission.ACTIVITY_RECOGNITION
    if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) need += Manifest.permission.POST_NOTIFICATIONS
    if (need.isEmpty()) go() else requestPermissions(need.toTypedArray(), 1)
  }
  override fun onRequestPermissionsResult(r: Int, p: Array<out String>, g: IntArray) {
    if (r == 2) { gCb?.invoke(gOrigin, g.firstOrNull() == PackageManager.PERMISSION_GRANTED, false); gCb = null } else go()
  }
  private fun go() {
    if (checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) return
    startForegroundService(Intent(this, StepService::class.java))
    val pm = getSystemService(PowerManager::class.java)
    if (!pm.isIgnoringBatteryOptimizations(packageName))
      try { startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName"))) } catch (e: Exception) {}
  }
  override fun onBackPressed() { if (web.canGoBack()) web.goBack() else super.onBackPressed() }
}
