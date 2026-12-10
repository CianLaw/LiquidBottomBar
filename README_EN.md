# LiquidBottomBar

A floating **liquid-glass bottom navigation bar** in the style of iOS 26, extracted into a standalone Compose Multiplatform component.

Just the bar. No login, no store, no business logic.

![Home](screenshots/01-首屏.png)

## Features

- Floating pill, inset from the screen edge
- Real backdrop blur under the pill: `blur` + `lens` refraction + `vibrancy`
- Selected pill slides between tabs, with press rebound and scale
- Specular highlight follows device tilt (`rememberDeviceTilt`)
- Selected icon scales to 1.2x
- Light/dark palettes switch automatically

## Usage

```kotlin
implementation("top.yukonga.miuix.kmp:miuix-blur:0.9.4-rc01")
```

Copy the `liquidbar` module into your project and `include(":liquidbar")`.

Register your content as a backdrop first, otherwise the glass has nothing to sample:

```kotlin
val glassBackdrop = rememberLayerBackdrop {
    drawRect(Color(0xFFF6F6F9))
    drawContent()
}

LazyColumn(
    modifier = Modifier.fillMaxSize().then(Modifier.layerBackdrop(glassBackdrop)),
) { /* content */ }
```

Then place the bar:

```kotlin
LiquidBottomBarHost(
    selectedIndex = selected,
    onSelected = { selected = it },
    backdrop = glassBackdrop,
    tabsCount = tabs.size,
) {
    tabs.forEachIndexed { index, tab ->
        LiquidBottomBarItem(
            modifier = Modifier.width(78.dp),
            selected = selected == index,
            onClick = { selected = index },
        ) {
            Icon(tab.icon, contentDescription = tab.label, modifier = Modifier.size(22.dp))
            Text(tab.label)
        }
    }
}
```

`LiquidBottomBarHost` handles edge-to-edge insets, landscape spacing and a 460dp max width. For full control use `LiquidBottomBar` directly — it adds no padding of its own.

## Device adaptation

| Case | Handled by |
| --- | --- |
| Gesture bar / 3-button nav | adds `WindowInsets.navigationBars` |
| Landscape | bottom gap 24dp → 10dp, side gap 16dp → 32dp |
| Tablet / unfolded foldable | capped at 460dp, centered |
| Small screens (320dp) | use 68dp item width |
| Dark mode | `isSystemInDarkTheme()` picks the dark palette |
| Desktop | same commonMain code, insets are 0, tilt fixed |

## Limitations

- Backdrop blur/lens requires RuntimeShader. Below Android 13 it degrades to a translucent solid pill; software rendering (VM without GPU) weakens the blur significantly.
- No badge support; wrap your own `BadgedBox` inside the item.
- The component does not manage navigation state.

## Run the demo

```bash
./gradlew :demo:run
```

## License

Apache License 2.0 — see [LICENSE](LICENSE).

This is **not** a from-scratch implementation. Behaviour and visual details derive from compose-miuix-ui's `IosLiquidGlassNavigationBar` sample and KernelSU's floating bottom bar, both Apache 2.0. Attribution lives in [NOTICE](NOTICE) and in the header of `LiquidBottomBar.kt` — please keep it.
