# 專案交接文件（Lea Books Cinema）

> 最後更新：2026-11-30  
> 主力專案路徑：`C:\Users\user\claudecode\leabooks-cinema`

## 1. 專案總覽與線上連結

- **主力專案**：`leabooks-cinema`（網頁版與 Android TV / 互動白板離線 APK 共用同一套程式碼）
- **GitHub Repo**：https://github.com/chingfonlee/leabooks-cinema （分支：`main`）
- **正式網頁版**：https://leabooks-cinema.pages.dev （Cloudflare Pages，push 到 `main` 會自動建置部署）
- **最新 GitHub Release**：`v1.0.2` — https://github.com/chingfonlee/leabooks-cinema/releases/tag/v1.0.2
- **最新 APK 下載**：https://github.com/chingfonlee/leabooks-cinema/releases/download/v1.0.2/LeaBooks-Cinema-debug.apk
- **本機 APK 路徑**：`C:\Users\user\claudecode\leabooks-cinema\release\LeaBooks-Cinema-debug.apk`
  - 檔案大小：`27.06 MB`
  - SHA-256：`F4EF42D179F3AE83291C7E0CFE026B9221E0386EC3EB5410DCE73B1B6AD68B57`
  - 備註：`release/*.apk` 已列入 `.gitignore`，不隨 `git push` 上傳，改由 GitHub Releases 分發。

> 關於舊專案 `C:\Users\user\claudecode\lea-book-TV`（`chingfonlee/leabooks-apk`）的完整差異請見 [PROJECT-COMPARISON.md](./PROJECT-COMPARISON.md)。後續維護皆以 **`leabooks-cinema`** 為主。

---

## 2. 目前內容清點

- **繪本數量**：11 本三語繪本（繁中 `zh`／英文 `en`／捷克文 `cs`，來源於 `..\LeaQRbook`）
- **背景音樂（BGM）與配速**：全部 11 本繪本統一使用共用背景音樂（`public/books/_shared/`）搭配**文字智慧配速**（第 1–2 頁固定 5 秒，第 3 頁起依字數 5～35 秒）。
- **主題曲規劃**：原本 6 首主題曲已移出閱讀器與 APK（原始 `.mp3` 保留於本機 `music/songs/`，後續改以 MV 形式呈現）。

---

## 3. 近期已完成修正（Android TV 8 Oreo & 遙控器）

1. **Android 8 Oreo（Chrome 61–69 WebView）雙排書架封面塌陷修正**（`e8ca1eb`）
   - `.bookshelf-card` 改為 `display: block`，`.bookshelf-cover-box` 改用 `height: calc(var(--bookshelf-card-w, 500px) * 0.4856)` 避開舊版 Chromium flex item 百分比 `padding-top` 塌陷 Bug。
   - 影片卡片、Grid `grid-gap`、`min()` 寬度相容性一併修正。
2. **橫向 TV 底部播放列精簡單排**（`e8ca1eb`）
   - 手機直向斷點改為 `@media (max-width: 767px), (max-width: 960px) and (orientation: portrait)`，避免 1080p Android TV（`960×540dp`）誤套用手機兩排排版。
   - 橫向 TV 播放列壓低高度並固定 `[上一本] [書名+2行摘要] [閱讀+開始+音量] [下一本]` 單排顯示，不再遮擋上方書本。
3. **遙控器橘色選框防閃動／防亂跳**（`e8ca1eb`）
   - `MainActivity.java` 原生攔截 `DPAD_UP / DOWN / LEFT / RIGHT` 轉發至單一 JS `keydown` 通道，並停用 Android 8（API 26+）的 `setDefaultFocusHighlightEnabled(false)`。
   - `tvNavigation.ts` 排除 `tabindex="-1"`（不再跳進底部頁碼圓點）、改為同軸重疊優先演算法、支援設定頁音量滑桿合成左右鍵。
   - `HeroCarousel.tsx` 移除封面 `<img>` 的 `key` 避免切書閃縮；`App.tsx` 過濾合成 `pointerdown`。
4. **新增《蹦蹦跳跳的我》主題曲並同步更新網頁版與 Release `v1.0.1`**（`b9f302b`）

---

## 4. 常用維護指令（於 `C:\Users\user\claudecode\leabooks-cinema` 執行）

```powershell
# 1. 新增繪本或於 music\songs\ 放入新 .mp3 主題曲後重新匯入
npm run import:content

# 2. 編譯前端、同步 Capacitor 並打包 Android APK（輸出至 release\LeaBooks-Cinema-debug.apk）
npm run build:apk

# 3. 推送更新（自動觸發 Cloudflare Pages 更新 https://leabooks-cinema.pages.dev）
git add <files>
git commit -m "..."
git push

# 4. 發布新版 GitHub Release 並掛載 APK
gh release create v1.0.2 "release\LeaBooks-Cinema-debug.apk" --repo chingfonlee/leabooks-cinema --target main --title "Lea Books Cinema v1.0.2" --notes "..."
```

---

## 5. 待辦／交接注意事項

- 若新增其他繪本主題曲，只需將 `<中文書名>.mp3` 放入 `C:\Users\user\claudecode\leabooks-cinema\music\songs\`，再依序執行 `npm run import:content` → `npm run build:apk` → `git push` → `gh release create`。
- `music/` 資料夾與 `release/*.apk` 皆在 `.gitignore` 中，換機器開發時需確認本機有 `music/songs/` 原始音檔（已匯入的 `public/books/_songs/*.mp3` 則已提交進 Git）。
- 若要正式上架或跨機器覆蓋安裝 APK，建議後續補上固定 release keystore 簽章設定。
