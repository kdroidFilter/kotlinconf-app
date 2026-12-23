> **Unofficial fork.** The branch `kobweb` adds the app as a website, in Compose HTML with [Kobweb](https://kobweb.varabyte.com/),
> over the view models of the original: **https://kdroidfilter.github.io/kotlinconf-app/**. The app, its name and its design belong to
> [JetBrains](https://github.com/JetBrains/kotlinconf-app).

[![JetBrains official project](http://jb.gg/badges/official.svg)](https://confluence.jetbrains.com/display/ALL/JetBrains+on+GitHub) 

# KotlinConf App

This repository contains the source code of the official application for [KotlinConf](https://kotlinconf.com/).

![The KotlinConf official application](docs/header.png)

The application is written in Kotlin, sharing code between all of its platforms using [Kotlin Multiplatform](https://www.jetbrains.com/kotlin-multiplatform/).

* The client application for Android, iOS, desktop, and web is built with shared UI using [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/).
* The backend application is powered by the [Ktor](https://ktor.io/) server-side framework and the [Exposed](https://www.jetbrains.com/help/exposed/home.html) database library.

The app is published for the following platforms:

* Android: [available on Google Play](https://play.google.com/store/apps/details?id=com.jetbrains.kotlinconf)
* iOS: [available from the App Store](https://apps.apple.com/us/app/kotlinconf/id1299196584)
* Web: [deployed to GitHub Pages](https://jetbrains.github.io/kotlinconf-app/)

## Building the project

To build the project locally:

1. [Set up your environment](https://www.jetbrains.com/help/kotlin-multiplatform-dev/multiplatform-setup.html) for Kotlin Multiplatform development.
2. Open the project in IntelliJ IDEA or Android Studio.
3. Run the desired platform
   * Android: use the `app.androidApp` run configuration
   * iOS: use `KotlinConfAppScheme`
   * Desktop: `./gradlew :app:desktopApp:hotRun -DmainClass=org.jetbrains.kotlinconf.MainKt`
   * Web: `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
   * Website: `./gradlew :app:site:kobwebStart -t`, then http://localhost:8302 (`./gradlew :app:site:kobwebStop` to stop it)
   * Backend: `./gradlew :backend:run`

### The website

`app/site` is the app as a website, in Compose HTML with [Kobweb](https://kobweb.varabyte.com/): an address per screen,
real links, selectable text. It draws the view models of `app/logic`, the module without UI it shares with every other
client. Its production build is a folder of static files, `app/site/.kobweb/site`:

```bash
./gradlew :app:site:kobwebExport -PkobwebReuseServer=false -PkobwebEnv=DEV -PkobwebRunLayout=FULLSTACK -PkobwebBuildTarget=RELEASE -PkobwebExportLayout=STATIC
```

The host must answer unknown addresses with `404.html`, which draws the sessions, speakers and other pages that depend
on the conference's data. Under a path, as on GitHub Pages: `basePath: "kotlinconf-app"` under `site:` in
`app/site/.kobweb/conf.yaml` before the export.

Two more steps after each export, in this order (Node 22+, the first with Chrome):

```bash
node app/site/prerender.mjs
```

```bash
node app/site/pwa.mjs
```

`prerender.mjs` keeps what each page shows once its data is there, so that a visitor reads it before the app has started.
`pwa.mjs` makes the site installable and usable offline: each file is cached under the hash of its content, and a new
version replaces the old one whole. `node app/site/pwa.mjs check https://…/` then compares what is online with it.
