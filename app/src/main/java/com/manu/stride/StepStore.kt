package com.manu.stride
import android.content.Context
import org.json.JSONObject
import java.time.LocalDate
object StepStore {
  private fun p(c: Context) = c.getSharedPreferences("stride", 0)
  /** Hardware counter is cumulative since boot; store only the delta per day. */
  @Synchronized fun onCounter(c: Context, v: Long) {
    val s = p(c); val last = s.getLong("last", -1)
    val d = when { last < 0 -> 0L; v >= last -> v - last; else -> v }  // v < last = phone rebooted
    val e = s.edit().putLong("last", v)
    if (d > 0) {
      val k = "d_" + LocalDate.now(); e.putLong(k, s.getLong(k, 0) + d)
      val hk = "h_" + LocalDate.now() + "_" + java.time.LocalTime.now().hour; e.putLong(hk, s.getLong(hk, 0) + d)
      val now = System.currentTimeMillis(); val lt = s.getLong("la", 0); val ak = "a_" + LocalDate.now()
      if (lt > 0 && now - lt <= 60000) e.putLong(ak, s.getLong(ak, 0) + (now - lt) / 1000)
      e.putLong("la", now)
    }
    e.apply()
  }
  fun hours(c: Context, date: String): String { val a = org.json.JSONArray(); val s = p(c); for (h in 0..23) a.put(s.getLong("h_${date}_$h", 0)); return a.toString() }
  fun acts(c: Context): String { val o = JSONObject(); val s = p(c); for (i in 0..400) { val k = LocalDate.now().minusDays(i.toLong()).toString(); val v = s.getLong("a_$k", 0); if (v > 0) o.put(k, v) }; return o.toString() }
  fun actMin(c: Context): Long = p(c).getLong("a_" + LocalDate.now(), 0) / 60
  fun setCfg(c: Context, j: String) { p(c).edit().putString("cfg", j).apply() }
  fun cfg(c: Context): JSONObject = try { JSONObject(p(c).getString("cfg", "{}") ?: "{}") } catch (e: Exception) { JSONObject() }
  fun flag(c: Context, k: String) = p(c).getBoolean("f_" + k + "_" + LocalDate.now(), false)
  fun setFlag(c: Context, k: String) { p(c).edit().putBoolean("f_" + k + "_" + LocalDate.now(), true).apply() }
  fun setGoal(c: Context, g: Int) { p(c).edit().putInt("goal", g).apply() }
  fun goal(c: Context) = p(c).getInt("goal", 10000)
  fun notified(c: Context) = p(c).getBoolean("n_" + LocalDate.now(), false)
  fun markNotified(c: Context) { p(c).edit().putBoolean("n_" + LocalDate.now(), true).apply() }
  fun today(c: Context) = p(c).getLong("d_" + LocalDate.now(), 0)
  fun days(c: Context): String {
    val o = JSONObject(); val s = p(c)
    for (i in 0..400) { val k = LocalDate.now().minusDays(i.toLong()).toString(); val v = s.getLong("d_$k", 0); if (v > 0 || i == 0) o.put(k, v) }
    return o.toString()
  }
}
