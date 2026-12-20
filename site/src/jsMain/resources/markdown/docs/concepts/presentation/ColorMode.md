---
description: Supporting light and dark color modes in your site using Silk.
---

Silk supports light and dark color modes, represented by the
[`ColorMode`](https://varabyte.github.io/kobweb/frontend/silk-foundation/com.varabyte.kobweb.silk.theme.colors/-color-mode/index.html)
enum. You can read the current one via `ColorMode.current`, and any `CssStyle` block has a `colorMode` property you can
check ${DocsAside("Color-mode aware CSS styles", "css-style#color-mode-aware")}.

## Palettes

Silk defines a bunch of light and dark colors for all of its widgets, and if you'd like to re-use any of them in your
own widget, you can query them using `colorMode.toPalette()`:

```kotlin
val CustomStyle = CssStyle.base {
    Modifier.color(colorMode.toPalette().link.default)
}
```

`SilkTheme` contains very simple (e.g. black and white) defaults, but you can override them in
an `@InitSilk` method, perhaps to something that is more brand-aware:

```kotlin
// Assume a bunch of color constants (e.g. BRAND_LIGHT_COLOR) are defined somewhere

@InitSilk
fun overrideSilkTheme(ctx: InitSilkContext) {
  ctx.theme.palettes.light.background = BRAND_LIGHT_BACKGROUND
  ctx.theme.palettes.light.color = BRAND_LIGHT_COLOR
  ctx.theme.palettes.dark.background = BRAND_DARK_BACKGROUND
  ctx.theme.palettes.dark.color = BRAND_DARK_COLOR
}
```

## Initial color mode

By default, Kobweb will initialize your site's color mode to `ColorMode.LIGHT`.

However, you can control this by setting the `initialColorMode` property in an `@InitSilk` method:

```kotlin
@InitSilk
fun setInitialColorMode(ctx: InitSilkContext) {
    ctx.config.initialColorMode = ColorMode.DARK
}
```

If you'd like to respect the user's system preferences, you can set `initialColorMode` to `ColorMode.systemPreference`:

```kotlin
@InitSilk
fun setInitialColorMode(ctx: InitSilkContext) {
    ctx.config.initialColorMode = ColorMode.systemPreference
}
```

## Persisting color-mode preference

If you support toggling the site's color mode, you are encouraged to save the user's last chosen setting into local
storage and then restore it if the user revisits your site later.

The restoration will happen in your `@InitSilk` block, while the code to save the color mode should happen in your root
`@App` composable ${DocsAside("Application Root", "/docs/concepts/foundation/application-root")}:

```kotlin 3-4,11-14 "AppEntry.kt"
@InitSilk
fun setInitialColorMode(ctx: InitSilkContext) {
    ctx.config.initialColorMode =
      ColorMode.loadFromLocalStorage() ?: ColorMode.systemPreference
}

@App
@Composable
fun AppEntry(content: @Composable () -> Unit) {
  SilkApp {
    val colorMode = ColorMode.current
    LaunchedEffect(colorMode) {
        colorMode.saveToLocalStorage()
    }

    /* ... */
  }
}
```
