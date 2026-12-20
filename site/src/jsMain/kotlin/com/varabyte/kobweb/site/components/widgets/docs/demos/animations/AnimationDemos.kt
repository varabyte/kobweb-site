package com.varabyte.kobweb.site.components.widgets.docs.demos.animations

import androidx.compose.runtime.*
import com.varabyte.kobweb.browser.dom.observers.IntersectionObserver
import com.varabyte.kobweb.compose.dom.disposableRef
import com.varabyte.kobweb.compose.css.AnimationIterationCount
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.UserSelect
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.components.forms.Button
import com.varabyte.kobweb.silk.components.icons.MoonIcon
import com.varabyte.kobweb.silk.components.icons.SunIcon
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.hover
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.palette.border
import com.varabyte.kobweb.silk.theme.colors.palette.toPalette
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Text

// These demos mirror the code samples in the "Animations" article. The dashed outline, labels, and replay buttons are
// only there to present each animation, so they are left out of the samples themselves.

val AnimationDemoContainerStyle = CssStyle.base {
    Modifier
        .border(1.px, LineStyle.Dashed, colorMode.toPalette().border)
        .padding(1.cssRem)
        .margin(bottom = 1.cssRem)
        .userSelect(UserSelect.None)
        .cursor(Cursor.Default)
}

val AnimationDemoItemStyle = CssStyle.base {
    Modifier
        .size(40.px)
        .backgroundColor(Colors.CornflowerBlue)
        .borderRadius(0.25.cssRem)
}

@Composable
private fun DemoContainer(content: @Composable () -> Unit) {
    Column(AnimationDemoContainerStyle.toModifier(), verticalArrangement = Arrangement.spacedBy(0.75.cssRem)) {
        content()
    }
}

@Composable
private fun DemoItem(modifier: Modifier = Modifier) {
    Box(AnimationDemoItemStyle.toModifier().then(modifier))
}

/** A labeled row, used by demos that compare several versions of the same animation. */
@Composable
private fun LabeledRow(label: String, content: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SpanText(label, Modifier.width(9.cssRem).flexShrink(0))
        content()
    }
}

/**
 * Restarts one-shot animations the first time they scroll into view, and again whenever the reader clicks "Replay".
 *
 * Otherwise, the animations would finish before a reader ever scrolled to them. Changing the key recreates the content,
 * which restarts any animations inside it.
 */
@Composable
private fun Replayable(content: @Composable () -> Unit) {
    var playCount by remember { mutableStateOf(0) }
    Column(
        verticalArrangement = Arrangement.spacedBy(0.75.cssRem),
        ref = disposableRef { element ->
            val observer = IntersectionObserver(
                IntersectionObserver.Options(thresholds = listOf(0.5))
            ) { entries, self ->
                if (entries.any { it.isIntersecting }) {
                    playCount++
                    self.disconnect()
                }
            }
            observer.observe(element)
            onDispose { observer.disconnect() }
        }
    ) {
        key(playCount) { content() }
        Button(onClick = { playCount++ }) { Text("Replay") }
    }
}

val ShiftRightKeyframes = Keyframes {
    from { Modifier.left(0.px) }
    to { Modifier.left(200.px) }
}

@Composable
fun ShiftRightDemo() {
    DemoContainer {
        DemoItem(
            Modifier
                .position(Position.Relative)
                .animation(ShiftRightKeyframes.toAnimation(
                    duration = 5.s,
                    iterationCount = AnimationIterationCount.Infinite
                ))
        )
    }
}

val JumpKeyframes = Keyframes {
    0.percent { Modifier.translateY(0.px) }
    30.percent { Modifier.translateY((-30).px) }
    50.percent { Modifier.translateY(0.px) }
    100.percent { Modifier.translateY(0.px) }
}

@Composable
fun JumpDemo() {
    DemoContainer {
        DemoItem(
            Modifier
                .margin(top = 30.px)
                .animation(JumpKeyframes.toAnimation(
                    duration = 1.5.s,
                    iterationCount = AnimationIterationCount.Infinite
                ))
        )
    }
}

val FadeInOutKeyframes = Keyframes {
    from { Modifier.opacity(0) }
    each(20.percent, 80.percent) { Modifier.opacity(1) }
    to { Modifier.opacity(0) }
}

@Composable
fun FadeInOutDemo() {
    DemoContainer {
        DemoItem(
            Modifier.animation(FadeInOutKeyframes.toAnimation(
                duration = 3.s,
                iterationCount = AnimationIterationCount.Infinite
            ))
        )
    }
}

val SlideKeyframes = Keyframes {
    from { Modifier.translateX(0.px) }
    to { Modifier.translateX(150.px) }
}

@Composable
fun AnimationDirectionDemo() {
    DemoContainer {
        listOf(
            "Normal" to AnimationDirection.Normal,
            "Reverse" to AnimationDirection.Reverse,
            "Alternate" to AnimationDirection.Alternate,
            "AlternateReverse" to AnimationDirection.AlternateReverse,
        ).forEach { (label, direction) ->
            LabeledRow(label) {
                DemoItem(
                    Modifier.animation(SlideKeyframes.toAnimation(
                        duration = 2.s,
                        direction = direction,
                        iterationCount = AnimationIterationCount.Infinite
                    ))
                )
            }
        }
    }
}

@Composable
fun AnimationTimingFunctionDemo() {
    DemoContainer {
        listOf(
            "Linear" to AnimationTimingFunction.Linear,
            "Ease" to AnimationTimingFunction.Ease,
            "EaseIn" to AnimationTimingFunction.EaseIn,
            "EaseOut" to AnimationTimingFunction.EaseOut,
            "EaseInOut" to AnimationTimingFunction.EaseInOut,
        ).forEach { (label, timingFunction) ->
            LabeledRow(label) {
                DemoItem(
                    Modifier.animation(SlideKeyframes.toAnimation(
                        duration = 2.s,
                        timingFunction = timingFunction,
                        direction = AnimationDirection.Alternate,
                        iterationCount = AnimationIterationCount.Infinite
                    ))
                )
            }
        }
    }
}

val FadeInUpKeyframes = Keyframes {
    from { Modifier.opacity(0).translateY(10.px) }
    to { Modifier.opacity(1).translateY(0.px) }
}

@Composable
fun StaggeredFadeInDemo() {
    DemoContainer {
        Replayable {
            Row(horizontalArrangement = Arrangement.spacedBy(0.5.cssRem)) {
                repeat(5) { i ->
                    DemoItem(
                        Modifier.animation(FadeInUpKeyframes.toAnimation(
                            duration = 0.5.s,
                            delay = (i * 0.25).s,
                            fillMode = AnimationFillMode.Backwards
                        ))
                    )
                }
            }
        }
    }
}

val PartialSlideKeyframes = Keyframes {
    from { Modifier.translateX(50.px) }
    to { Modifier.translateX(150.px) }
}

@Composable
fun AnimationFillModeDemo() {
    DemoContainer {
        Replayable {
            Column(verticalArrangement = Arrangement.spacedBy(0.75.cssRem)) {
                listOf(
                    "None" to AnimationFillMode.None,
                    "Backwards" to AnimationFillMode.Backwards,
                    "Forwards" to AnimationFillMode.Forwards,
                    "Both" to AnimationFillMode.Both,
                ).forEach { (label, fillMode) ->
                    LabeledRow(label) {
                        // Mark each box's resting position, so it's clear where a box snaps back to
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                Modifier
                                    .size(44.px)
                                    .border(2.px, LineStyle.Dashed, Colors.CornflowerBlue)
                                    .borderRadius(0.25.cssRem)
                                    .opacity(0.5)
                            )
                            DemoItem(
                                Modifier.animation(PartialSlideKeyframes.toAnimation(
                                    duration = 1.s,
                                    delay = 1.s,
                                    fillMode = fillMode
                                ))
                            )
                        }
                    }
                }
            }
        }
    }
}

val SpinKeyframes = Keyframes {
    from { Modifier.rotate(0.deg) }
    to { Modifier.rotate(360.deg) }
}

@Composable
fun PlayStateDemo() {
    DemoContainer {
        var paused by remember { mutableStateOf(false) }
        DemoItem(
            Modifier.animation(SpinKeyframes.toAnimation(
                duration = 2.s,
                timingFunction = AnimationTimingFunction.Linear,
                iterationCount = AnimationIterationCount.Infinite,
                playState = if (paused) AnimationPlayState.Paused else AnimationPlayState.Running
            ))
        )
        Button(onClick = { paused = !paused }) { Text(if (paused) "Resume" else "Pause") }
    }
}

val ColorCycleKeyframes = Keyframes {
    from { Modifier.backgroundColor(Colors.CornflowerBlue) }
    50.percent { Modifier.backgroundColor(Colors.MediumSeaGreen) }
    to { Modifier.backgroundColor(Colors.Orchid) }
}

@Composable
fun MultipleAnimationsDemo() {
    DemoContainer {
        DemoItem(
            Modifier.animation(
                SpinKeyframes.toAnimation(
                    duration = 2.s,
                    timingFunction = AnimationTimingFunction.Linear,
                    iterationCount = AnimationIterationCount.Infinite
                ),
                ColorCycleKeyframes.toAnimation(
                    duration = 3.s,
                    direction = AnimationDirection.Alternate,
                    iterationCount = AnimationIterationCount.Infinite
                )
            )
        )
    }
}

val WiggleKeyframes = Keyframes {
    from { Modifier.rotate((-10).deg) }
    to { Modifier.rotate(10.deg) }
}

val WiggleOnHoverStyle = CssStyle {
    hover {
        Modifier.animation(WiggleKeyframes.toAnimation(
            duration = 0.15.s,
            direction = AnimationDirection.Alternate,
            iterationCount = AnimationIterationCount.Infinite
        ))
    }
}

@Composable
fun WiggleOnHoverDemo() {
    DemoContainer {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(1.cssRem)) {
            DemoItem(WiggleOnHoverStyle.toModifier())
            SpanText("Hover over the box")
        }
    }
}

val PulseKeyframes = Keyframes {
    val pulseColor = if (colorMode.isLight) Colors.Purple else Colors.Cyan
    from { Modifier.backgroundColor(Colors.Transparent) }
    to { Modifier.backgroundColor(pulseColor) }
}

@Composable
fun PulseDemo() {
    DemoContainer {
        DemoItem(
            Modifier.animation(PulseKeyframes.toAnimation(
                duration = 1.s,
                direction = AnimationDirection.Alternate,
                iterationCount = AnimationIterationCount.Infinite
            ))
        )
        // Lets readers compare both versions of the keyframes without scrolling up to the site's own toggle
        var colorMode by ColorMode.currentState
        Button(onClick = { colorMode = colorMode.opposite }) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.5.cssRem)
            ) {
                when (colorMode) {
                    ColorMode.DARK -> SunIcon()
                    ColorMode.LIGHT -> MoonIcon()
                }
                Text("Toggle color mode")
            }
        }
    }
}
