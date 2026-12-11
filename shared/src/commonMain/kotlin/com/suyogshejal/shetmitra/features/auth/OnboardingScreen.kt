package com.suyogshejal.shetmitra.features.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.suyogshejal.shetmitra.core.design.components.buttons.PrimaryButton
import com.suyogshejal.shetmitra.core.design.components.buttons.TextButton
import com.suyogshejal.shetmitra.core.design.layout.CenteredMaxWidthContainer
import com.suyogshejal.shetmitra.core.design.theme.AppTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.onboarding_1_desc
import shetmitra.shared.generated.resources.onboarding_1_title
import shetmitra.shared.generated.resources.onboarding_2_desc
import shetmitra.shared.generated.resources.onboarding_2_title
import shetmitra.shared.generated.resources.onboarding_3_desc
import shetmitra.shared.generated.resources.onboarding_3_title
import shetmitra.shared.generated.resources.onboarding_get_started
import shetmitra.shared.generated.resources.onboarding_next
import shetmitra.shared.generated.resources.onboarding_skip

private data class OnboardingPage(
    val title: String,
    val description: String,
    val illustrationIndex: Int,
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.spacing
    val typography = AppTheme.typography
    val scope = rememberCoroutineScope()

    val pages = listOf(
        OnboardingPage(
            title = stringResource(Res.string.onboarding_1_title),
            description = stringResource(Res.string.onboarding_1_desc),
            illustrationIndex = 0,
        ),
        OnboardingPage(
            title = stringResource(Res.string.onboarding_2_title),
            description = stringResource(Res.string.onboarding_2_desc),
            illustrationIndex = 1,
        ),
        OnboardingPage(
            title = stringResource(Res.string.onboarding_3_title),
            description = stringResource(Res.string.onboarding_3_desc),
            illustrationIndex = 2,
        ),
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val isLastPage = pagerState.currentPage == pages.lastIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeContentPadding()
            .padding(spacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        CenteredMaxWidthContainer(maxWidth = 560.dp) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    if (!isLastPage) {
                        TextButton(
                            text = stringResource(Res.string.onboarding_skip),
                            onClick = onFinish,
                        )
                    } else {
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) { index ->
                    val page = pages[index]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = spacing.md),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        OnboardingIllustration(
                            index = page.illustrationIndex,
                            modifier = Modifier.size(180.dp),
                        )
                        Spacer(modifier = Modifier.height(spacing.xl))
                        Text(
                            text = page.title,
                            style = typography.headline,
                            color = colors.onBackground,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(spacing.md))
                        Text(
                            text = page.description,
                            style = typography.body,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.lg),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(pages.size) { index ->
                            val selected = pagerState.currentPage == index
                            val width by animateDpAsState(if (selected) 24.dp else 8.dp)
                            val dotColor by animateColorAsState(
                                if (selected) colors.primary else colors.outlineVariant
                            )
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(width)
                                    .clip(CircleShape)
                                    .background(dotColor),
                            )
                        }
                    }

                    PrimaryButton(
                        text = stringResource(
                            if (isLastPage) Res.string.onboarding_get_started else Res.string.onboarding_next
                        ),
                        onClick = {
                            if (isLastPage) {
                                onFinish()
                            } else {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        fullWidth = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingIllustration(
    index: Int,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = colors.surfaceContainer,
            cornerRadius = CornerRadius(w * 0.18f),
        )
        when (index) {
            0 -> {
                drawCircle(colors.primaryContainer, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.48f))
                drawArc(
                    color = colors.primary,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.2f, h * 0.55f),
                    size = Size(w * 0.6f, h * 0.3f),
                    style = Stroke(width = w * 0.04f, cap = StrokeCap.Round),
                )
            }
            1 -> {
                val barW = w * 0.12f
                drawRoundRect(colors.secondaryContainer, topLeft = Offset(w * 0.22f, h * 0.50f), size = Size(barW, h * 0.26f), cornerRadius = CornerRadius(8f))
                drawRoundRect(colors.secondary, topLeft = Offset(w * 0.44f, h * 0.36f), size = Size(barW, h * 0.40f), cornerRadius = CornerRadius(8f))
                drawRoundRect(colors.primary, topLeft = Offset(w * 0.66f, h * 0.24f), size = Size(barW, h * 0.52f), cornerRadius = CornerRadius(8f))
            }
            else -> {
                drawCircle(colors.primary, radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.46f), style = Stroke(width = w * 0.04f))
                drawLine(colors.secondary, Offset(w * 0.38f, h * 0.46f), Offset(w * 0.47f, h * 0.55f), w * 0.045f, StrokeCap.Round)
                drawLine(colors.secondary, Offset(w * 0.47f, h * 0.55f), Offset(w * 0.63f, h * 0.38f), w * 0.045f, StrokeCap.Round)
            }
        }
    }
}
