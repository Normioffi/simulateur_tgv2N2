package fr.simulaniki.tgv2n2

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.widget.doOnTextChanged
import kotlinx.coroutines.Job

private var debounceJob: Job? = null

class SettingsPage : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_page)
        val sharedPrefs = getSharedPreferences("userSet", MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        val urlSet = findViewById<EditText>(R.id.urlSetter)
        val smoothNeedle = findViewById<SwitchCompat>(R.id.enableSmoothNeedle)
        val saveBtn = findViewById<Button>(R.id.saveBtn)
        val tvmAnnounce = findViewById<SwitchCompat>(R.id.changeTVMAnnounceAspect)
        val tvmSound = findViewById<SwitchCompat>(R.id.enableTVMSound)
        val autoBr = findViewById<SwitchCompat>(R.id.enableAutoBrightness)
        val canAutoBr = intent.getBooleanExtra("canAutoBr", false)
        if (!canAutoBr) autoBr.isEnabled = false
        if (sharedPrefs.all != null) {
            urlSet.setText(sharedPrefs.getString("url", "").toString())
            autoBr.isChecked = canAutoBr && sharedPrefs.getBoolean("autoBrightness", true)
            tvmAnnounce.isChecked = sharedPrefs.getBoolean("tvmAnnounce", false)
            tvmSound.isChecked = sharedPrefs.getBoolean("tvmSound", true)
            smoothNeedle.isChecked = sharedPrefs.getBoolean("smoothNeedle", false)
        }
        debounceJob?.cancel()
        val settings =
            listOf(
                Settings.Switch(
                    key = "Activer le son",
                    enabled = true,
                    onChange = { enabled ->
                        println(enabled)
                    },
                ),
                Settings.Slider(
                    key = "Volume",
                    value = 50f,
                    min = 0f,
                    max = 100f,
                    onChange = { value ->
                        println(value)
                    },
                ),
                Settings.Selection(
                    key = "Thème",
                    options = listOf("Clair", "Sombre", "Automatique"),
                    selected = "Automatique",
                    onChange = { selected ->
                        println(selected)
                    },
                ),
            )
        urlSet.doOnTextChanged { _, _, _, _ ->
            val url = urlSet.text
            if (url.length > 8) {
                if (!url.startsWith("http")) {
                    Log.w(
                        "INVALID_ADDRESS",
                        "L\'adresse fournie n\'est pas valide, celle-ci doit obligatoirement commencer par \"http\" ou \"https\".",
                    )
                    findViewById<TextView>(R.id.urlSetErrorMsg).visibility = View.VISIBLE
                    return@doOnTextChanged
                } else {
                    findViewById<TextView>(R.id.urlSetErrorMsg).visibility = View.GONE
                }
            }
        }
        saveBtn.setOnClickListener {
            try {
                editor.apply {
                    putString(
                        "url",
                        if (urlSet.text.endsWith("/")) urlSet.text.toString() else "${urlSet.text}/",
                    )
                    if (autoBr.isEnabled) putBoolean("autoBrightness", autoBr.isChecked)
                    putBoolean("tvmAnnounce", tvmAnnounce.isChecked)
                    putBoolean("tvmSound", tvmSound.isChecked)
                    putBoolean("smoothNeedle", smoothNeedle.isChecked)
                    commit()
                }
                Toast
                    .makeText(this@SettingsPage, "Paramètres sauvegardés!", Toast.LENGTH_SHORT)
                    .show()
            } catch (e: Exception) {
                Log.e("SETTINGS_SAVE_ERROR", "Les paramètres n\'ont pas pu être sauvegardés.", e)
                Toast
                    .makeText(
                        this@SettingsPage,
                        "Les paramètres n'ont pas pu être sauvegardés.",
                        Toast.LENGTH_LONG,
                    ).show()
                Toast.makeText(this@SettingsPage, e.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }
}
