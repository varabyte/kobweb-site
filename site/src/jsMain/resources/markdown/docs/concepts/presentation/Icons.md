---
description: The icon sets officially supported by Kobweb.
---

Icons are useful! And Kobweb offers a variety of officially supported choices out of the box. This gives you a wide
range of options that you can choose to find the exact icon and/or look and feel that best fits your site's
presentation.

Silk comes with a small set of SVG icons built in. For more choice, adding a full icon set to your site is as easy as
adding a dependency on one of several Kobweb artifacts, at which point you can start referencing its icons in your
code.

## SVG icons

Silk widgets ship with a small collection of simple SVG icons, such as `CloseIcon`, `MoonIcon`, `SunIcon`, `CheckIcon`,
and `ChevronDownIcon`. Silk's own widgets use some of them, and you can use them as well without adding any extra
dependency. You can browse the full list
[in the Silk source](https://github.com/varabyte/kobweb/tree/main/frontend/silk-widgets/src/jsMain/kotlin/com/varabyte/kobweb/silk/components/icons).

```kotlin
CloseIcon()
```

Silk icons are drawn using the current text color, and their width defaults to `1em`, so they scale with the font size
of their surroundings. Like other widgets, they accept a modifier:

```kotlin
MoonIcon(Modifier.color(Colors.Orange).fontSize(2.cssRem))
```

### Creating your own

You can define your own icons in the same style using the `createIcon` method, which Silk uses for its own icons. It
sets up an `Svg` element with a 24x24 view box, sized to `1em` and drawn with the current color, so you only need to
provide the shapes:

```kotlin
@Composable
fun EqualsIcon(modifier: Modifier = Modifier) {
    createIcon(renderStyle = IconRenderStyle.Stroke(2), attrs = modifier.toAttrs()) {
        Line { x1(4); y1(9); x2(20); y2(9) }
        Line { x1(4); y1(15); x2(20); y2(15) }
    }
}
```

Use `IconRenderStyle.Fill()` instead if your shapes should be filled rather than outlined. You can also pass in a
different `viewBox` if, say, you are copying path data from an SVG file that was designed at another size.

## Font Awesome

The `silk-icons-fa` artifact gives you access to all the free Font Awesome icons.

Using it is easy! Search the [Font Awesome gallery](https://fontawesome.com/search?o=r&m=free), choose an
icon, and then call it using the associated Font Awesome icon composable.

For example, if I wanted to add the Kobweb-themed
[spider icon](https://fontawesome.com/icons/classic/solid/spider), I could call this in my Kobweb code:

```kotlin
FaSpider()
```

That's it!

Some icons have a choice between regular (outlined) and solid versions, such as "Square"
([regular](https://fontawesome.com/icons/classic/regular/square) and
[solid](https://fontawesome.com/icons/classic/solid/square)). In that case, the default choice will be regular, but
you can pass in a style enum to control this:

```kotlin
FaSquare(style = FaIconStyle.SOLID)
```

All Font Awesome composables accept a modifier parameter, so you can tweak it further:

```kotlin
FaSpider(Modifier.color(Colors.Red))
```

> [!NOTE]
> When you create a project using our `app` template, Font Awesome icons are included.

## Material Symbols

The `silk-icons-ms` artifact gives you access to Google's Material Symbols set of icons.

You can search the [Material Symbols gallery](https://fonts.google.com/icons), find an icon, and then render it using
the associated Material Symbol composable.

For example, let's say I wanted to use the
[bug report icon](https://fonts.google.com/icons?icon.query=bug+report). Its associated composable shares the same name
but converted into camel case:

```kotlin
MsBugReport()
```

Material Symbols support three styles: outlined, rounded, and sharp. When viewing an icon in the gallery search
above, you can preview the effect by changing the relevant style pull-down. If no style is specified, "outlined" is
chosen by default.

```kotlin
MsLightMode(style = MsIconStyle.SHARP)
```

All Material Symbol composables accept a modifier parameter, so you can tweak it further:

```kotlin
MsError(Modifier.color(Colors.Red))
```

## Lucide Icons

The `silk-icons-lucide` artifact gives you access to [Lucide icons](https://lucide.dev/icons/).

Once you've found a Lucide icon you are interested in, you can use the corresponding composable which will be using the
`Lucide` prefix:

```kotlin
LucideCircleCheck()
```

All Lucide icons allow you to control their stroke width (defaults to 2):

```kotlin
LucideStar(strokeWidth = 3.5)
```

If you'd like to control the icon's size and color, use a modifier for that:

```kotlin
// Error indicator!
LucideCircleX(Modifier.color(Colors.Red).size(1.3.em)) 
```

## Material Design Icons (Legacy)

The `silk-icons-mdi` artifact is a legacy set of icons that have been left in maintenance mode by Google. Work has since
migrated over to [Material Symbols](#material-symbols).

That said, there may be some icons / styles available in material design icons that are not available in Material
Symbols, so some users may still choose to use them. 

When you want to search for what's available, you should look through the 
[Material Design Icons](https://fonts.google.com/icons?icon.set=Material+Icons) set.

Material Design Icon composables begin with an `Mdi` prefix.

```kotlin
MdiBugReport()
```

and, for those that accept styles, you can choose between outlined, filled, rounded, sharp, and two-tone.

```kotlin
MdiLightMode(style = MdiIconStyle.TWO_TONED)
```
