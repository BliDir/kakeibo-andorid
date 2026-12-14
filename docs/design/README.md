# Kakeibo Android design

<img src="brand/AppIcon.png" alt="Folded receipt app icon" width="108"> <img src="brand/KakeiboLogo.png" alt="Kakeibo wordmark" width="260">

[Original icon](brand/AppIcon.png) · [Transparent logo](brand/KakeiboLogo.png) · [Brand notes](brand/design-notes.md) · [Visual specification](visual-design.md)

## Current ChatGPT designs

Download a board and open the HTML file in a browser to explore its screens. GitHub displays the source code.

| Design | Interactive board | Editable source |
| --- | --- | --- |
| Approved visual refresh · 23 screens covering ledger, capture, review, settings, export, budgets and error states | [Open board](screen-board.html) | [Edit source](screen-board-source.html) |
| Budget insights · 7 screens covering spending analysis and budget review in Japanese and English, light and dark | [Open board](insights/layout.html) | [Edit source](insights/layout-source.html) |

Use the visual refresh for the whole app and the insights board for the analysis and review flows. The written specification takes precedence for button styling and accessibility. Use the original folded K artwork wherever the board shows a placeholder.

Build the screens in Compose with Android system controls. Follow the [design system issue](https://github.com/BliDir/kakeibo-andorid/issues/61) and [launcher artwork issue](https://github.com/BliDir/kakeibo-andorid/issues/6) for implementation.
