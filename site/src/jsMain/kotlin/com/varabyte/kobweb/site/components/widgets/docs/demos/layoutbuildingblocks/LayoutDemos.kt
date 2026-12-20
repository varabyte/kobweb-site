package com.varabyte.kobweb.site.components.widgets.docs.demos.layoutbuildingblocks

import androidx.compose.runtime.*
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.UserSelect
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.foundation.layout.Spacer
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.components.graphics.Image
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.theme.colors.palette.border
import com.varabyte.kobweb.silk.theme.colors.palette.toPalette
import org.jetbrains.compose.web.css.*

// These demos mirror the code samples in the "Layout Building Blocks" article. The dashed outline and colored items are
// only there to make the layout visible, so they are left out of the samples themselves.

val LayoutDemoContainerStyle = CssStyle.base {
    Modifier
        .border(1.px, LineStyle.Dashed, colorMode.toPalette().border)
        .padding(0.5.cssRem)
        .margin(bottom = 1.cssRem)
        // The demos are only illustrations, so don't let text selection highlights or a text cursor clutter them
        .userSelect(UserSelect.None)
        .cursor(Cursor.Default)
}

val LayoutDemoItemStyle = CssStyle.base {
    Modifier
        .backgroundColor(Colors.CornflowerBlue)
        .color(Colors.White)
        .padding(0.25.cssRem, 0.5.cssRem)
        .borderRadius(0.25.cssRem)
}

@Composable
private fun DemoItem(text: String, modifier: Modifier = Modifier) {
    SpanText(text, LayoutDemoItemStyle.toModifier().then(modifier))
}

@Composable
fun BoxStackingDemo() {
    Box(LayoutDemoContainerStyle.toModifier().size(200.px), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().backgroundColor(Colors.SlateGray))
        DemoItem("Centered on top")
    }
}

@Composable
fun BoxAlignDemo() {
    Box(LayoutDemoContainerStyle.toModifier().size(200.px), contentAlignment = Alignment.Center) {
        DemoItem("Centered")
        DemoItem("Bottom right", Modifier.align(Alignment.BottomEnd))
    }
}

@Composable
fun RowArrangementDemo() {
    Row(
        LayoutDemoContainerStyle.toModifier().fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        DemoItem("Left")
        DemoItem("Middle")
        DemoItem("Right")
    }
}

@Composable
fun ColumnSpacedByDemo() {
    Column(LayoutDemoContainerStyle.toModifier(), verticalArrangement = Arrangement.spacedBy(10.px)) {
        DemoItem("First")
        DemoItem("Second")
        DemoItem("Third")
    }
}

@Composable
fun RowAlignmentDemo() {
    Row(LayoutDemoContainerStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        Image("/images/logo.png", Modifier.height(32.px))
        DemoItem("My Site")
    }
}

@Composable
fun ColumnAlignDemo() {
    Column(LayoutDemoContainerStyle.toModifier().width(300.px), horizontalAlignment = Alignment.CenterHorizontally) {
        DemoItem("Centered")
        DemoItem("Pushed to the end", Modifier.align(Alignment.End))
    }
}

@Composable
fun WeightDemo() {
    Row(LayoutDemoContainerStyle.toModifier().fillMaxWidth()) {
        DemoItem("weight(1)", Modifier.weight(1))
        DemoItem("weight(2)", Modifier.weight(2).backgroundColor(Colors.SlateGray))
    }
}

@Composable
fun SpacerDemo() {
    Row(LayoutDemoContainerStyle.toModifier().fillMaxWidth()) {
        DemoItem("Left")
        Spacer()
        DemoItem("Right")
    }
}
