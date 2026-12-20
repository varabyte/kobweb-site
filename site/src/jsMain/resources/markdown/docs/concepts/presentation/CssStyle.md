---
description: Declaring CSS style blocks in Kotlin using Silk.
title: CssStyle
---

With Silk, you can define a style block. This lets you declare
${DocsLink("modifiers", "styling-html-elements#modifier")} that will ultimately get embedded into a CSS stylesheet.

You do this using the
[`CssStyle`](https://varabyte.github.io/kobweb/frontend/silk-foundation/com.varabyte.kobweb.silk.style/-css-style/index.html)
function and putting your modifier in the `base` block:

```kotlin
val CustomStyle = CssStyle {
    base {
        Modifier.background(Colors.Red)
    }
}
```

We'll discuss what this `base` block is in the next section, so don't worry about it for the moment.

You can convert any such `CssStyle` into a `Modifier` by using its `toModifier()` method (e.g.
`CustomStyle.toModifier()`). At this point, you can pass it into any composable which takes a `Modifier` parameter:

```kotlin "CssStyle.toModifier (becomes a stylesheet entry)"
Box(CustomStyle.toModifier()) { /* ... */ }
```
```kotlin "Passing in modifiers directly (becomes an inline style)"
Box(Modifier.backgroundColor(Colors.Red)) { /* ... */ }
```

> [!IMPORTANT]
> When you declare a `CssStyle`, it must be public. This is because code gets generated inside a `main.kt` file by
> the Kobweb Gradle plugin, and that code needs to be able to access your style in order to register it.
>
> In general, it's a good idea to think of styles as global anyway, since technically they all live in a globally
> applied stylesheet, and you have to make sure that the style name is unique across your whole application.
>
> You can technically make a style private if you add a bit of boilerplate to handle the registration yourself:
>
> ```kotlin
> @Suppress("PRIVATE_CSS_STYLE")
> private val ExampleCustomStyle = CssStyle { /* ... */ }
> // Or use a leading underscore to automatically suppress the warning
> private val _ExampleOtherCustomStyle = CssStyle { /* ... */ }
>
> @InitSilk
> fun registerPrivateStyle(ctx: InitSilkContext) {
>   // When registering directly, names must be provided manually
>   ctx.theme.registerStyle("example-custom", ExampleCustomStyle)
>   ctx.theme.registerStyle("example-other-custom", _ExampleOtherCustomStyle)
> }
> ```
>
> However, you are encouraged to keep your styles public and let the Kobweb Gradle plugin handle everything for you.

## Additional selectors

So, what's up with the `base` block?

True, it looks a bit verbose on its own. However, you can define additional selector blocks that take effect
conditionally. The base style will always apply first, but then any additional styles will be applied based on the
specific selector's rules.

> [!CAUTION]
> Order matters when defining additional selectors, especially if multiple selectors are applicable at the same time.

Here, we create a style which is red by default but green when the mouse hovers over it:

```kotlin
val CustomStyle = CssStyle {
    base {
        Modifier.color(Colors.Red)
    }

    hover {
        Modifier.color(Colors.Green)
    }
}
```

Kobweb provides a bunch of standard selectors for you for convenience, but for those who are CSS-savvy, you can always
define the CSS rule directly to enable more complex combinations or selectors that Kobweb hasn't added yet.

For example, this is identical to the above style definition:

```kotlin
val CustomStyle = CssStyle {
    base {
        Modifier.color(Colors.Red)
    }

    cssRule(":hover") {
        Modifier.color(Colors.Green)
    }
}
```

## CssStyle name

The Kobweb Gradle plugin automatically detects your `CssStyle` properties and generates a name for it for you, derived
from the property name itself but
using [Kebab Case](https://www.freecodecamp.org/news/snake-case-vs-camel-case-vs-pascal-case-vs-kebab-case-whats-the-difference/#kebab-case).

For example, if you write `val TitleTextStyle = CssStyle { ... }`, its name will be `title-text`.

You usually won't need to care about this name, but if you inspect the DOM using browser devtools, you'll see it there.

If you need to set a name manually, you can use the `CssName` annotation to override the default name:

```kotlin
@CssName("my-custom-name")
val CustomStyle = CssStyle {
    base {
        Modifier.background(Colors.Red)
    }
}
```

## Concise CssStyle format

A large number of `CssStyle` blocks only contain the `base` method, so Kobweb provides a convenience syntax for that
common case:

```kotlin
val CustomStyle = CssStyle.base {
    Modifier.background(Colors.Red)
}
```

You can easily break the `base` block out later if you find yourself needing to
support ${DocsLink("additional selectors", "#additional-selectors")}. 

## Breakpoints

There's a feature in the world of responsive HTML / CSS design called breakpoints, which confusingly have nothing to do
with debugging breakpoints. Rather, they specify size boundaries for your site when styles change. This is how sites
present content differently on mobile vs. tablet vs. desktop.

Kobweb provides five breakpoint sizes you can use for your project, which, including using no breakpoint size at all,
gives you six buckets you can work with when designing your site:

* no breakpoint - mobile (and larger)
* sm - tablets (and larger)
* md - desktops (and larger)
* lg - widescreen (and larger)
* xl - ultra widescreen (and larger)
* xxl - super ultra widescreen (and larger)

You can change the default values of breakpoints for your site by adding
an `@InitSilk` method to your code and setting `ctx.theme.breakpoints`:

```kotlin
@InitSilk
fun initializeBreakpoints(ctx: InitSilkContext) {
    ctx.theme.breakpoints = BreakpointSizes(
        // Assuming <body> font-size is set to its default 16px...
        sm = 30.cssRem, // 480px+
        md = 48.cssRem, // 768px+
        lg = 62.cssRem, // 992px+ 
        xl = 80.cssRem, // 1280px+
        xxl = 96.cssRem, // 1536px+
    )
}
```

To reference a breakpoint in a `CssStyle`, just invoke it:

```kotlin
val CustomStyle = CssStyle {
    base {
        Modifier.fontSize(24.px)
    }

    Breakpoint.MD {
        Modifier.fontSize(32.px)
    }
}
```

> [!TIP]
> When testing your breakpoint-conditional styles, you should be aware that browser dev tools let you simulate window
> dimensions to see how your site looks at different sizes. For example, on Chrome, you can follow these instructions:
> https://developer.chrome.com/docs/devtools/device-mode

You can also specify that a style should only apply to a specific range of breakpoints using Kotlin range operators:

```kotlin
val CustomStyle = CssStyle {
    Breakpoint.MD { Modifier.fontSize(32.px) }

    // The following three approaches have the same effect,
    // ensuring their style is only active in mobile / tablet modes.

    // Option 1: exclusive upper bound
    (Breakpoint.ZERO ..< Breakpoint.MD) { Modifier.fontSize(24.px) }

    // Option 2: using `until` for `..<`
    (Breakpoint.ZERO until Breakpoint.MD) { Modifier.fontSize(24.px)  }

    // Option 3: inclusive upper bound
    (Breakpoint.ZERO .. Breakpoint.SM) { Modifier.fontSize(24.px) }
}
```

If you aren't a fan of needing to wrap the breakpoint range expression with parentheses, the `between` method is
provided as well, which is otherwise identical to the `..<` range operator:

```kotlin
val CustomStyle = CssStyle {
    // Style active in mobile / tablet modes
    between(Breakpoint.ZERO, Breakpoint.MD) { /* ... */ }
}
```

Finally, if the first breakpoint in your range is `Breakpoint.ZERO`, you can shorten your expression by using the
`until` method instead:

```kotlin
val CustomStyle = CssStyle {
    // Style active in mobile / tablet modes
    until(Breakpoint.MD) { /* ... */ }
}
```

In fact, you can think of `until` as the inverse to declaring a normal breakpoint. In other words,
`until(Breakpoint.MD) { ... }` means all breakpoint sizes *up to* the medium size, while `Breakpoint.MD { ... }` means
medium size and above.

## Color-mode aware

When you define a `CssStyle`, a property called `colorMode` is available for you to use:

```kotlin
val CustomStyle = CssStyle.base {
    Modifier.color(if (colorMode.isLight) Colors.Red else Colors.Pink)
}
```

Color modes are covered in more detail in ${DocsLink("their own article", "color-mode")}.

## Extending CSS styles

You may find yourself occasionally wanting to define a style that should only be applied along with / after another
style.

The easiest way to accomplish this is by extending the base CSS style block, using the `extendedBy` method:

```kotlin 4
val GeneralTextStyle = CssStyle {
    base { Modifier.fontSize(16.px).fontFamily("...") }
}
val EmphasizedTextStyle = GeneralTextStyle.extendedBy {
    base { Modifier.fontWeight(FontWeight.Bold) }
}
```

Once extended, you only need to call `toModifier` on the extended style to include both styles automatically:

```kotlin
SpanText("WARNING", EmphasizedTextStyle.toModifier())
// You do NOT need to use `GeneralTextStyle` here.
// It is automatically referenced by `EmphasizedTextStyle`.
```

## The Silk stylesheet

The default styles provided by browsers for many HTML elements rarely fit most site designs, and it's likely you'll want
to tweak at least some of them. A very common example of this is the default web font, which if left as is will make
your site look a bit archaic.

Most traditional sites overwrite styles by creating a CSS stylesheet and then linking to it in their HTML. However, if
you are using Silk in your Kobweb application, you can use an approach very similar to `CssStyle` but for general HTML
elements.

To do this, create an `@InitSilk` method. The context parameter includes a `stylesheet` property that represents the CSS
stylesheet for your site, providing a Silk-idiomatic API for adding CSS rules to it.

Below is a simple example that sets the whole site to more aesthetically pleasing fonts than the browser defaults, one
for regular text and one for code:

```kotlin
@InitSilk
fun initSilk(ctx: InitSilkContext) {
  ctx.stylesheet.registerStyleBase("body") {
    Modifier.fontFamily("Ubuntu", "Roboto", "Arial", "Helvetica", "sans-serif")
      .fontSize(18.px)
      .lineHeight(1.5)
  }

  ctx.stylesheet.registerStyleBase("code") {
    Modifier.fontFamily("Ubuntu Mono", "Roboto Mono", "Lucida Console", "Courier New", "monospace")
  }
}
```

> [!TIP]
> The `registerStyleBase` method is commonly used for registering styles with minimal code, but you can also use
> `registerStyle`, especially if you want to add some support for one or more pseudo-classes (
> e.g. `hover`, `focus`, `active`):
>
> ```kotlin
> ctx.stylesheet.registerStyle("code") {
>   base {
>     Modifier
>       .fontFamily("Ubuntu Mono", "Roboto Mono", "Lucida Console", "Courier New", "monospace")
>       .userSelect(UserSelect.None) // No copying code allowed!
>   }
>   hover {
>     Modifier.cursor(Cursor.NotAllowed)
>   }
> }
> ```
