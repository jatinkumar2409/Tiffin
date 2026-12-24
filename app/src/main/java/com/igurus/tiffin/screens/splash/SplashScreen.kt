package com.igurus.tiffin.screens.splash

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.igurus.tiffin.core.Analytics
import com.igurus.tiffin.core.AnalyticsEvents
import com.igurus.tiffin.core.datastore.SessionManager
import com.igurus.tiffin.repos.SubscriptionRepository
import com.igurus.tiffin.ui.theme.TiffinTheme
import kotlinx.coroutines.runBlocking
import org.koin.compose.koinInject

private const val THIRD_LAUNCH_COUNT = 3

/**
 * Result emitted by [SplashScreen] to tell the navigation host which initial back stack to build.
 */
enum class LaunchDestination {
    KITCHENS,
    AUTH,
    PAYWALL
}

/**
 * Splash screen that reads/increments the DataStore launch count via [runBlocking]
 * and resolves the initial [LaunchDestination] for the navigation host.
 */
@Composable
fun SplashScreen(
    onLaunchResolved: (LaunchDestination) -> Unit,
    modifier: Modifier = Modifier,
    sessionManager: SessionManager = koinInject(),
    subscriptionRepository: SubscriptionRepository = koinInject(),
    analytics: Analytics = koinInject()
) {
    val destination = remember {
        runBlocking {
            val launchCount = sessionManager.incrementAndGetLaunchCount()

            val resolvedDestination = if (launchCount == THIRD_LAUNCH_COUNT) {
                val session = sessionManager.getCurrentSession()
                when {
                    session == null -> LaunchDestination.AUTH
                    subscriptionRepository.hasActiveSubscription(session.uid) -> {
                        analytics.logEvent(
                            name = AnalyticsEvents.PAYWALL_SKIPPED_ACTIVE_SUBSCRIPTION,
                            properties = mapOf(
                                "uid" to session.uid,
                                "source" to "third_launch"
                            )
                        )
                        LaunchDestination.KITCHENS
                    }
                    else -> LaunchDestination.PAYWALL
                }
            } else {
                LaunchDestination.KITCHENS
            }

            Log.d("TiffinLaunch", "App launch count: $launchCount | initialScreen=$resolvedDestination")
            resolvedDestination
        }
    }

    LaunchedEffect(destination) {
        onLaunchResolved(destination)
    }

    SplashContent(modifier = modifier)
}

@Composable
private fun SplashContent(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    TiffinBoxIcon(
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Tiffin",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(20.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )
        }
    }
}

@Composable
private fun TiffinBoxIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.08f
        drawLine(
            color = tint,
            start = Offset(size.width * 0.34f, size.height * 0.22f),
            end = Offset(size.width * 0.66f, size.height * 0.22f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.34f, size.height * 0.22f),
            end = Offset(size.width * 0.34f, size.height * 0.34f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.66f, size.height * 0.22f),
            end = Offset(size.width * 0.66f, size.height * 0.34f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.2f, size.height * 0.34f),
            size = Size(size.width * 0.6f, size.height * 0.24f),
            cornerRadius = CornerRadius(size.minDimension * 0.08f, size.minDimension * 0.08f),
            style = Stroke(width = stroke)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.2f, size.height * 0.58f),
            size = Size(size.width * 0.6f, size.height * 0.24f),
            cornerRadius = CornerRadius(size.minDimension * 0.08f, size.minDimension * 0.08f),
            style = Stroke(width = stroke)
        )
    }
}

@Preview(name = "Splash (Light)", showBackground = true)
@Composable
private fun SplashLightPreview() {
    TiffinTheme(darkTheme = false) {
        SplashContent()
    }
}

@Preview(name = "Splash (Dark)", showBackground = true)
@Composable
private fun SplashDarkPreview() {
    TiffinTheme(darkTheme = true) {
        SplashContent()
    }
}
