---
description: Typed CSS style blocks and variants, the pattern Silk uses to style its widgets.
---

${DocsLink("Basic CSS style blocks", "css-style")} define a miscellaneous assortment of CSS style properties.

However, there is a way to define *typed* CSS style blocks. Typed styles allow you to generate typed _variants_ from
them. A variant is a collection of style tweaks layered on top of a base style, essentially. You cannot use a variant
generated from one typed CSS style block with a different one of another type.

This typed CSS style is called a *component style* because the pattern is effective for (and was in fact designed for)
defining widget components. It is the standard pattern that Silk uses for every single one of its widgets.

To declare one, you first create a marker interface that implements
[`ComponentKind`](https://varabyte.github.io/kobweb/frontend/silk-foundation/com.varabyte.kobweb.silk.style/-component-kind/index.html)
and then specify that as a type for your `CssStyle` declaration block. By convention, their names (minus their
suffixes) should match.

For example, if Silk didn't provide its own button widget, here's how you would start to define your own:

```kotlin
sealed interface ButtonKind : ComponentKind
val ButtonStyle = CssStyle<ButtonKind> { /* ... */ }
```

Notice two points about our interface declaration:

1. It is marked `sealed`. This is technically not necessary to do, but we recommend it as a way to express your
   intention that no one else is ever supposed to subclass it further.
2. The interface is empty. It is just a marker interface, useful only in enforcing typing for variants. This is
   discussed more in the next section.

## Component variants

The power of component styles is they can generate *component variants*. A variant is a
[`CssStyleVariant`](https://varabyte.github.io/kobweb/frontend/silk-foundation/com.varabyte.kobweb.silk.style/-css-style-variant/index.html),
typed by the same `ComponentKind` as the style that created it.

Create one using the `addVariant` method:

```kotlin 3,4
val ButtonStyle = CssStyle<ButtonKind> { /* ... */ }

val OutlinedButtonVariant: CssStyleVariant<ButtonKind> =
    ButtonStyle.addVariant { /* ... */ }
```

> [!NOTE]
> The recommended naming convention for variants is to take their associated style and use its name as a suffix plus the
> word "Variant", e.g. `ButtonStyle` → `OutlinedButtonVariant` and `TextStyle` → `EmphasizedTextVariant`.

> [!IMPORTANT]
> Like any `CssStyle`, your `CssStyleVariant` must be public. This is for the same reason: because code gets generated
> inside a `main.kt` file by the Kobweb Gradle plugin, and that code needs to be able to access your variant in order to
> register it.
>
> You can technically make a variant private if you add a bit of boilerplate to handle the registration yourself:
>
> ```kotlin
> @Suppress("PRIVATE_CSS_STYLE_VARIANT")
> private val ExampleCustomVariant = ButtonStyle.addVariant { /*...*/ }
> // Or use a leading underscore to automatically suppress the warning
> private val _ExampleCustomVariant = ButtonStyle.addVariant { /*...*/ }
>
> @InitSilk
> fun registerPrivateVariant(ctx: InitSilkContext) {
>   // When registering variants, using a leading dash will automatically prepend
>   // the base style name. Here, "button-example".
>   ctx.theme.registerVariant("-example", ExampleCustomVariant)
> }
> ```
>
> However, you are encouraged to keep your variants public and let the Kobweb Gradle plugin handle everything for you.

The idea behind component variants is that they give the widget author power to define a base style along with one or
more common tweaks that users might want to apply on top of it. (And even if a widget author doesn't provide any
variants for the style, any user can always define their own in their own codebase.)

Let's revisit the button style example, bringing everything together.

```kotlin
sealed interface ButtonKind : ComponentKind

// Note: Creates a CSS style called "button"
val ButtonStyle = CssStyle<ButtonKind> { /* ... */ }

// Note: Creates a CSS style called "button-outlined"
val OutlinedButtonVariant = ButtonStyle.addVariant { /* ... */ }

// Note: Creates a CSS style called "button-inverted"
val InvertedButtonVariant = ButtonStyle.addVariant { /* ... */ }
```

When used with a component style, the `toModifier()` method optionally takes a variant parameter. When a variant is
passed in, both styles will be applied -- the base style followed by the variant style.

For example, `ButtonStyle.toModifier(OutlinedButtonVariant)` applies the main button style first followed by some
additional outline styling.

You can annotate style variants with the `@CssName` annotation, exactly like you can with `CssStyle`. Using a leading
dash will automatically prepend the base style name. For example:

```kotlin
// Creates a CSS style called "custom-name"
@CssName("custom-name")
val OutlinedButtonVariant = ButtonStyle.addVariant { /* ... */ }

// Creates a CSS style called "button-custom-name"
@CssName("-custom-name")
val InvertedButtonVariant = ButtonStyle.addVariant { /* ... */ } 
```

### `addVariantBase`

Like `CssStyle.base`, variants that don't need to support additional selectors can use `addVariantBase` instead to
slightly simplify their declaration:

```kotlin "Before"
val HighlightedCustomVariant = CustomStyle.addVariant {
    base {
        Modifier.backgroundColor(Colors.Green)
    }
}
```
```kotlin "After"
val HighlightedCustomVariant = CustomStyle.addVariantBase {
    Modifier.backgroundColor(Colors.Green)
}
```

### Combining variants

Variants of the same style can be combined using `then`, just like modifiers. This is useful when each variant handles
a separate concern:

```kotlin
// A link that is neither underlined nor colored
Link("/", "Home", variant = UndecoratedLinkVariant.then(UncoloredLinkVariant))
```

There's also `thenIf` and `thenUnless`, for adding a variant conditionally.

## Silk widget conventions

Silk always uses component styles when defining its widgets. The full pattern looks like this (which you can imitate in
your own project if you define your own widgets):

```kotlin 1,3,8,11
sealed interface CustomWidgetKind : ComponentKind

val CustomWidgetStyle = CssStyle<CustomWidgetKind> { /* ... */ }

@Composable
fun CustomWidget(
    modifier: Modifier = Modifier,
    variant: CssStyleVariant<CustomWidgetKind>? = null,
    @Composable content: () -> Unit
) {
    val finalModifier = CustomWidgetStyle.toModifier(variant).then(modifier)
    /* ... */
}
```

In other words:
* we define a composable widget method.
* it takes a `Modifier` as the first parameter that takes a default value.
* this is followed by a `CssStyleVariant` parameter (typed to your specific `ComponentKind` implementation).
* inside your widget, we apply the modifiers in order of: base style, then passed in variant, then passed in modifier.
* the last parameter is a `@Composable` content lambda parameter (unless this widget doesn't support custom content).

A caller can call a widget one of several ways:

```kotlin "Approach #1: Use default styling"
CustomWidget { /* ... */ }
```
```kotlin "Approach #2: Tweak default styling with a variant"
CustomWidget(variant = TransparentWidgetVariant) { /* ... */ }
```
```kotlin "Approach #3: Tweak default styling with inline overrides"
CustomWidget(Modifier.backgroundColor(Colors.Blue)) { /* ... */ }
```
```kotlin "Approach #4: Tweak default styling with both a variant and inline overrides"
// Inline overrides take precedence over variants
CustomWidget(
  Modifier.backgroundColor(Colors.Blue),
  variant = TransparentWidgetVariant
) { /* ... */ }
```

As you can see, this approach is very flexible and gives users lots of power.

## Globally changing Silk widget styles

Normally, if you want to tweak a Silk widget's style in select locations within your site, you just create a variant
from that style:

```kotlin
val TweakedButtonVariant = ButtonStyle.addVariantBase { /* ... */ }

// Later...
Button(variant = TweakedButtonVariant) { /* ... */ }
```

But what if you want to globally change the look and feel of a widget across your entire site?

You could of course create your own composable which wraps some underlying composable with its own new style, e.g.
`MyButton` which defines its own `MyButtonStyle` that internally delegates to `Button`. However, you'd have to be
careful to make sure all new developers who add code to your site know to use `MyButton` instead of `Button` directly.

Silk provides another way, allowing you to modify any of its declared styles and/or variants in place.

You can do this via an `@InitSilk` method. The context parameter provides the `theme` property, which exposes the
following family of methods allowing you to rewrite all styles and variants:

```kotlin
@InitSilk
fun replaceStylesAndOrVariants(ctx: InitSilkContext) {
  ctx.theme.replaceStyle(SomeStyle) { /* ... */ }
  ctx.theme.replaceVariant(SomeVariant) { /* ... */ }
  ctx.theme.modifyStyle(SomeStyle) { /* ... */ }
  ctx.theme.modifyVariant(SomeVariant) { /* ... */ }
}
```

> [!NOTE]
> Technically, you can use these methods with your own site's declared styles and variants as well, but there should be
> no reason to do so since you can just go to the source and change those values directly. However, this can still be
> useful if you're using a third-party Kobweb library that provides its own styles and/or variants.

Use the `replace` versions if you want to define a whole new set of CSS rules from scratch, or use the `modify` versions
to layer additional changes on top of what's already there.

> [!CAUTION]
> Using `replace` on some of the more complex Silk styles can be tricky, and you may want to familiarize yourself with
> the details of how those widgets are implemented before attempting to do so. Additionally, once you replace a style
> in your site, you will be opting-out of any future improvements to that style that may be made in future versions of
> Silk.

Here's a real example taken from a site that always wants its horizontal dividers to fill max width. It uses the
`modify` method (and not the `replace` method), which is generally recommended as it is less likely to break in the
future:

```kotlin
@InitSilk
fun makeHorizontalDividersFillWidth(ctx: InitSilkContext) {
  ctx.theme.modifyStyleBase(HorizontalDividerStyle) {
    Modifier.fillMaxWidth()
  }
}
```
