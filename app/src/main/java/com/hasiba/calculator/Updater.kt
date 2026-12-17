package com.hasiba.calculator

import android.app.Activity
import android.app.AlertDialog
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/** Checks GitHub Releases for a newer build, downloads the APK and hands it to Android's installer. */
class Updater(private val act: Activity) {
    private val api = "https://api.github.com/repos/mbr4-code/HasibaCalculator-Android/releases/latest"

    @Suppress("DEPRECATION")
    private fun installedCode(): Int {
        val i = act.packageManager.getPackageInfo(act.packageName, 0)
        return if (Build.VERSION.SDK_INT >= 28) i.longVersionCode.toInt() else i.versionCode
    }

    fun versionName(): String = act.packageManager.getPackageInfo(act.packageName, 0).versionName ?: ""

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000; readTimeout = 30000
            setRequestProperty("User-Agent", "HasibaCalculator")
        }

    private fun toast(m: String) = Toast.makeText(act, m, Toast.LENGTH_LONG).show()

    fun check(manual: Boolean) {
        thread {
            try {
                val c = open(api); c.setRequestProperty("Accept", "application/vnd.github+json")
                val j = JSONObject(c.inputStream.bufferedReader().readText())
                // GitHub Actions publishes tag "build-N"; the app's versionCode is 1000 + N.
                val code = 1000 + (j.getString("tag_name").substringAfter("build-").toIntOrNull() ?: 0)
                val assets = j.getJSONArray("assets")
                if (code > installedCode() && assets.length() > 0) {
                    val url = assets.getJSONObject(0).getString("browser_download_url")
                    act.runOnUiThread { ask(j.optString("name", ""), j.optString("body", ""), url) }
                } else if (manual) act.runOnUiThread { toast("أنت على آخر إصدار ✓") }
            } catch (e: Exception) {
                if (manual) act.runOnUiThread { toast("تعذّر التحقق من التحديث") }
            }
        }
    }

    private fun ask(name: String, notes: String, url: String) {
        if (act.isFinishing) return
        AlertDialog.Builder(act)
            .setTitle("يوجد تحديث جديد")
            .setMessage(name + "\n\n" + notes)
            .setPositiveButton("تحديث") { _, _ -> download(url) }
            .setNegativeButton("لاحقاً", null)
            .show()
    }

    private fun download(url: String) {
        val bar = ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal).apply { max = 100 }
        val label = TextView(act).apply { text = "جاري التنزيل…"; gravity = Gravity.CENTER }
        val box = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL; setPadding(48, 32, 48, 16)
            addView(label); addView(bar)
        }
        val dlg = AlertDialog.Builder(act).setTitle("تحديث التطبيق").setView(box).setCancelable(false).show()
        thread {
            try {
                val c = open(url); val total = c.contentLengthLong
                val f = File(act.cacheDir, "update.apk")
                c.inputStream.use { input ->
                    f.outputStream().use { out ->
                        val buf = ByteArray(32768); var done = 0L; var last = -1; var n: Int
                        while (input.read(buf).also { n = it } > 0) {
                            out.write(buf, 0, n); done += n
                            if (total > 0) {
                                val p = (done * 100 / total).toInt()
                                if (p != last) { last = p; act.runOnUiThread { bar.progress = p; label.text = "جاري التنزيل… $p%" } }
                            }
                        }
                    }
                }
                act.runOnUiThread { dlg.dismiss(); install(f) }
            } catch (e: Exception) {
                act.runOnUiThread { dlg.dismiss(); toast("فشل تنزيل التحديث") }
            }
        }
    }

    private fun install(f: File) {
        try {
            val pi = act.packageManager.packageInstaller
            val id = pi.createSession(PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL))
            pi.openSession(id).use { s ->
                f.inputStream().use { i -> s.openWrite("update.apk", 0, f.length()).use { o -> i.copyTo(o); s.fsync(o) } }
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
                s.commit(PendingIntent.getBroadcast(act, id, Intent(act, InstallReceiver::class.java), flags).intentSender)
            }
        } catch (e: Exception) { toast("تعذّر بدء التثبيت") }
    }
}
