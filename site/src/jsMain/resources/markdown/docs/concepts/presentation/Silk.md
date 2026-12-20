---
description: An overview of Silk, Kobweb's UI layer.
---

Silk is a UI layer included with Kobweb and built upon Compose HTML.

While Compose HTML requires you to understand underlying HTML / CSS concepts, Silk attempts to abstract some of that
away, providing an API more akin to what you might experience developing a Compose app on Android or Desktop. Less
"attrs, classes, and stylesheets" and more "widgets, variants, and styles declared in Kotlin".

Silk builds on Kobweb's ${DocsLink("layout widgets", "layout-building-blocks")} (`Box`, `Row`, and `Column`),
but those aren't part of Silk itself.

We consider Silk a pretty important part of the Kobweb experience, but it's worth pointing out that it's designed as an
optional component. You can absolutely use Kobweb without Silk. (You can also
${DocsLink("use Silk without Kobweb", "#using-silk-without-kobweb")}!)

You can also interleave Silk and Compose HTML components easily (as Silk is just composing them itself).

## Silk core and Silk widgets

Silk is split into two layers.

The core, provided by the `silk-foundation` artifact, is a general-purpose styling layer. It lets you declare CSS styles
in Kotlin, adapt them to screen sizes and light / dark color modes, define animations, and restyle HTML elements across
your whole site. These features are covered in followup articles.

Silk widgets are a library of UI components built on top of the core, such as buttons, inputs, tabs, tooltips, and
popups. Most of them live in the `silk-widgets` artifact, which doesn't depend on Kobweb, while the few that need Kobweb
(such as `Link`) live in `silk-widgets-kobweb`.

Earlier we mentioned it is possible to use Kobweb without Silk. But you can also use Kobweb _with_ the Silk core but
without Silk widgets. This could be useful, for example, if you want to use some third-party widgets library, while
still being able to wrap them using Silk's styling features.

## `@InitSilk` methods

You can annotate a method with `@InitSilk`, which will be called when your site starts up.

This method must take a single
[`InitSilkContext`](https://varabyte.github.io/kobweb/frontend/silk-foundation/com.varabyte.kobweb.silk.init/-init-silk-context/index.html)
parameter. A context contains various properties that allow adjusting Silk defaults. We will cover examples of this in followup articles.

```kotlin
@InitSilk
fun initSilk(ctx: InitSilkContext) {
  /* ... */
}
```

> [!TIP]
> The names of your `@InitSilk` methods don't matter, as long as they're public, take a single `InitSilkContext`
> parameter, and don't collide with another method of the same name. You are encouraged to choose a name for readability
> purposes.
>
> You can define as many `@InitSilk` methods as you want, so feel free to break them up into relevant, clearly named
> pieces, instead of declaring a single, monolithic, generically named `fun initSilk(ctx)` method that does everything.
>
> Just be sure you're OK with them being called in any order, as no particular call order is guaranteed.

## Using Silk without Kobweb

Silk doesn't depend on Kobweb, so you can add it to a plain Compose HTML project. This can be useful if you have an
existing project that can't easily be ported to Kobweb, but you still want Silk's styling features, color mode support,
or widgets. Depend on `silk-foundation` for the core, or `silk-widgets` if you want the widgets too.

Normally, the Kobweb Gradle plugin sets Silk up for you. Without it, you need to do that yourself inside your
`renderComposable` block:

```kotlin
fun main() {
    renderComposable(rootElementId = "root") {
        KobwebComposeStyles() // Needed if you use `Box`, `Row`, `Column`, etc.
        SilkFoundationStyles(initSilk = { ctx ->
            initSilkWidgets(ctx) // Needed if you use Silk widgets
        })
        ColorModeAware()
        DeferringHost { // Needed if you use `Deferred`, or widgets that use it, like tooltips
            /* ... your content here ... */
        }
    }
}
```

The `initSilk` lambda takes the place of `@InitSilk` methods, so anything you'd normally do in one (such as tweaking
palette colors or setting the initial color mode) goes there instead.

Styles and animations are covered in followup articles, but for now, just note that the Kobweb Gradle plugin also finds
and registers the styles and animations declared in your project. Without it, you have to register them yourself in the
`initSilk` lambda:

```kotlin
val CustomStyle = CssStyle { /* ... */ }
val FlashingButtonVariant = ButtonStyle.addVariant { /* ... */ }
val BounceKeyframes = Keyframes { /* ... */ }

SilkFoundationStyles(initSilk = { ctx ->
    initSilkWidgets(ctx)
    ctx.theme.registerStyle("custom", CustomStyle)
    // Not a typo! `registerVariant` supports a leading dash to indicate a suffix.
    ctx.theme.registerVariant("-flashing", FlashingButtonVariant)
    ctx.theme.registerKeyframes("bounce", BounceKeyframes)
})
```
