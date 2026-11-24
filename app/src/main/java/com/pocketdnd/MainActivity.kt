package com.pocketdnd

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pocketdnd.ui.screens.HomeScreen
import com.pocketdnd.ui.screens.SettingsScreen
import com.pocketdnd.ui.theme.PocketDNDTheme
import com.pocketdnd.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.refreshStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            PocketDNDTheme {
                val navController = rememberNavController()
                val monitoringState by viewModel.monitoringState.collectAsState()
                val settings by viewModel.settings.collectAsState()
                val sensorTestValue by viewModel.sensorTestValue.collectAsState()
                val sensorTestNear by viewModel.sensorTestNear.collectAsState()
                val isSensorTesting by viewModel.isSensorTesting.collectAsState()

                // Refresh status when app becomes visible
                val lifecycleOwner = LocalLifecycleOwner.current
                LaunchedEffect(lifecycleOwner) {
                    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        viewModel.refreshStatus()
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(300)
                        ) + fadeIn(tween(300))
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(300)
                        ) + fadeOut(tween(300))
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(300)
                        ) + fadeIn(tween(300))
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(300)
                        ) + fadeOut(tween(300))
                    }
                ) {
                    composable("home") {
                        HomeScreen(
                            monitoringState = monitoringState,
                            sensorTestValue = sensorTestValue,
                            sensorTestNear = sensorTestNear,
                            isSensorTesting = isSensorTesting,
                            onToggleAutomation = { enabled ->
                                viewModel.toggleAutomation(enabled)
                            },
                            onOpenDndSettings = {
                                startActivity(viewModel.dndController.createDndAccessSettingsIntent())
                            },
                            onStartSensorTest = {
                                viewModel.startSensorTest()
                            },
                            onStopSensorTest = {
                                viewModel.stopSensorTest()
                            },
                            onNavigateToSettings = {
                                navController.navigate("settings")
                            }
                        )
                    }

                    composable("settings") {
                        SettingsScreen(
                            settings = settings,
                            isDndAccessGranted = monitoringState.isDndAccessGranted,
                            onBack = { navController.popBackStack() },
                            onAutomationChanged = { viewModel.toggleAutomation(it) },
                            onConfirmationDurationChanged = { viewModel.updateConfirmationDuration(it) },
                            onRequireScreenOffChanged = { viewModel.updateRequireScreenOff(it) },
                            onShowNotificationChanged = { viewModel.updateShowServiceNotification(it) }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshStatus()
    }
}
