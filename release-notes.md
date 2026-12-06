# Yarrand v0.5.1 — Scrollbar in Article View

A small patch release that fixes the long-standing missing scrollbar when reading articles.

## ✨ What's New

- **Scrollbar in article view**: long articles now show a scrollbar on the right edge that follows your reading position, so you can see how much content remains and jump through it.

## 🔧 Fixes

- Android WebView hides the default scrollbar of the article's scroll area; Yarrand now injects a small stylesheet that restores it, using colours that work in both light and dark Yarr themes.

## 📚 Notes

- Verified on device against Yarr v2.9 with a long article: the scrollbar thumb tracks the scroll position from top to bottom.
