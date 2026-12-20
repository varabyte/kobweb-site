---
description: Arranging your UI with Kobweb's Box, Row, and Column widgets.
imports:
  - com.varabyte.kobweb.site.components.widgets.docs.demos.layoutbuildingblocks.*
---

Kobweb provides three layout widgets,
[`Box`](https://varabyte.github.io/kobweb/frontend/kobweb-compose/com.varabyte.kobweb.compose.foundation.layout/-box.html),
[`Row`](https://varabyte.github.io/kobweb/frontend/kobweb-compose/com.varabyte.kobweb.compose.foundation.layout/-row.html),
and
[`Column`](https://varabyte.github.io/kobweb/frontend/kobweb-compose/com.varabyte.kobweb.compose.foundation.layout/-column.html),
which let you build up rich layouts without first having to learn the details of CSS layout.

If you've used Jetpack Compose before, they should feel familiar. Behind the scenes, each one renders as a plain `<div>`
element powered by a few CSS rules, so you can freely mix them with regular Compose HTML elements. Also like Jetpack
Compose, all of them take a `Modifier` as their first parameter
${DocsAside("Modifier", "styling-html-elements#modifier")}.

## Box

A `Box` stacks its children on top of each other. This is useful for layering content, such as text over an image, or
for simply positioning a single child within some area.

Use the `contentAlignment` parameter, which takes an
[`Alignment`](https://varabyte.github.io/kobweb/frontend/kobweb-compose/com.varabyte.kobweb.compose.ui/-alignment/index.html)
value, to position the children within the box. It defaults to `Alignment.TopStart` (i.e. top-left or top-right,
depending on your browser's [RTL (Right to Left)](https://developer.mozilla.org/en-US/docs/Glossary/RTL) settings).

```kotlin
Box(Modifier.size(200.px), contentAlignment = Alignment.Center) {
    Image("/background.png", Modifier.fillMaxSize())
    SpanText("Centered on top")
}
```

{{{ BoxStackingDemo }}}

> [!NOTE]
> The examples shown in this article are real. You can right-click and inspect them (if using a browser that supports
> it) to see what their raw HTML elements look like under the hood.
>
> A `Box` is a CSS grid with all of its children placed into the same single cell. You don't need to know this to use
> it, but it may help to understand this as you navigate your browser's dev tools.


A child can override the box's alignment for itself using `Modifier.align`:

```kotlin
Box(Modifier.size(200.px), contentAlignment = Alignment.Center) {
    SpanText("Centered")
    SpanText("Bottom right", Modifier.align(Alignment.BottomEnd))
}
```

{{{ BoxAlignDemo }}}

## Row and Column

A `Row` lays out its children horizontally, and a `Column` lays out its children vertically. Both are built
on [CSS flexbox](https://css-tricks.com/snippets/css/a-guide-to-flexbox/).

Each one takes two layout parameters, an *arrangement* for the direction its children flow in, and an *alignment* for
the other direction.

### Arrangement

The arrangement, an
[`Arrangement`](https://varabyte.github.io/kobweb/frontend/kobweb-compose/com.varabyte.kobweb.compose.foundation.layout/-arrangement/index.html)
value, controls how children are distributed along the main axis. For a `Row`, this is `horizontalArrangement`, which
defaults to `Arrangement.Start`. For a `Column`, it is `verticalArrangement`, which defaults to `Arrangement.Top`.

The available arrangements are:

* `Start` / `End` (for rows) or `Top` / `Bottom` (for columns)
* `Center`
* `SpaceBetween`, which puts all extra space between children
* `SpaceAround`, which gives each child equal space on both of its sides
* `SpaceEvenly`, which makes every gap equal, including the gaps at the edges

For example, here's a full-width row that spreads its children out:

```kotlin
Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    SpanText("Left")
    SpanText("Middle")
    SpanText("Right")
}
```

{{{ RowArrangementDemo }}}

If you just want a fixed gap between children, use `Arrangement.spacedBy`:

```kotlin
Column(verticalArrangement = Arrangement.spacedBy(10.px)) {
    SpanText("First")
    SpanText("Second")
    SpanText("Third")
}
```

{{{ ColumnSpacedByDemo }}}

`spacedBy` also accepts an optional alignment, for example `Arrangement.spacedBy(10.px, Alignment.CenterHorizontally)`
in a `Row`, which positions the whole group of children while keeping the gaps between them fixed.

> [!NOTE]
> `spacedBy` is implemented using the CSS `gap` property, so setting `Modifier.gap(10.px)` on a `Row` or `Column`
> works too. Prefer `spacedBy` when you want to combine spacing with an alignment, and `Modifier.gap` when spacing is
> part of a `CssStyle` you are already declaring.

### Alignment

The alignment controls how children are positioned along the cross axis. For a `Row`, this is `verticalAlignment`
(`Top`, `CenterVertically`, or `Bottom`), which defaults to `Alignment.Top`. For a `Column`, it is
`horizontalAlignment` (`Start`, `CenterHorizontally`, or `End`), which defaults to `Alignment.Start`.

```kotlin
Row(verticalAlignment = Alignment.CenterVertically) {
    Image("/logo.png", Modifier.size(32.px))
    SpanText("My Site")
}
```

{{{ RowAlignmentDemo }}}

Like with `Box`, a child can override its parent's alignment using `Modifier.align`:

```kotlin
Column(horizontalAlignment = Alignment.CenterHorizontally) {
    SpanText("Centered")
    SpanText("Pushed to the end", Modifier.align(Alignment.End))
}
```

{{{ ColumnAlignDemo }}}

### Weight

Inside a `Row` or `Column`, you can use `Modifier.weight` to have a child grow and take up remaining space. If several
children have weights, the extra space is split between them in proportion:

```kotlin
Row(Modifier.fillMaxWidth()) {
    // Sidebar takes 1/3 of the width, content takes 2/3
    Box(Modifier.weight(1))
    Box(Modifier.weight(2))
}
```

{{{ WeightDemo }}}

## Spacer

A
[`Spacer`](https://varabyte.github.io/kobweb/frontend/kobweb-compose/com.varabyte.kobweb.compose.foundation.layout/-spacer.html)
fills up any remaining space in a `Row` or `Column`. This is a convenient way to push children apart:

```kotlin
Row(Modifier.fillMaxWidth()) {
    SpanText("Left")
    Spacer()
    SpanText("Right")
}
```

{{{ SpacerDemo }}}

If your row or column has multiple spacers, they will split the remaining space evenly between them.

## Sizing

You will often combine these widgets with size modifiers:

* `Modifier.fillMaxWidth()`, `Modifier.fillMaxHeight()`, and `Modifier.fillMaxSize()` make an element fill its parent
  (or a percentage of it, if you pass one in).
* `Modifier.size(...)`, `Modifier.width(...)`, and `Modifier.height(...)` set explicit sizes.

For example, a common pattern for a page is a `Column` that fills the whole screen, with its content centered
horizontally:

```kotlin
Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    /* ... */
}
```

## Going further

`Box`, `Row`, and `Column` can take you surprisingly far, but they deliberately cover only the most common layouts. As
you become more comfortable with CSS, you will likely start reaching for more web-specific solutions.

* For a grid with a fixed number of columns that wraps its content onto new rows, Silk provides a `SimpleGrid` widget,
  whose number of columns can change based on breakpoints.
* For anything more complex, use a regular `Div` and apply CSS grid or flexbox properties to it directly. For grids,
  Kobweb provides a `Modifier.grid { ... }` builder, which gives you a type-safe API for the complex but powerful
  [Grid Layout](https://css-tricks.com/complete-guide-css-grid-layout/):

  ```kotlin
  // A fixed-width sidebar column next to a content column that fills the rest
  Div(Modifier.grid { columns { size(200.px); size(1.fr) } }.toAttrs()) {
      /* ... */
  }
  ```
* If you'd like to keep using a `Row` or `Column` but need an arrangement or alignment its parameters don't offer, pass
  in `Arrangement.FromStyle` or `Alignment.FromStyle`. The layout widget will then leave those properties alone, so you
  are responsible for setting the relevant `justify` and `align` properties yourself. For example, to line up text of
  different sizes along its baseline:

  ```kotlin
  Row(Modifier.alignItems(AlignItems.Baseline), verticalAlignment = Alignment.FromStyle) {
      SpanText("Title", Modifier.fontSize(2.cssRem))
      SpanText("subtitle")
  }
  ```

  This is also useful if you need to change a layout's arrangement based on screen size, which you can do using a
  `CssStyle` with ${DocsLink("breakpoints", "css-style#breakpoints")} (covered later in these docs).
