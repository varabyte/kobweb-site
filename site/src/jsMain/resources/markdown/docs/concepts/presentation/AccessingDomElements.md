---
description: Getting the raw HTML element behind a composable using `ElementRefScope`.
title: Accessing DOM Elements
---

Occasionally, you may need access to the raw element backing a widget you've just created. Kobweb's
${DocsLink("layout widgets", "layout-building-blocks")} (`Box`, `Row`, and `Column`) and all Silk widgets provide an
optional `ref` parameter for this, which you set using the
[`ref`](https://varabyte.github.io/kobweb/frontend/compose-html-ext/com.varabyte.kobweb.compose.dom/ref.html),
[`disposableRef`](https://varabyte.github.io/kobweb/frontend/compose-html-ext/com.varabyte.kobweb.compose.dom/disposable-ref.html),
or
[`refScope`](https://varabyte.github.io/kobweb/frontend/compose-html-ext/com.varabyte.kobweb.compose.dom/ref-scope.html)
helpers described below.

```kotlin
Box(
    ref = ref { element -> /* ... */ }
) {
    /* ... */
}
```

All `ref` callbacks will receive an `org.w3c.dom.Element` subclass. You can check out
the [Element](https://kotlinlang.org/api/latest/jvm/stdlib/org.w3c.dom/-element/) class (and its often more
relevant [HTMLElement](https://kotlinlang.org/api/latest/jvm/stdlib/org.w3c.dom/-h-t-m-l-element/) inheritor) to see the
methods and properties that are available on it.

Raw HTML elements expose a lot of functionality not available through the higher-level Compose HTML APIs.

## `ref`

For a trivial but common example, we can use the raw element to capture focus:

```kotlin
Box(
    ref = ref { element ->
        // Triggered when this Box is first added into the DOM
        element.focus()
    }
)
```

The `ref { ... }` method can actually take one or more optional keys of any value. If any of these keys change on a
subsequent recomposition, the callback will be rerun:

```kotlin
val colorMode by ColorMode.currentState
Box(
    // Callback will get triggered each time the color mode changes
    ref = ref(colorMode) { element -> /* ... */ }
)
```

Finally, here is a pattern you can use to extract a raw backing element which has some role to play during
composition:

```kotlin
var backingElement by remember { mutableStateOf<HTMLElement?>(null) }
SomeSilkWidget(ref = ref { backingElement = it }) {
    if (backingElement != null) {
        /* ... */
    }
}
```

> [!NOTE]
> Extracting a raw backing element this way will cause a composition to take two passes -- the first one where the
> content of your widget will be empty, and a second where it will be populated. But in general this happens so fast it
> should be invisible to the user.

## `disposableRef`

If you need to know both when the element enters *and* exits the DOM, you can use `disposableRef` instead. With
`disposableRef`, the very last line in your block must be a call to `onDispose`:

```kotlin
val activeElements: MutableSet<HTMLElement> = /* ... */

/* ... later ... */

Box(
    ref = disposableRef { element ->
        activeElements.put(element)
        onDispose { activeElements.remove(element) }
    }
)
```

The `disposableRef` method can also take keys that rerun the listener if any of them change. The `onDispose` callback
will also be triggered in that case.

## `refScope`

And, finally, you may want to have multiple listeners that are recreated independently of one another based on different
keys. You can use `refScope` as a way to combine two or more `ref` and/or `disposableRef` calls in any combination:

```kotlin
var isFeature1Enabled: Boolean = /* ... */
var isFeature2Enabled: Boolean = /* ... */

Box(
    ref = refScope {
        ref(isFeature1Enabled) { element -> /* ... */ }
        disposableRef(isFeature2Enabled) { element -> 
            /* ... */
            onDispose { /* ... */ } 
        }
    }
)
```

## Compose HTML refs

You may occasionally want the backing element of a normal Compose HTML widget, such as a `Div` or `Span`. However, these
widgets don't have a `ref` parameter, as that's a convenience feature provided by Kobweb.

You still have a few options in this case.

The official way to retrieve a reference is by using a `ref` block inside an `attrs` block. This version of `ref` is
actually more similar to Kobweb's `disposableRef` concept than its `ref` one, as it requires an `onDispose`
block[^attrs-ref]:

```kotlin
Div(attrs = {
    ref { element -> /* ... */; onDispose { /* ... */ } }
})
```

[^attrs-ref]: The `attrs` block `ref` example was adapted
from [the official tutorials](https://github.com/JetBrains/compose-multiplatform/tree/master/tutorials/HTML/Using_Effects#ref-in-attrsbuilder).

Unlike Kobweb's version of `ref`, Compose HTML's version does not accept keys. If you need this behavior and if the
Compose HTML widget accepts a content block (many of them do), you can call Kobweb's `registerRefScope` method directly
within it:

```kotlin
Div {
  registerRefScope(
    disposableRef(featureEnabled) {
      element -> /* ... */
      onDispose { /* ... */ } 
    }
  )
}
```
