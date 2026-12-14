# Kakeibo Android design

<img src="brand/AppIcon.png" alt="Folded receipt app icon" width="108"> <img src="brand/KakeiboLogo.png" alt="Kakeibo wordmark" width="260">

[App icon](brand/AppIcon.png) · [Transparent logo](brand/KakeiboLogo.png) · [Brand notes](brand/design-notes.md) · [Visual specification](visual-design.md) · [56 reference screenshots](screens/README.md)

Use the original folded K artwork in place of the placeholder letter in previews. Preserve the wordmark’s proportions and use it on a light surface. The opaque 1024 × 1024 icon is the source artwork for Android launcher work.

## Interactive designs

Download the HTML files and open them in a browser. GitHub displays their source. The ledger and budget exports use online fonts for IBM Plex Mono and Zen Kaku Gothic New.

| Coverage | Preview | Editable source |
| --- | --- | --- |
| Approved visual refresh, 23 screens | [Screen board](screen-board.html) | [Board source](screen-board-source.html) |
| Scan and ledger, v1.0 | [Ledger](ledger.html) | HTML export |
| Budget setup, progress, warnings, history and alerts, v1.1 | [All seven budget states](budgets.html) | HTML export |
| Budget insights, Japanese and English, light and dark | [Seven screens](insights/layout.html) | [Layout source](insights/layout-source.html) |

## Android implementation

Build native Compose screens. Use the written design for button hierarchy, themes and spacing. Follow the Android issues for behavior when a mockup simplifies a flow. The screenshots document iOS behavior and include accessibility checks and before-and-after comparisons.

[Design system](https://github.com/BliDir/kakeibo-andorid/issues/61) · [Launcher and splash artwork](https://github.com/BliDir/kakeibo-andorid/issues/6)
