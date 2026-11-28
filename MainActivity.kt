package app.kilitle

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var dpm: DevicePolicyManager
    private lateinit var admin: ComponentName
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        admin = ComponentName(this, AdminReceiver::class.java)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            val p = dp(24)
            setPadding(p, p, p, p)
            fitsSystemWindows = true
        }
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        root.removeAllViews()
        if (dpm.isAdminActive(admin)) showLockScreen() else showSetup()
    }

    private fun showSetup() {
        root.addView(text("Kilitle", 32, bold = true))
        root.addView(
            text(
                "Bu uygulama tek bir iş yapar: butona basınca telefonunuzu kilitler.\n\n" +
                    "Bunun için Android'in \"Cihaz yöneticisi\" yetkisine ihtiyaç vardır. " +
                    "Yetki yalnızca ekranı kilitlemek için kullanılır; veri okunmaz, " +
                    "silinmez, internet kullanılmaz.\n\n" +
                    "Aşağıdaki butona basıp açılan ekranda \"Bu cihaz yöneticisini etkinleştir\" seçeneğini onaylayın.",
                17
            ).apply { setPadding(0, dp(16), 0, dp(32)) }
        )
        root.addView(
            Button(this).apply {
                text = "Yetkiyi Etkinleştir"
                textSize = 18f
                setOnClickListener {
                    startActivity(
                        Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
                            putExtra(
                                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                                getString(R.string.admin_description)
                            )
                        }
                    )
                }
            }
        )
    }

    private fun showLockScreen() {
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#1565C0"))
        }
        val size = (resources.displayMetrics.widthPixels * 0.7f).toInt()
        root.addView(
            Button(this).apply {
                text = "KİLİTLE"
                textSize = 32f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                background = bg
                layoutParams = LinearLayout.LayoutParams(size, size)
                setOnClickListener { dpm.lockNow() }
            }
        )
        root.addView(
            TextView(this).apply {
                text = "Yetkiyi kaldır (silmeden önce)"
                textSize = 14f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(32), dp(16), dp(16))
                setOnClickListener {
                    dpm.removeActiveAdmin(admin)
                    render()
                }
            }
        )
    }

    private fun text(s: String, sp: Int, bold: Boolean = false) = TextView(this).apply {
        text = s
        textSize = sp.toFloat()
        setTextColor(Color.BLACK)
        gravity = Gravity.CENTER_HORIZONTAL
        if (bold) typeface = Typeface.DEFAULT_BOLD
        visibility = View.VISIBLE
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
