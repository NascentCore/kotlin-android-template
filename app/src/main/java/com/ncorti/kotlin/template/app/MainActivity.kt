package com.ncorti.kotlin.template.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.ncorti.kotlin.template.app.databinding.ActivityMainBinding
import com.ncorti.kotlin.template.app.firebase.NotificationHelper
import com.ncorti.kotlin.template.library.FactorialCalculator
import com.ncorti.kotlin.template.library.android.ToastUtil

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var notificationPermissionLauncher: ActivityResultLauncher<String>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNotificationPermissionLauncher()
        NotificationHelper.ensureDefaultChannel(this)

        if (isNotificationPermissionGranted()) {
            fetchFirebaseToken()
        } else {
            binding.textFirebaseToken.text = getString(R.string.firebase_token_permission_required)
            requestNotificationPermissionIfNeeded()
            fetchFirebaseToken()
        }

        subscribeToDemoTopic()
        setupUiListeners()
    }

    private fun setupUiListeners() {
        binding.buttonCompute.setOnClickListener {
            val message = if (binding.editTextFactorial.text.isNotEmpty()) {
                val input = binding.editTextFactorial.text.toString().toLong()
                val result = try {
                    FactorialCalculator.computeFactorial(input).toString()
                } catch (ex: IllegalStateException) {
                    "Error: ${ex.message}"
                }

                binding.textResult.text = result
                binding.textResult.visibility = View.VISIBLE
                getString(R.string.notification_title, result)
            } else {
                getString(R.string.please_enter_a_number)
            }
            ToastUtil.showToast(this, message)
        }

        binding.buttonAppcompose.setOnClickListener {
            val intent = Intent(it.context, ComposeActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupNotificationPermissionLauncher() {
        notificationPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                when {
                    isGranted -> {
                        Log.d(TAG, "Notification permission granted")
                        fetchFirebaseToken()
                    }

                    shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                        binding.textFirebaseToken.text =
                            getString(R.string.firebase_token_permission_rationale)
                    }

                    else -> {
                        binding.textFirebaseToken.text =
                            getString(R.string.firebase_token_permission_denied)
                    }
                }
            }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return
        }

        if (isNotificationPermissionGranted()) {
            return
        }

        notificationPermissionLauncher?.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun isNotificationPermissionGranted(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    private fun fetchFirebaseToken() {
        binding.textFirebaseToken.text = getString(R.string.firebase_token_loading)
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    val errorMessage =
                        task.exception?.localizedMessage ?: getString(R.string.firebase_token_error_generic)
                    binding.textFirebaseToken.text =
                        getString(R.string.firebase_token_error, errorMessage)
                    Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                    return@addOnCompleteListener
                }

                val token = task.result
                binding.textFirebaseToken.text = token
                Log.d(TAG, "FCM registration token: $token")
            }
    }

    private fun subscribeToDemoTopic() {
        FirebaseMessaging.getInstance().subscribeToTopic(DEMO_TOPIC)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Subscribed to '$DEMO_TOPIC' topic for demo pushes.")
                } else {
                    Log.w(TAG, "Topic subscription failed", task.exception)
                }
            }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    companion object {
        private const val TAG = "MainActivity"
        private const val DEMO_TOPIC = "demo"
    }
}
