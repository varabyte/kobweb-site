---
description: How to swap the tool that bundles your site's JavaScript.
---

When the Kotlin/JS compiler builds your site, it doesn't output a single file. Instead, it produces many JavaScript
files (roughly one per module and library you depend on), which import each other as well as any npm packages your
project uses.

A browser *could* load all of those files one at a time, but it would be slow, and npm packages aren't laid out in a
way a browser understands anyway.

This is where a *bundler* comes in. Starting from your site's entry file, a bundler follows every import and combines
everything into a single, self-contained script. Along the way, it can also strip out code that is never used and minify
what's left, so the final script is as small as possible.

There are many bundlers in the JavaScript ecosystem, and they mostly differ in how fast they build and how small their
output is.

## Kobweb's bundler

The Kotlin Gradle Plugin sets up [webpack](https://webpack.js.org/) as the bundler for every Kotlin/JS project, so
Kobweb projects use webpack by default as well.

Webpack is mature and produces small scripts, but it can be slow, which you'll feel most during development, when you're
waiting on your site to rebuild after every change.

So Kobweb lets you replace it!

To accomplish this, Kobweb exposes a seam that a Gradle plugin can fill in. Kobweb only cares that whatever bundler you
choose produces a final script, which it then serves or exports like it always has.

## Officially supported bundlers

Kobweb provides plugins for the following bundlers:

| Bundler                               | Plugin ID                                | Notes                                       |
|---------------------------------------|------------------------------------------|---------------------------------------------|
| [esbuild](https://esbuild.github.io/) | `com.varabyte.kobwebx.bundlers.esbuild`  | Builds much faster than webpack.            |
| [Rolldown](https://rolldown.rs/)      | `com.varabyte.kobwebx.bundlers.rolldown` | The bundler behind Vite. Also fast.         |
| [Rollup](https://rollupjs.org/)       | `com.varabyte.kobwebx.bundlers.rollup`   | A mature bundler, whose API Rolldown copies. |

> [!NOTE]
> We recommend Rolldown over Rollup. The Rollup plugin mainly exists as sample code for anyone writing their own
> bundler, since it shows how to use extra npm packages (see
> ${DocsLink("Creating your own bundler", "#creating-your-own-bundler")}).

All of them run on Node.js, which the Kotlin Gradle Plugin already downloads for you, so there's nothing extra to
install.

To use one, add it to your version catalog:

```toml "gradle/libs.versions.toml"
[plugins]
kobwebx-bundlers-esbuild = { id = "com.varabyte.kobwebx.bundlers.esbuild", version.ref = "kobweb" }
```

and then apply it in your site's build script, *after* the Kobweb application plugin:

```kotlin "site/build.gradle.kts"
plugins {
    // ...
    alias(libs.plugins.kobweb.application)
    alias(libs.plugins.kobwebx.bundlers.esbuild)
}
```

That's it. Applying a bundler plugin makes it your project's new default bundler.

> [!CAUTION]
> If you apply multiple bundler plugins, the one applied last becomes the default.

### Updating your `conf.yaml`

Your `.kobweb/conf.yaml` file tells the Kobweb server where to find your site's script.

The Kotlin Gradle Plugin's webpack setup writes its output into `build/kotlin-webpack`, so projects created before
Kobweb supported other bundlers point their `conf.yaml` there.

Moving forward, `conf.yaml` should use the more generic `build/kobweb/bundle` path instead, which is where Kobweb directs
every bundler to write:

```yaml 4,6 ".kobweb/conf.yaml"
server:
  files:
    dev:
      script: "build/kobweb/bundle/dev/my-site.js"
    prod:
      script: "build/kobweb/bundle/prod/my-site.js"
```

where `my-site.js` is the name of your site's script file. (If you're not sure what it is, your `conf.yaml` already uses
the name, so just be sure to keep it when you change the path.)

This works even if you're still using webpack, as Kobweb copies webpack's output into place for you.

If you get your script paths wrong, don't worry. Kobweb will issue an error message telling you the exact value to use.

### Configuring a bundler

Each bundler plugin adds a block under `kobweb.bundlers`, which you can use to change the version of the npm package it
runs:

```kotlin "site/build.gradle.kts"
kobweb {
    bundlers {
        esbuild {
            version = "0.28.2"
        }
    }
}
```

By default, each plugin uses the version that Kobweb was tested against, so you should only need to change it if you
want a newer release than the one that Kobweb ships with.

> [!NOTE]
> Rollup relies on additional npm packages to find npm dependencies and to minify its output. Its block exposes a
> version property for each of them as well.

## Development and production bundlers

A Kobweb site is built in one of two modes. In development, you want fast rebuilds, and you don't care much about
script size. In production, the opposite is true. Because of this, a Kobweb application actually supports specifying
two bundlers, one per mode.

Usually, both come from the same place, but you can choose them separately. For example, you might bundle with esbuild
during development but still use webpack for the script you export:

```kotlin 7,12-15 "site/build.gradle.kts"
import com.varabyte.kobweb.gradle.core.bundler.WebpackBundlers
import com.varabyte.kobwebx.gradle.bundlers.esbuild.EsbuildBundlers

plugins {
    // ...
    alias(libs.plugins.kobweb.application)
    alias(libs.plugins.kobwebx.bundlers.esbuild)
}

kobweb {
    app {
        bundlers {
            dev = EsbuildBundlers.dev
            prod = WebpackBundlers.prod
        }
    }
}
```

> [!NOTE]
> Applying the esbuild plugin already sets both `dev` and `prod` to esbuild, so technically you only need to set `prod`
> here. But for readability, we encourage setting both.

## Worker bundlers

${DocsLink("Workers", "workers")} are bundled too, since a worker module produces its own script. Unlike applications,
though, workers only have a single bundler, and they are always bundled for production.

This is because a worker's script is packaged inside its module's jar, which may then be consumed by any number of
sites, whether they run in development mode or not. A worker has no way of knowing which mode will be used, so it
always plays it safe.

As with applications, you can simply apply a bundler plugin after the Kobweb worker plugin:

```kotlin "worker/build.gradle.kts"
plugins {
    // ...
    alias(libs.plugins.kobweb.worker)
    alias(libs.plugins.kobwebx.bundlers.esbuild)
}
```

or, if you prefer, set it explicitly:

```kotlin "worker/build.gradle.kts"
import com.varabyte.kobwebx.gradle.bundlers.esbuild.EsbuildBundlers

kobweb {
    worker {
        bundler = EsbuildBundlers.prod
    }
}
```

A worker's bundler is completely independent of the bundler used by the site that consumes it. Your site can use
webpack while its worker uses esbuild, or vice versa.

## Creating your own bundler

We don't expect many people to need a bundler that Kobweb doesn't support, but if you do, you can write your
own.[^custom-bundler] The officially supported bundlers are all open source and live
[in the Kobweb repository](https://github.com/varabyte/kobweb/tree/main/tools/gradle-plugins/extensions/bundlers), so
they make for great references.

[^custom-bundler]: If you write your own bundler,
${DocsLink("let us know", "/docs/community/connecting-with-us")}! We would be happy to consider hosting it
officially.

Whatever bundler you write, Kobweb expects it to

* write a single, self-contained script to the path Kobweb gives it. Kobweb generates your site's `index.html` itself,
  so the bundler must not split its output into chunks or emit its own HTML.
* write a source map next to that script, which exports include.
* produce separate development and production output.

Most JavaScript bundlers run on Node.js, and Kobweb provides base classes that handle the hard parts for them, such as
installing the bundler's npm package, running Node.js, and tracking the task's inputs so Gradle only rebundles when
something changed. With those, your bundler mostly comes down to a short script that calls its JavaScript API.

For example, here is essentially the entire Rolldown plugin.

First, define the bundler's settings block. The version passed in is the bundler's npm package version that you've
tested against:

```kotlin
abstract class RolldownBlock : NodeBundlerBlock(defaultVersion = "1.5.0")

val BundlerSettingsBlock.rolldown: RolldownBlock
    get() = extensions.getByType<RolldownBlock>()
```

`BundlerSettingsBlock` is the `kobweb.bundlers` block, so the extension property above lets users configure your
bundler in their build scripts:

```kotlin
kobweb {
    bundlers {
        rolldown {
            version = "1.5.0"
        }
    }
}
```

Next, write the Gradle task that runs the bundler. Kobweb defines a
[`kobwebContext`](https://varabyte.github.io/kobweb/tools/gradle-plugins/extensions/bundlers/node/com.varabyte.kobwebx.gradle.bundlers.node/-node-bundle-task/-kobweb-context/index.html)
object before your script runs, which holds the entry file to bundle, the output file to write, and the mode
(`"development"` or `"production"`):

```kotlin
@CacheableTask
abstract class RolldownBundleTask @Inject constructor(
    execOperations: ExecOperations,
    fileSystemOperations: FileSystemOperations,
) : NodeBundleTask(execOperations, fileSystemOperations) {
    override val script = """
        import { build } from "rolldown";
        await build({
            input: kobwebContext.entryFile,
            platform: "browser",
            logLevel: "warn",
            transform: {
                define: { "process.env.NODE_ENV": JSON.stringify(kobwebContext.mode) },
            },
            output: {
                file: kobwebContext.outputFile,
                format: "es",
                minify: kobwebContext.mode === "production",
                sourcemap: true,
                codeSplitting: false,
            },
        });
    """.trimIndent()
}
```

Then, declare the bundlers object that users reference in their build scripts. Its name (here, `"rolldown"`) is also
the name of the bundler's npm package and of its settings block:

```kotlin
object RolldownBundlers : NodeBundlers<RolldownBundleTask>("rolldown", RolldownBundleTask::class.java)
```

> [!TIP]
> If your bundler's name differs from its npm package's name, pass the package name to
> [`NodeBundlers`](https://varabyte.github.io/kobweb/tools/gradle-plugins/extensions/bundlers/node/com.varabyte.kobwebx.gradle.bundlers.node/-node-bundlers/index.html),
> e.g.
> `NodeBundlers<MyRolldownBundleTask>("myRolldown", MyRolldownBundleTask::class.java, npmPackageName = "rolldown")`.

Finally, tie it all together in a plugin:

```kotlin
class KobwebRolldownPlugin : NodeBundlerPlugin(RolldownBlock::class.java, RolldownBundlers)
```

If your script needs npm packages besides the bundler itself, your settings block can override `extraNpmPackages`. See
[the Rollup plugin](https://github.com/varabyte/kobweb/blob/main/tools/gradle-plugins/extensions/bundlers/rollup/src/main/kotlin/com/varabyte/kobwebx/gradle/bundlers/rollup/KobwebRollupPlugin.kt)
for an example.

### Using your bundler in your own project

You don't need to publish your plugin to use it. Like any convention plugin, it can live in an included build inside
your project, for example a `build-logic` folder:

```kotlin "settings.gradle.kts"
pluginManagement {
    includeBuild("build-logic/bundlers/rolldown")
    // ...
}
```

Like any included build, it needs its own `settings.gradle.kts` file. Sharing your project's version catalog with it
keeps your bundler on the same Kobweb version as your site:

```kotlin "build-logic/bundlers/rolldown/settings.gradle.kts"
dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../../../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "rolldown"
```

In its build script, depend on Kobweb's Node.js bundler support and register your plugin. Kobweb's core Gradle code is
only needed at compile time, since the Kobweb application (or worker) plugin provides it when your site's build runs:

```kotlin "build-logic/bundlers/rolldown/build.gradle.kts"
plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation("com.varabyte.kobwebx.gradle:kobwebx-bundlers-node:${libs.versions.kobweb.get()}")
    compileOnly("com.varabyte.kobweb.gradle:core:${libs.versions.kobweb.get()}")
}

gradlePlugin {
    plugins {
        create("myRolldown") {
            id = "mysite.bundlers.rolldown"
            implementationClass = "mysite.bundlers.MyRolldownPlugin"
        }
    }
}
```

Put your bundler's code under `build-logic/bundlers/rolldown/src/main/kotlin/`, and then apply the plugin by its ID
after the Kobweb application plugin:

```kotlin "site/build.gradle.kts"
plugins {
    // ...
    alias(libs.plugins.kobweb.application)
    id("mysite.bundlers.rolldown")
}
```

If your bundler doesn't run on Node.js, you can skip the base classes above and implement the
[`KobwebBundlers`](https://varabyte.github.io/kobweb/tools/gradle-plugins/core/com.varabyte.kobweb.gradle.core.bundler/-kobweb-bundlers/index.html)
interface directly. It provides one resolver per mode, each of which registers a Gradle task that writes the script
and returns it wrapped in a
[`KobwebBundler`](https://varabyte.github.io/kobweb/tools/gradle-plugins/core/com.varabyte.kobweb.gradle.core.bundler/-kobweb-bundler/index.html).
Kobweb's own webpack support is implemented this way, in
[`WebpackBundlers`](https://varabyte.github.io/kobweb/tools/gradle-plugins/core/com.varabyte.kobweb.gradle.core.bundler/-webpack-bundlers/index.html).
