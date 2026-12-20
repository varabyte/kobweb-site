---
description: Declaring CSS keyframe animations in Kotlin using Silk.
imports:
  - com.varabyte.kobweb.site.components.widgets.docs.demos.animations.*
---

In CSS, animations work by letting you define keyframes in a stylesheet which you then reference, by name, in an
animation style. You can read more about them
[on the Mozilla docs site](https://developer.mozilla.org/en-US/docs/Web/CSS/CSS_Animations/Using_CSS_animations).

For example, here's the CSS for an animation of a sliding rectangle
([from this tutorial](https://www.w3schools.com/cssref/tryit.php?filename=trycss3_animation)):

```css
@keyframes shift-right {
  from {left: 0px;}
  to {left: 200px;}
}

div {
  width: 100px;
  height: 100px;
  background: cornflowerblue;
  position: relative;
  animation: shift-right 5s infinite;
}
```

Kobweb lets you define your keyframes in code by using a
[`Keyframes`](https://varabyte.github.io/kobweb/frontend/silk-foundation/com.varabyte.kobweb.silk.style.animation/-keyframes/index.html)
block:

```kotlin 1,12
val ShiftRightKeyframes = Keyframes {
    from { Modifier.left(0.px) }
    to { Modifier.left(200.px) }
}

// Later
Div(
    Modifier
        .size(100.px)
        .backgroundColor(Colors.CornflowerBlue)
        .position(Position.Relative)
        .animation(ShiftRightKeyframes.toAnimation(
            duration = 5.s,
            iterationCount = AnimationIterationCount.Infinite
        ))
        .toAttrs()
)
```

{{{ ShiftRightDemo }}}

> [!IMPORTANT]
> When you declare a `Keyframes` animation, it must be public. This is because code gets generated inside a `main.kt`
> file that needs to be able to access and register it.

You can then use the `toAnimation` method to convert your collection of keyframes into an animation that uses them,
which you can pass into the `Modifier.animation` modifier.

The name of the keyframes block is automatically derived from the property name (here, `ShiftRightKeyframes` is
converted into `"shift-right"`).

## Declaring keyframes

### Percentages

`from` and `to` are shorthand for the start and end of an animation. For finer control, you can declare keyframes at any
percentage of the way through:

```kotlin
val JumpKeyframes = Keyframes {
    0.percent { Modifier.translateY(0.px) }
    30.percent { Modifier.translateY((-30).px) }
    50.percent { Modifier.translateY(0.px) }
    100.percent { Modifier.translateY(0.px) }
}
```

Here, the element jumps up and lands within the first half of the animation, then rests for the second half before
jumping again:

{{{ JumpDemo }}}

> [!NOTE]
> `from` is the same as `0.percent`, and `to` is the same as `100.percent`. Use whichever reads better. You can also mix
> them within the same `Keyframes` block.

### Sharing a style across keyframes

If several keyframes share the same style, you can declare them together using `each`:

```kotlin
val FadeInOutKeyframes = Keyframes {
    from { Modifier.opacity(0) }
    each(20.percent, 80.percent) { Modifier.opacity(1) }
    to { Modifier.opacity(0) }
}
```

This fades the element in, holds it fully visible between 20% and 80%, and then fades it back out:

{{{ FadeInOutDemo }}}

## Configuring animations

The `toAnimation` method accepts a handful of optional parameters which let you configure how the animation plays. Each
one maps to an `animation-*` CSS property, so the
[Mozilla docs for `animation`](https://developer.mozilla.org/en-US/docs/Web/CSS/animation) are a great resource for more
details.

### Direction

The `direction` parameter controls whether the animation plays forward, backward, or alternates between the two:

```kotlin
val SlideKeyframes = Keyframes {
    from { Modifier.translateX(0.px) }
    to { Modifier.translateX(150.px) }
}

// Later
Box(
    Modifier.animation(SlideKeyframes.toAnimation(
        duration = 2.s,
        direction = AnimationDirection.Alternate,
        iterationCount = AnimationIterationCount.Infinite
    ))
)
```

Here's how each direction compares:

{{{ AnimationDirectionDemo }}}

### Timing function

The `timingFunction` parameter controls how an animation speeds up and slows down as it moves between keyframes:

```kotlin
Box(
    Modifier.animation(SlideKeyframes.toAnimation(
        duration = 2.s,
        timingFunction = AnimationTimingFunction.EaseInOut,
        direction = AnimationDirection.Alternate,
        iterationCount = AnimationIterationCount.Infinite
    ))
)
```

{{{ AnimationTimingFunctionDemo }}}

### Delay

The `delay` parameter postpones the start of an animation. This is useful for staggering a group of elements so they
animate one after another:

```kotlin
val FadeInUpKeyframes = Keyframes {
    from { Modifier.opacity(0).translateY(10.px) }
    to { Modifier.opacity(1).translateY(0.px) }
}

// Later
repeat(5) { i ->
    Box(
        Modifier.animation(FadeInUpKeyframes.toAnimation(
            duration = 0.5.s,
            delay = (i * 0.25).s,
            fillMode = AnimationFillMode.Backwards
        ))
    )
}
```

{{{ StaggeredFadeInDemo }}}

The `fillMode` parameter is explained in the next section. Here, without it, each box would be fully visible while
waiting out its delay, then suddenly vanish when its animation started.

### Fill mode

The `fillMode` parameter controls which styles apply to an element while its animation isn't running. By default, an
element uses its normal styles both before its animation starts and after it ends.

* `Backwards` applies the first keyframe's styles during the delay, before the animation starts.
* `Forwards` keeps the last keyframe's styles after the animation ends.
* `Both` does both.

For example, here's an animation that slides an element from 50px to 150px, after a one-second delay:

```kotlin
val PartialSlideKeyframes = Keyframes {
    from { Modifier.translateX(50.px) }
    to { Modifier.translateX(150.px) }
}

// Later
Box(
    Modifier.animation(PartialSlideKeyframes.toAnimation(
        duration = 1.s,
        delay = 1.s,
        fillMode = AnimationFillMode.Forwards
    ))
)
```

Here's how each fill mode compares. Watch where each box sits before its animation starts and after it ends:

{{{ AnimationFillModeDemo }}}

### Play state

The `playState` parameter lets you pause and resume an animation. Since `toAnimation` is called from inside a
composable, you can drive it from state:

```kotlin
val SpinKeyframes = Keyframes {
    from { Modifier.rotate(0.deg) }
    to { Modifier.rotate(360.deg) }
}

// Later
var paused by remember { mutableStateOf(false) }
Box(
    Modifier.animation(SpinKeyframes.toAnimation(
        duration = 2.s,
        timingFunction = AnimationTimingFunction.Linear,
        iterationCount = AnimationIterationCount.Infinite,
        playState = if (paused) AnimationPlayState.Paused else AnimationPlayState.Running
    ))
)
Button(onClick = { paused = !paused }) { Text(if (paused) "Resume" else "Pause") }
```

{{{ PlayStateDemo }}}

## Running multiple animations

`Modifier.animation` accepts more than one animation, which all run at the same time:

```kotlin
val ColorCycleKeyframes = Keyframes {
    from { Modifier.backgroundColor(Colors.CornflowerBlue) }
    50.percent { Modifier.backgroundColor(Colors.MediumSeaGreen) }
    to { Modifier.backgroundColor(Colors.Orchid) }
}

// Later
Box(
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
```

{{{ MultipleAnimationsDemo }}}

> [!CAUTION]
> If two animations change the same CSS property, they will fight over it, and only one will win. Here, it works
> because one animation changes the element's rotation while the other changes its color.

## Animations in CSS styles

You can also use animations inside a `CssStyle`. For example, this starts an animation only while the user hovers over
an element:

```kotlin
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
```

{{{ WiggleOnHoverDemo }}}

## Color-mode aware keyframes

Like `CssStyle` blocks, `Keyframes` blocks have access to a `colorMode` property, which you can use to change the
animation depending on whether the site is in light or dark mode:

```kotlin
val PulseKeyframes = Keyframes {
    val pulseColor = if (colorMode.isLight) Colors.Purple else Colors.Cyan
    from { Modifier.backgroundColor(Colors.Transparent) }
    to { Modifier.backgroundColor(pulseColor) }
}

// Later
Box(
    Modifier.animation(PulseKeyframes.toAnimation(
        duration = 1.s,
        direction = AnimationDirection.Alternate,
        iterationCount = AnimationIterationCount.Infinite
    ))
)
```

{{{ PulseDemo }}}
