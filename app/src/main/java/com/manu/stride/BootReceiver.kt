package com.manu.stride
import android.content.*
class BootReceiver : BroadcastReceiver() {
  override fun onReceive(c: Context, i: Intent) {
    try { c.startForegroundService(Intent(c, StepService::class.java)) } catch (e: Exception) {}
  }
}
