# Visual design

The approved November 2026 iOS direction follows. For Android use Compose, Android system appearance, scalable text, 48 dp touch targets, TalkBack and native Android camera, picker and sharing controls.

## Final button decision

**Solid green primary buttons (Scan, Save, principal confirmations); subtle soft-glass secondary buttons (Photo, Manual, secondary actions) in light mode.** Labels and icons remain fully opaque. Do not apply whole-view opacity. Dark-theme buttons retain the reviewed opaque styling. Destructive actions retain clear semantic styling; do not turn Delete green merely because the mockup uses the generic primary class.

## System appearance

Follow the iPhone system appearance automatically, including live changes. Do not force a color scheme or add an in-app theme override for this scope. The board's theme selector is a review tool, not a product setting.
Light: background #FFFFFF, secondary surface #F5F6F7, text #111815, secondary text #64706A, border #E8ECE9, primary green #174D37 with white labels. Secondary glass starting point: RGB(236,242,238) at 64% with subtle green border; native materials may differ, validate rendered contrast.
Dark: background #0B100D, surface #18201B, text #F2F6EF, secondary #A2B2A5, border #29392D, accent #C0E6A6 with #142C1C labels.
Define semantic theme tokens and test contrast pairs. Preserve category identity across modes. Honor Reduce Transparency with an opaque surface fallback and Increased Contrast. Never blur text or lower label opacity.

## Layout system

Retain approved modern Ledger: prominent total, clean activity rows, visible Scan / Photo / Manual actions, floating-style Ledger / Summary / Settings navigation. Use shared 24pt screen inset (adaptive 16–20pt on compact widths), 8/12/16/24 spacing steps, 20–22pt cards, 44pt minimum tap targets, scalable type and monospaced amount digits. Exact HTML font pixels are visual guidance, not fixed SwiftUI sizes. Stack complex rows at accessibility sizes.
Retain the original green folded-K logo; the mockup K glyph is a placeholder. Use the [supplied artwork](brand/). Provide an ivory reversed logo in dark appearance if shown. Don't rasterize UI or ship HTML.

## Screen coverage

Core: Ledger, Monthly summary, Settings, Empty ledger.
Capture: Scan entry/native camera, Photo import/native picker, Reading receipt, Review/check and save, Manual entry, Saved expense detail, Edit expense, Original receipt, CSV export.
States: Camera permission denied, Read error, Duplicate warning, Discard confirmation, Delete confirmation, Save failure, Saved banner.
Planned v1.1: Budget overview, Monthly budget setup, Budget alerts. Keep feature behavior and dependencies in the v1.1 plan; this project owns styling only.
Use native VisionKit camera, PhotosPicker, zoomable receipt view and iOS share sheet. Mockup sample receipt illustrations and preview buttons are not replacements for these APIs.
Restore all real requirements even where the board simplifies them: month previous/next with no future months; nine categories; confidence hints; editable amount, store/date/payment/category/tax/note; OCR disclosure; items, invoice and time where present; saved-photo zoom; duplicate actions View saved / Save anyway / Cancel; validation and rollback; language via iOS per-app settings; version/build and storage. Keep existing business rules.
Confirmation screens are state references; implement appropriate native/in-app presentation rather than navigating to a new root page for every state. Preserve drafts when cancelling overlays.


## Budget screens


Monthly ledger summary card: budget, recorded spend, remaining/overspent, percentage and “Available this week” with date range and short explanation. Add/edit budget sheet, validation, explicit future-month toggle and remove confirmation. No budget shows setup CTA. Historical months show budget comparison only. Notification settings show app opt-in plus actual OS permission and a Settings link after denial.
Support JA/EN, Dynamic Type, VoiceOver with meaningful money/progress labels, adequate contrast on black and white backgrounds, and warnings conveyed by text as well as color. Existing green branding remains; logo artwork changes are outside this release scope.


## Payday labels


* Month switcher, period mode: "December · 25 Nov – 24 Dec" / 「12月分 · 11/25〜12/24」. Calendar mode is unchanged.
* Budget card, analysis, budget review and export say "this period" / 「今期」 in period mode, and "this month" / 「今月」 in calendar mode.
* Settings › Pay cycle card: the two choices, the payday picker, the weekend rule and a preview of the current and the next 2 periods with weekdays.
* All strings in `Localizable.xcstrings` with `ja` and `en`. VoiceOver reads full dates ("25 November to 24 December"). Dynamic Type up to AX5.

