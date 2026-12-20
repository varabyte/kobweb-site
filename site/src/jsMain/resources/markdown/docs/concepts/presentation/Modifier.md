---
description: Using Kobweb's Modifier class to style HTML elements, similar to Jetpack Compose.
---

Kobweb introduces the
[`Modifier`](https://varabyte.github.io/kobweb/frontend/kobweb-compose/com.varabyte.kobweb.compose.ui/-modifier/index.html)
class, in order to provide an experience similar to what you find in Jetpack Compose.
(You can read [more about them here](https://developer.android.com/jetpack/compose/modifiers) if you're unfamiliar with
the concept).

In the world of Compose HTML, you can think of a `Modifier` as a wrapper on top of CSS styles and *some* attributes.

> [!IMPORTANT]
> Please refer to official documentation if you are not familiar with
> HTML [attributes](https://developer.mozilla.org/en-US/docs/Web/HTML/Attributes)
> and/or [styles](https://developer.mozilla.org/en-US/docs/Web/HTML/Element/style).

So this:

```kotlin
Modifier
    .backgroundColor(Colors.Red)
    .color(Colors.Green)
    .padding(200.px)
```

when passed into a widget provided by Kobweb, like `Box`:

```kotlin
Box(
  Modifier
      .backgroundColor(Colors.Red)
      .color(Colors.Green)
      .padding(200.px)
) {
    /* ... */
}
```

would generate HTML equivalent to: 

```html
<div style="background:red;color:green;padding:200px">
   <!-- ... -->
</div>
```

## Chaining

Like in Jetpack Compose, modifiers can be chained together using the `then` method:

```kotlin
val SIZE_MODIFIER = Modifier.size(50.px)
val SPACING_MODIFIER = Modifier.margin(10.px).padding(20.px)
val COLOR_MODIFIER = Modifier.backgroundColor(Colors.Magenta)

val SIZE_AND_SPACING_MODIFIER = SIZE_MODIFIER.then(SPACING_MODIFIER)
val SIZE_AND_COLOR_MODIFIER = SIZE_MODIFIER.then(COLOR_MODIFIER)
```

Since modifiers are immutable, you can reuse and combine them fearlessly.

## Conditional modifiers

To add a modifier only when some condition holds, use `thenIf` (or its opposite, `thenUnless`) instead of breaking up
your chain:

```kotlin
Box(
    Modifier
        .padding(10.px)
        .thenIf(isSelected, Modifier.border(2.px, LineStyle.Solid, Colors.Blue))
)
```

There's also `thenIfNotNull`, which builds a modifier from a value only when that value isn't null:

```kotlin
Modifier.thenIfNotNull(highlightColor) { color -> Modifier.backgroundColor(color) }
```

## `toAttrs`

`Modifier` is a Kobweb concept, but Compose HTML doesn't know anything about it. It works with a concept called
`AttrsScope` for declaring attributes and styles.

Therefore, if you have a `Modifier` that you want to pass into a Compose HTML element, you can convert it to an
`AttrsScope` using the `toAttrs` method:

```kotlin
val SOME_STYLE_MODIFIER = Modifier.size(100.px).backgroundColor(Colors.Red)

Div(SOME_STYLE_MODIFIER.toAttrs()) {
    /* ... */
}
```

You can additionally pass in a callback to `toAttrs` which lets you modify the final `AttrsScope`, typed to the current
element:

```kotlin
Div(SOME_STYLE_MODIFIER.toAttrs {
    // this is AttrsScope<HTMLDivElement>
})
```

For example, you could use this when working with the Compose HTML `Input` composable to add input-specific attributes:

```kotlin 9-14
private val LARGE_INPUT_MODIFIER = /* ... */

@Composable
fun LargeInput(name: String, placeholder: String) {
    var text by remember { mutableSetOf("") }
    Input(
        InputType.Text,
        attrs = LARGE_INPUT_MODIFIER
            .toAttrs {
                // this is AttrsScope<HTMLInputElement>
                placeholder(placeholder)
                name(name)
                onChange { text = it.value }
            }
    )
}
```

## `attrsModifier` and `styleModifier`

There are a bunch of modifier extensions (and they're growing) provided by Kobweb, like `background`, `color`, and
`padding` above. But there are also two escape hatches anytime you run into a modifier that's missing:
`attrsModifier` and `styleModifier`.

At this point, you are interacting with Compose HTML, one layer underneath Kobweb.

Using them looks like this:

```kotlin
// Modify attributes of an element tag
// e.g. the "a", "b", and "c" in <tag a="..." b="..." c="..." />
Modifier.attrsModifier {
    id("example")
}
```
```kotlin
// Modify styles of an element tag
// e.g. the "x", "y", and "z" in `<tag style="x:...;y:...;z:..." />
Modifier.styleModifier {
    width(100.percent)
    height(50.percent)
}
```

Note that `style` itself is an attribute, so you can even define styles in an `attrsModifier`:

```kotlin
Modifier.attrsModifier {
    id("example")
    style {
        width(100.percent)
        height(50.percent)
    }
}
```
but in the above case, you are encouraged to use a `styleModifier` instead for simplicity.

## `attr` and `property`

In the occasional (and hopefully rare!) case where Kobweb doesn't provide a modifier and Compose HTML doesn't provide
the attribute or style support you need, you can use `attrsModifier` plus the `attr` method or `styleModifier` plus the
`property` method. This escape hatch within an escape hatch allows you to provide any custom value you need.

The above cases can be rewritten as:

```kotlin
Modifier.attrsModifier {
    attr("id", "example")
}
```
```kotlin
Modifier.styleModifier {
    property("width", 100.percent)
    // Or even raw CSS:
    // property("width", "100%")
    property("height", 50.percent)
}
```

Finally, note that styles are, by the design of CSS, applicable to any element, while attributes are often tied to
specific ones. For example, the `id` attribute can be applied to any element, but `href` can only be applied to an `a`
tag. Since modifiers don't have context of which element they're being passed into, Kobweb only aims to provide
attribute modifiers for [global attributes](https://developer.mozilla.org/en-US/docs/Web/HTML/Global_attributes)
(e.g. `Modifier.id("example")`) and no others.

If you ever end up needing to use `styleModifier { property(key, value) }` in your own codebase, consider
${DocsLink("letting us know", "/docs/community/submitting-issues-and-feedback")}
so that we can add the missing style modifier to the framework.

At the very least, you are encouraged to define your own extension method to create your own type-safe style modifier:

```kotlin
fun Modifier.someMissingStyle() = styleModifier {
    property("some-missing-style", "value")
}
```
