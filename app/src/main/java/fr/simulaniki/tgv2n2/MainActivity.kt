package fr.simulaniki.tgv2n2

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.provider.Settings.SettingNotFoundException
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : AppCompatActivity() {
    private var debounceJob: Job? = null
    private var url: String? = null
    private var brightness: Float? = null
    private var audioContext: Context? = null
    private var isTest = false
    lateinit var toMainScreen: Button
    lateinit var toEtcsScreen: Button
    lateinit var toKvbScreen: Button

    // lateinit var toSiacScreen: Button
    lateinit var toIndicatorsScreen: Button

    private lateinit var errorMsg: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        url = loadSavedUrl()
        toMainScreen = findViewById(R.id.toMainScreen)
        toEtcsScreen = findViewById(R.id.toEtcsScreen)
        toKvbScreen = findViewById(R.id.toKvbScreen)
        // toSiacScreen = findViewById(R.id.toSiacScreen)
        toIndicatorsScreen = findViewById(R.id.toIndicatorsScreen)
        val toHelpScreen = findViewById<ImageButton>(R.id.helpBtn)
        val toSettingsScreen = findViewById<ImageButton>(R.id.settingsBtn)
        errorMsg = findViewById(R.id.errorMsg)
        isTest = getSharedPreferences("userSet", MODE_PRIVATE).getBoolean("TEST_MODE", false)
        val intentFirstScreen = Intent(this, LoadingScreen::class.java)
        val intentEtcsScreen = Intent(this, EtcsScreen::class.java)
        // val intentKvbScreen = Intent(this, EtcsScreen::class.java)
        // val intentSiacScreen = Intent(this, SIACScreen::class.java)
        val intentVoyantsScreen = Intent(this, Voyants::class.java)
        val intentHelpScreen = Intent(this, FirstScreen::class.java)
        // val intentSIACScreen = Intent(this, SIACScreen::class.java)
        val intentSettingsScreen = Intent(this, SettingsPage::class.java)

        checkAccessBrightness(intentSettingsScreen)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            audioContext = createAttributionContext("audioPlayback")
        }


        /*toSiacScreen.setOnClickListener {
            startActivity(intentHelpScreen)
        }*/

        toHelpScreen.setOnClickListener {
            startActivity(intentHelpScreen)
        }

        toSettingsScreen.setOnClickListener {
            intentSettingsScreen.putExtra("canAutoBr", brightness != null)
            startActivity(intentSettingsScreen)
        }

        if (isTest) {
            toMainScreen.isEnabled = true
            toEtcsScreen.isEnabled = true
            toIndicatorsScreen.isEnabled = true
            toKvbScreen.isEnabled = true
            errorMsg.text = getString(R.string.test_mode_enabled)
            errorMsg.background = AppCompatResources.getDrawable(this, R.color.orange)
            toMainScreen.setOnClickListener {
                startActivity(intentFirstScreen)
            }
            toEtcsScreen.setOnClickListener {
                startActivity(intentEtcsScreen)
            }
            toIndicatorsScreen.setOnClickListener {
                startActivity(intentVoyantsScreen)
            }
            toKvbScreen.setOnClickListener {
                startActivity(intentHelpScreen)
            }
        } else {
            errorMsg.text = null
            if (!url.isNullOrBlank()) {
            checkLH()
                toMainScreen.setOnClickListener {
                    startActivity(intentFirstScreen)
                }
                toEtcsScreen.setOnClickListener {
                    startActivity(intentEtcsScreen)
                }
                toIndicatorsScreen.setOnClickListener {
                    startActivity(intentVoyantsScreen)
                }
                toKvbScreen.setOnClickListener {
                    startActivity(intentHelpScreen)
                }
            } else {
                errorMsg.text = getString(R.string.no_link)
                toMainScreen.isEnabled = false
                toEtcsScreen.isEnabled = false
                toIndicatorsScreen.isEnabled = false
                toKvbScreen.isEnabled = false
            }

        }
    }

    override fun onResume() {
        super.onResume()
        val updatedUrl = loadSavedUrl()
        val urlChanged = updatedUrl != url
        url = updatedUrl

        if (!url.isNullOrBlank() || urlChanged) {
            checkLH()
        }
    }

    override fun onPause() {
        debounceJob?.cancel()
        debounceJob = null
        super.onPause()
    }

    override fun onDestroy() {
        debounceJob?.cancel()
        debounceJob = null
        super.onDestroy()
    }

    private fun loadSavedUrl(): String? = getSharedPreferences("userSet", MODE_PRIVATE).getString("url", null)

    fun checkLH() {
        debounceJob?.cancel()

        val currentUrl = url
        if (currentUrl.isNullOrBlank()) {
            errorMsg.text = getString(R.string.server_error, DEFAULT_STATUS_CODE)
            return
        }

        debounceJob =
            lifecycleScope.launch {
                delay(DEBOUNCE_DELAY_MS.milliseconds)

                if (!isOnline(this@MainActivity)) {
                    Log.w("NO_INTERNET", "L'utilisateur n'a pas de connexion internet.")
                    errorMsg.text = getString(R.string.no_internet)
                    return@launch
                }

                var retryDelaySec: Int?
                while (isActive) {
                    try {
                        val result =
                            withContext(Dispatchers.IO) {
                                GetLHData(currentUrl).getData()
                            }

                        when (result.code) {
                            200 -> {
                                errorMsg.text = getString(R.string.server_online)
                                toMainScreen.isEnabled = true
                                toEtcsScreen.isEnabled = true
                                toIndicatorsScreen.isEnabled = true
                                toKvbScreen.isEnabled = true
                                return@launch
                            }

                            429 -> {
                                retryDelaySec = (result.retryAfter ?: DEFAULT_RETRY_SECONDS) as Int
                                errorMsg.text = getString(R.string.many_requests, retryDelaySec)
                                toMainScreen.isEnabled = false
                                toEtcsScreen.isEnabled = false
                                toIndicatorsScreen.isEnabled = false
                                toKvbScreen.isEnabled = false
                                delay((retryDelaySec * 1000L).milliseconds)
                            }

                            else -> {
                                errorMsg.text = getString(R.string.server_error, result.code)
                                toMainScreen.isEnabled = false
                                toEtcsScreen.isEnabled = false
                                toIndicatorsScreen.isEnabled = false
                                toKvbScreen.isEnabled = false
                                return@launch
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e("CHECK_LH_ERROR", "Erreur lors de la vérification du serveur", e)
                        errorMsg.text = getString(R.string.server_error, DEFAULT_STATUS_CODE)
                        return@launch
                    }
                }
            }
    }

    private fun checkAccessBrightness(settings: Intent) {
        try {
            Settings.System.putInt(
                contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )

            brightness =
                Settings.System.getFloat(
                    contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                )
            settings.putExtra("canAutoBr", true)
        } catch (e: SettingNotFoundException) {
            Log.e("BRIGHTNESS_NOT_FOUND", "Paramètre de luminosité introuvable.", e)
            Log.w(
                "BRIGHTNESS_AUTO_NOT_AVAILABLE",
                "Paramètre de luminosité automatique des écrans désactivé.",
            )
            brightness = null
            settings.putExtra("canAutoBr", false)
        } catch (e: SecurityException) {
            Log.e(
                "BRIGHTNESS_NOT_ACCESSIBLE",
                "Paramètre de luminosité non accessible. Nécessite la permission \"Modifier paramètres systèmes\".",
                e,
            )
            Log.w(
                "BRIGHTNESS_AUTO_NOT_AVAILABLE",
                "Paramètre de luminosité automatique des écrans désactivé.",
            )
            Log.i(
                "AUTH_EDIT_SYSTEM_PARAMS",
                "Cette permission est nécessaire UNIQUEMENT pour modifier la luminosité du système.",
            )
            brightness = null
            settings.putExtra("canAutoBr", false)
        }
    }

    companion object {
        private const val DEFAULT_STATUS_CODE = 200
        private const val DEBOUNCE_DELAY_MS = 1_500L
        private const val DEFAULT_RETRY_SECONDS = 10
    }
}
