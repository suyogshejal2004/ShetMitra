package com.suyogshejal.shetmitra.features.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.auth.AuthError
import com.suyogshejal.shetmitra.core.design.components.buttons.OutlinedButton
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.feedback.ErrorMessage
import com.suyogshejal.shetmitra.core.design.components.loading.StandardLoadingIndicator
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.action_retry
import shetmitra.shared.generated.resources.app_name
import shetmitra.shared.generated.resources.app_tagline
import shetmitra.shared.generated.resources.auth_offline_guest_cta
import shetmitra.shared.generated.resources.splash_restore_failed
import shetmitra.shared.generated.resources.splash_restoring_session

@Composable
fun SplashScreen(
    error: AuthError?,
    onRetry: () -> Unit,
    onContinueOfflineGuest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography

    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeContentPadding()
            .padding(spacing.xl),
        contentAlignment = Alignment.Center,
    ) {
        CenteredMaxWidthContainer(maxWidth = 440.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(entrance.value)
                    .scale(0.92f + (0.08f * entrance.value)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                BrandMark(modifier = Modifier.size(88.dp))
                Text(
                    text = stringResource(Res.string.app_name),
                    style = typography.display,
                    color = colors.onBackground,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.app_tagline),
                    style = typography.body,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(spacing.lg))

                if (error == null) {
                    StandardLoadingIndicator(
                        label = stringResource(Res.string.splash_restoring_session),
                    )
                } else {
                    ErrorMessage(message = stringResource(Res.string.splash_restore_failed))
                    PrimaryButton(
                        text = stringResource(Res.string.action_retry),
                        onClick = onRetry,
                        fullWidth = true,
                    )
                    OutlinedButton(
                        text = stringResource(Res.string.auth_offline_guest_cta),
                        onClick = onContinueOfflineGuest,
                        fullWidth = true,
                    )
                }
            }
        }
    }
}

@Composable
fun BrandMark(modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            color = colors.primaryContainer,
            radius = w * 0.48f,
        )
        drawCircle(
            color = colors.primary,
            radius = w * 0.44f,
            style = Stroke(width = w * 0.035f),
        )
        val leafPath = Path().apply {
            moveTo(w * 0.5f, h * 0.22f)
            quadraticTo(w * 0.78f, h * 0.36f, w * 0.5f, h * 0.74f)
            quadraticTo(w * 0.22f, h * 0.36f, w * 0.5f, h * 0.22f)
        }
        drawPath(path = leafPath, color = colors.primary)
        drawLine(
            color = colors.secondary,
            start = Offset(w * 0.5f, h * 0.34f),
            end = Offset(w * 0.5f, h * 0.80f),
            strokeWidth = w * 0.04f,
            cap = StrokeCap.Round,
        )
    }
}
