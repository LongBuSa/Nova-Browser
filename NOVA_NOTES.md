# Nova Browser 1.0.0 — Ghi chú build

**Nhà phát triển: LongBuSa — Telegram: @longbusa (https://t.me/longbusa)**
Package: `vn.vxnqr.nova` • Version: 1.0.0 (versionCode 1) • minSdk 24, targetSdk 34

## Kết quả cuối

| Hạng mục | Giá trị |
|---|---|
| APK release | **75.064 byte** (~73 KB) |
| SHA-256 | `8204c5f57ba5c4cce0bf0ea5d9bb8735b519f2ed11ff0e04de8c818c0fb24042` |
| Mục tiêu ≤ 1 MB (1.048.576 byte) | **ĐẠT — chỉ bằng 7,2% ngân sách** |
| classes.dex | 94.428 byte (nén còn 44.126), 674 method, 77 class — single dex |
| resources.arsc | 10.776 byte |
| AndroidManifest.xml | 3.900 byte |
| Icon | 1.427 byte |
| Chữ ký | apksigner v2 **true**, v3 **true**, 1 signer, cert CN=LongBuSa |
| testzip | OK |
| aapt2 dump badging | package vn.vxnqr.nova, sdk 24, target 34, MainActivity launchable |
| Trạng thái test | **Chưa test trên máy thật** (không có thiết bị/emulator) |

## So sánh kích thước

| Trình duyệt | Kích thước APK | Công nghệ chính |
|---|---|---|
| **Nova Browser 1.0.0** | **75.064 byte** | Pure Java, 0 thư viện, WebView hệ thống |
| Velo Browser | 1.361.743 byte (~1,3 MB) | Kotlin, Material 3 |
| Yue Browser | ~5,1 MB | Kotlin + Rust |

Nova nhẹ hơn Velo **~18 lần**, nhẹ hơn Yue **~68 lần**.

## So sánh tính năng (trung thực)

| Tính năng | Nova | Velo | Yue |
|---|---|---|---|
| Đa tab + chuyển tab có thumbnail | Có | Có | Có |
| Chặn quảng cáo | Có (~450 host tự biên, binary search) | Có (~104k luật) | Có (adblock-rust, 21k luật) |
| Chặn popup + đếm quảng cáo đã chặn | Có | Có | Có |
| Tab ẩn danh (process riêng + FLAG_SECURE) | Có | Có | Có |
| Tải file + bắt link media (mp4/m3u8/mp3/webm) | Có (DownloadManager) | Có (4 luồng) | Có (HLS downloader) |
| Chế độ máy tính (đổi User-Agent) | Có | Có | Có |
| Cỡ chữ 50–200% | Có | Có | Có |
| Chế độ đọc | Có (JS trích xuất) | Có | Có |
| Xem mã nguồn trang | Có | Có | Có |
| Tìm trong trang | Có | Có | Có |
| Dấu trang + lịch sử (SQLite) | Có | Có | Có |
| Gợi ý tìm kiếm (Google Suggest) | Có | Có | Có |
| Chọn công cụ tìm kiếm (Google/DuckDuckGo/Bing/Cốc Cốc) | Có | Có | Có |
| Giao diện tối / AMOLED + màu nhấn + theme-color | Có | Có | Có |
| PiP + phát nhạc nền | Có | Có | Có |
| Tạo mã QR offline (encoder thuần Java tự viết) | Có | Có | Có |
| Quét mã QR | Qua intent app quét ngoài | Có | Có (camera tích hợp) |
| Dịch trang | Có (Google Translate proxy) | Có | Có |
| Userscript .user.js (@match, document-start/end) | Có | Có | Có |
| Lưu mật khẩu (AndroidKeyStore AES-256-GCM) | Có | Có | Có (vault) |
| Kiểm tra cập nhật OTA (GitHub Releases API) | Có (code sẵn; repo chưa publish release nên sẽ báo lỗi kiểm tra) | Có | Có |
| Dọn link sạch (xóa utm/fbclid/gclid...) | Có | Có | Có |
| Lưu trang offline .mht | Có | Có | Có |
| Chụp ảnh màn hình | Có | Có | Có |
| In / Lưu PDF | Có | Có | Có |
| Xem/sửa/xóa cookie | Có | Có | Có |
| Thông tin trang | Có | Có | Có |
| Kéo xuống làm mới (tự viết) | Có | Có | Có |
| Đồng bộ Google Drive | Không (đã cắt) | **Có** | Không |
| DoH / DoT / VPN | Không (đã cắt) | Có (DoH) | Có (DoH VPN Rust) |
| Tải video đa luồng / HLS chuyên dụng | Không (chỉ DownloadManager 1 luồng) | **Có (4 luồng)** | **Có (HLS)** |
| Quét QR bằng camera tích hợp | Không (intent app ngoài) | Có | **Có** |
| Engine chặn quảng cáo Rust 21k luật | Không (danh sách host gọn) | Không | **Có** |

**Kết luận trung thực:** Nova thắng áp đảo về kích thước và độ gọn (0 thư viện, khởi động nhẹ),
đủ đầy đủ tính năng duyệt web hằng ngày. Nova thua Velo/Yue ở: luật chặn quảng cáo ít hơn
nhiều (~450 host so với 21k–104k luật), không có DoH/VPN, không đồng bộ Drive, tải video
chỉ 1 luồng qua DownloadManager, quét QR phải nhờ app ngoài.

## Tính năng đã cắt và lý do

1. **DoH/DoT VPN thật** — cần native VPN service + thư viện mạng, vượt ngân sách 1 MB.
2. **Đồng bộ Google Drive** — cần Google Play Services / thư viện OAuth, nặng và cần tài khoản.
3. **Engine chặn quảng cáo Rust (21k luật)** — cần native .so Rust, phá vỡ mục tiêu pure Java 0 native.
4. **Quét QR bằng camera tích hợp** — cần CameraX/ML Kit hoặc ZXing (thư viện ngoài); thay bằng
   intent tới app quét ngoài nếu máy có. Tạo mã QR thì vẫn làm offline bằng encoder thuần Java.

## Tính năng đã có (đầy đủ)

Đa tab + chuyển tab có thumbnail; thanh công cụ dưới đáy + thanh địa chỉ trên cùng
(sao chép/chia sẻ/sửa link); chặn quảng cáo host-list + chặn popup + đếm số đã chặn;
tab ẩn danh process riêng `:incognito` + FLAG_SECURE; tải file DownloadManager + bắt link
media hỏi tải; chế độ máy tính; cỡ chữ 50–200%; chế độ đọc; xem mã nguồn; tìm trong trang;
dấu trang + lịch sử SQLite; gợi ý tìm kiếm Google Suggest; 4 công cụ tìm kiếm; giao diện
tối/AMOLED + 6 màu nhấn + đồng bộ theme-color; PiP + phát nhạc nền; tạo QR offline;
quét QR qua intent; dịch trang; userscript .user.js; lưu mật khẩu KeyStore AES/GCM;
kiểm tra cập nhật OTA; dọn link sạch; lưu .mht; chụp màn hình; in/lưu PDF; cookie;
thông tin trang; kéo xuống làm mới tự viết. Giao diện tiếng Việt chuẩn, có dấu đầy đủ.

## QR encoder — đã kiểm chứng

Encoder QR thuần Java tự viết (`QRCode.java`, byte mode UTF-8, EC level M, version 1–10).
Đã kiểm chứng bằng 2 decoder độc lập: **OpenCV QRCodeDetector 5/5** và **ZXing 5/5**
(trong đó có link Telegram https://t.me/longbusa, google.com, HELLO WORLD, link GitHub
dài 56 ký tự, URL dài 117 ký tự lên tới version 7). Codewords đối chiếu khớp hoàn toàn
với thư viện Reed-Solomon chuẩn; format bits đối chiếu khớp bảng BCH.

Lưu ý kỹ thuật: mask 4 bị loại khỏi lựa chọn mask — mã V1 + mask 4 tuy hợp lệ theo
chuẩn (ZXing đọc được) nhưng OpenCV QRCodeDetector không nhận diện được. Encoder chỉ
dùng 7 mask còn lại, vẫn đúng chuẩn QR.

## Toolchain (nguồn tải, phiên bản)

- **JDK Temurin 21.0.13.1+2** (javac + keytool + jar): tải từ
  https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse
  (tarball 199 MB), giải nén vào `tools/jdk-21.0.13.1+2/`. Máy build ban đầu không có
  java/javac trên PATH.
- **android.jar API 34** (targetSdk 34): tải từ
  https://github.com/Sable/android-platforms/raw/master/android-34/android.jar (26 MB),
  đặt tại `tools/android.jar`. Link platform-34 chính thức của Google
  (dl.google.com/android/repository/platform-34_r01.zip) trả 404 nên dùng nguồn này.
- **Build-tools android-14** (aapt2, d8, apksigner, zipalign, dexdump): có sẵn tại
  `~/workspace/builds/PTG_LongBusa_Cleaned/micubase/tools/android-14/`.
- **Keystore mới riêng cho Nova**: `nova-release.keystore`, alias `nova`,
  CN=LongBuSa, O=Nova Browser, C=VN, RSA 2048, hạn 10.000 ngày.
  **Không dùng lại keystore của dự án Play Together.** Mật khẩu keystore KHÔNG
  ghi trong source: `build.sh` đọc từ biến môi trường `NOVA_KEYSTORE_PASS`
  hoặc file local `keystore.pass` (có trong `.gitignore`), tự sinh ngẫu nhiên
  nếu chưa có.

## Vấn đề gặp khi build (đã xử lý)

1. `PrintManager` nằm ở package `android.print`, không phải `android.app` — sửa import.
2. d8 cần `java` trên PATH — build.sh export `tools/jdk-.../bin` vào PATH.
3. **d8 crash NPE với class do javac 21 biên dịch**: javac 21 sinh attribute
   `MethodParameters` có tên null cho tham số synthetic `this$0` của inner class,
   d8 8.2.2-dev NPE khi đọc. Đã viết `strip_mp.py` (parse định dạng .class, gỡ
   attribute MethodParameters khỏi method, giữ nguyên bytecode) — chạy giữa javac
   và d8, gỡ 58 attribute. Không ảnh hưởng runtime.
4. `jar uf` trong subshell sau `cd build/dex` — dùng `jar` từ PATH thay vì đường
   dẫn tương đối.

## Build lại

```bash
cd ~/workspace/builds/NovaBrowser
./build.sh
# -> NovaBrowser-v1.0.0.apk (75.064 byte), apksigner verify v2/v3 true
```

Yêu cầu: `tools/jdk-21.0.13.1+2/` và `tools/android.jar` phải có sẵn (không đóng gói
trong source zip vì nặng ~225 MB; xem README để tải lại). Keystore `nova-release.keystore`
không có trong zip — build.sh tự tạo keystore mới nếu chưa có (cùng alias/mật khẩu).

## Hạn chế / chưa làm

- **Chưa test trên máy thật** — không có thiết bị/emulator. Build biên dịch sạch,
  ký hợp lệ, badging/dex đúng, nhưng chưa chạy thử giao diện/WebView trên Android thật.
- OTA check trỏ tới repo `vxnqr/NovaBrowser` trên GitHub — repo chưa tồn tại/publish
  release nên hiện tại sẽ báo "Không kiểm tra được cập nhật". Code OTA đã đầy đủ,
  chỉ cần publish release với tag `vX.Y.Z`.
- Chụp màn hình dùng `MediaStore.Images.Media.insertImage` (deprecated từ API 29
  nhưng vẫn chạy mọi API); thumbnail tab dùng `WebView.draw()` (chụp nội dung đang
  hiển thị).
- Mật khẩu lưu bằng KeyStore trên máy; nếu KeyStore không khả dụng (một số máy ảo)
  thì lưu im lặng thất bại (code đã bắt exception).

---

# Nova Browser 1.0.1 — Sửa bug theo ảnh chụp máy thật + rà soát toàn bộ code

Ngày: 2026-12-11. VXNQR cài 1.0.0 lên máy thật, gửi 2 ảnh chụp màn hình
(about:home và https://m.youtube.com/). Mọi bug dưới đây đều được xác minh nguyên
nhân thật trong code (đọc code + pixel-sample ảnh) trước khi sửa — không đoán mò.

## Kết quả cuối v1.0.1

| Hạng mục | Giá trị |
|---|---|
| APK release | **79.163 byte** (~77 KB) |
| SHA-256 | `3bfd4369c5fae42b38895d5b1bdcf6993a692d5d227c7e99b3480769877e025f` |
| versionCode / versionName | 2 / 1.0.1 |
| Mục tiêu ≤ 1 MB (1.048.576 byte) | **ĐẠT — chỉ bằng 7,5% ngân sách** |
| Chữ ký | apksigner v2 **true**, v3 **true**, 1 signer, cert CN=LongBuSa |
| testzip | OK |
| aapt2 dump badging | package `vn.vxnqr.nova`, versionCode 2, versionName 1.0.1, sdk 24, target 34, MainActivity launchable |
| So với 1.0.0 (75.064 byte) | +4.099 byte (thêm code sửa bug, vẫn nhẹ hơn Velo ~17 lần, nhẹ hơn Yue ~64 lần) |
| Trạng thái test | **Chưa test trên máy thật** (không có thiết bị/emulator) |

## Bug thấy trên ảnh chụp màn hình

### Bug #1 — Toast "Đã chặn 147 quảng cáo • 399 luật" hiện ngay trên about:home
- **Nguyên nhân thật (2 lớp):** (a) `tab.blocked` chỉ reset trong `loadInTab()`; `goHome()` dùng
  `loadDataWithBaseURL` trực tiếp, Back/Forward không qua `loadInTab` nên bộ đếm tích lũy
  cả tab — người dùng xem YouTube (~147 request bị chặn) rồi Back về trang chủ, số 147
  vẫn nằm đó. (b) Danh sách chặn v1.0.0 quá rộng: chặn cả CDN/hạ tầng (`gstatic.com`,
  `fonts.googleapis.com`, `cloudfront.net`, `akamai.com`...) và cả trang web nguyên
  (`facebook.com`, `youtube-nocookie.com`, `spotify.com`...) nên vừa phá trang vừa thổi
  phồng số đếm; lại có host trùng lặp nên "399 luật" cũng sai.
- **Cách sửa:** `AdBlock.java` viết lại — chỉ còn **277 host quảng cáo/theo dõi thật**,
  đã kiểm chứng bằng script (0 trùng, 0 host cấm, đủ host quảng cáo chính). `onPageStarted`
  reset `tab.blocked = 0` theo từng trang (kể cả link trong trang và Back/Forward, đồng bộ
  `synchronized (tab)`). Chuỗi toast đổi thành "Đã chặn %1$d quảng cáo **trên trang này**".
  Tắt/bật chặn quảng cáo cũng reset đếm về 0.

### Bug #2 — YouTube hiện thành danh sách chữ là các URL thô (nghiêm trọng nhất)
- **Nguyên nhân thật (2 lớp, đều trong dropdown gợi ý):** (a) `suggestList` (ListView dưới
  thanh địa chỉ) tự mở lại sau mỗi lần tải trang: `addressBar.setText(url)` trong
  `onPageStarted`/`onPageFinished`/`switchTab` kích hoạt `TextWatcher` → 300 ms sau
  `fetchSuggest(url)` → Google Suggest trả về các gợi ý hoàn thiện URL → `showSuggest()`
  hiện list mà không kiểm tra focus. List `wrap_content` ~11 dòng che gần hết WebView,
  chỉ còn thanh điều hướng dưới của chính YouTube ló ra. (b) `parseSuggest()` hỏng: trích
  **mọi** chuỗi trong ngoặc kép sau chuỗi đầu của JSON Suggest
  `["q", ["s1"...], [...], {"google:suggestsubtypes": [...]}]`, kể cả key metadata —
  đó là lý do dòng "google:suggestsubtypes" và các URL thừa xuất hiện.
- **Cách sửa:** `parseSuggest()` chỉ đọc đúng mảng thứ 2 của JSON, bỏ key `google:*`,
  giải escape `\uXXXX` đúng, tối đa 8 gợi ý. `showSuggest()` chỉ hiện khi thanh địa chỉ
  còn focus **và** chữ hiện tại vẫn khớp đúng query vừa fetch (chặn kết quả race/query cũ);
  `TextWatcher` chỉ fetch khi `addressBar.hasFocus()`; `onPageStarted`/`switchTab`/
  `navigate`/`goHome` đều ẩn list; chiều cao list giới hạn 320dp. Đã loại các giả thuyết
  khác: `shouldInterceptRequest` chỉ chặn request không phải main-frame; JavaScript bật;
  chế độ đọc không tự chạy; `Util.isMediaUrl` chỉ khớp đuôi file nên URL `videoplayback`
  của YouTube không trigger dialog media.

### Bug #3 — Trang chủ khoảng trống khổng lồ phía dưới, hint ô tìm kiếm bị cắt/lệch
- **Nguyên nhân:** `homeHtml()` chỉ padding trên, nội dung dồn lên đầu, ~60% màn hình trống;
  input thiếu `box-sizing:border-box` nên tràn; `autofocus` làm con trỏ đè lên chữ đầu của
  hint; màu nền/chữ hardcode sáng, không theo dark theme; quick link YouTube trỏ
  `www.youtube.com` thay vì `m.youtube.com`.
- **Cách sửa:** trang chủ viết lại bằng flexbox căn giữa dọc, khoảng cách cân đối, input
  `box-sizing:border-box`, bỏ `autofocus`, màu theo theme (sáng/tối/AMOLED), quick link
  `https://m.youtube.com`, nút truy cập nhanh gọn, đồng bộ.

### Bug #4 — Status bar xanh dương sáng trong khi toolbar đen
- **Nguyên nhân:** `applyThemeColor()` chỉ đổi màu 2 toolbar theo `theme-color` của trang
  (YouTube là `#0f0f0f`), không bao giờ chạm status bar (giữ `colorPrimaryDark` = accent
  xanh `#2196F3`); khi trang không có theme-color cũng không khôi phục màu accent nên sau
  khi Back từ YouTube về trang chủ toolbar vẫn đen. `styles.xml` còn đặt `colorPrimaryDark`
  là màu nền tối trong khi `colorPrimary` là xanh, lệch nhau ngay từ lúc khởi động.
- **Cách sửa:** thêm `applyBarColors(int)` đổi **cả 2 toolbar + status bar** cùng một màu,
  kèm icon status bar sáng/tối theo độ sáng màu (`isLightColor`); `applyThemeColor()` có
  race-guard (`t != cur()` thì bỏ), khôi phục màu accent khi trang không có theme-color
  hoặc parse lỗi; `styles.xml` đặt `colorPrimaryDark` = `accent_blue` ở cả Dark và Amoled;
  `onCreate` dùng `applyBarColors(accentColor())`. Nền dropdown gợi ý đổi từ trắng cứng
  `#FFFFFF` sang `?android:attr/colorBackground` theo theme.

## Bug tìm thêm khi rà soát toàn bộ code

### Bug #5 — Hai nút hamburger giống hệt nhau ở thanh công cụ dưới
- **Nguyên nhân:** `ic_tabs.xml` (4 vạch ngang) và `ic_menu.xml` (3 vạch ngang) đều là icon
  vạch ngang, nhìn không phân biệt được.
- **Cách sửa:** vẽ lại `ic_tabs.xml` thành 2 tab chồng nhau (hình chữ nhật trước + viền
  trên/trái của tab sau).

### Bug #6 — contentDescription sai
- **Nguyên nhân:** `btn_back`, `btn_forward`, `btn_home` đều ghi
  `contentDescription="@string/menu_refresh"` ("Tải lại trang").
- **Cách sửa:** thêm string `nav_back`/`nav_forward`/`nav_home` ("Quay lại"/"Tiến tới"/
  "Trang chủ") và gán đúng từng nút.

### Bug #7 — Đóng tab nhảy sai tab
- **Nguyên nhân:** `closeTab()` dùng `if (currentTab >= idx) currentTab--` nên đóng tab
  **sau** tab hiện tại cũng làm `currentTab` giảm, nhảy về tab trước.
- **Cách sửa:** chỉ giảm khi đóng tab **trước** tab hiện tại; đóng tab hiện tại thì giữ
  chỉ số (tab kế tiếp thế chỗ).

### Bug #8 — PiP không hoạt động
- **Nguyên nhân:** manifest thiếu `android:supportsPictureInPicture="true"` nên
  `enterPictureInPictureMode()` trả false trên API 26+; code cũ không kiểm tra kết quả
  nên nút PiP bấm xong im lặng.
- **Cách sửa:** thêm thuộc tính vào manifest; `enterPip()` kiểm tra boolean trả về và
  toast `pip_fail` khi thất bại.

### Bug #9 — Lịch sử trùng lặp
- **Nguyên nhân:** `onPageFinished` gọi `db.addHistory` mỗi lần tải xong, kể cả reload
  và Back/Forward, không khử trùng.
- **Cách sửa:** `Db.addHistory` xóa dòng cùng URL trước khi chèn.

### Bug #10 — Userscript / helper mật khẩu chạy nhầm tab
- **Nguyên nhân:** `runScripts()` và `injectPasswordHelper()` dùng `cur()` (tab hiện tại)
  thay vì tab vừa tải xong; đổi tab nhanh trong lúc tải làm script chạy nhầm tab.
- **Cách sửa:** truyền đúng `Tab` vào cả hai hàm (`runScripts(Tab, url, start)`,
  `injectPasswordHelper(Tab, url)`).

### Bug #11 — Helper mật khẩu chạy trong tab ẩn danh
- **Nguyên nhân:** `injectPasswordHelper` + `NovaBridge.savePass` vẫn chạy trong
  `IncognitoActivity`, hỏi lưu mật khẩu từ phiên ẩn danh.
- **Cách sửa:** bỏ qua helper khi `isIncognito()`.

### Bug #12 — Race khi đổi màu theme theo trang
- **Nguyên nhân:** callback `evaluateJavascript` bất đồng bộ; nếu người dùng đổi tab trước
  khi callback về thì màu của tab cũ áp lên toolbar.
- **Cách sửa:** race-guard `t != cur()` thì bỏ qua kết quả.

### Bug #13 — Back không đóng dropdown gợi ý
- **Nguyên nhân:** `onBackPressed` đi thẳng vào `WebView.goBack()` dù `suggestList` đang mở.
- **Cách sửa:** Back đóng dropdown trước, chỉ khi list đã ẩn mới đi tiếp lịch sử WebView.

### Bug #14 — Link `target=_blank` không bao giờ mở
- **Nguyên nhân:** `onCreateWindow` return false cả hai nhánh, kể cả khi tắt chặn popup.
- **Cách sửa:** khi tắt chặn popup, mở popup vào tab mới qua `WebViewTransport`.

### Bug #15 — Nút "Tiếp" trong Tìm trong trang
- **Nguyên nhân:** nút "Tiếp" gọi `findAllAsync` lại từ đầu thay vì `findNext(true)`.
- **Cách sửa:** lần đầu `findAllAsync`, các lần sau `findNext(true)` (cờ `searched`); thêm
  `FindListener` toast khi không có kết quả; đóng dialog thì `clearMatches()` + gỡ listener.

### Bug #16 — Thumbnail tab trắng / giật / tốn RAM
- **Nguyên nhân:** `captureThumb` vẽ WebView chưa attach (tab nền) → bitmap trắng; gọi lại
  mỗi lần `getView` không cache, không recycle.
- **Cách sửa:** chỉ chụp khi WebView đã attach và có kích thước, cache bitmap theo `Tab.thumb`,
  recycle thumbnail cũ khi trang tải xong hoặc đóng tab.

### Bug #17 — Kéo làm mới cướp touch / spinner tắt sai lúc
- **Nguyên nhân:** `PullRefreshLayout.onInterceptTouchEvent` giữ luồng touch, không trả lại
  WebView khi người dùng kéo ngược lên; spinner ẩn sau delay cố định 1200 ms dù trang
  chưa tải xong.
- **Cách sửa:** hủy kéo và trả touch stream khi kéo ngược qua điểm bắt đầu; bỏ delay 1200 ms,
  spinner chỉ tắt khi `onPageFinished`/`onReceivedError`.

### Bug #18 — Lỗi tải trang chính không báo gì trên API 23+
- **Nguyên nhân:** chỉ override `onReceivedError` bản 3 tham số (deprecated); từ API 23 hệ
  thống gọi bản `WebResourceRequest`/`WebResourceError` thay thế.
- **Cách sửa:** override thêm bản API 23+, chỉ báo lỗi main-frame.

### Bug #19 — Tải file thất bại im lặng trên API 24–28
- **Nguyên nhân:** `DownloadManager` cần quyền runtime `WRITE_EXTERNAL_STORAGE` trên
  API < 29 nhưng `downloadFile` không xin quyền.
- **Cách sửa:** xin quyền khi cần, lưu `pendingDownloadUrl`, tải tiếp trong
  `onRequestPermissionsResult` khi được cấp.

### Bug #20 — Link ngoài mở đè lên trang đang xem
- **Nguyên nhân:** `onNewIntent` gọi `navigate()` vào tab hiện tại, mất trang đang xem.
- **Cách sửa:** mở link ngoài vào tab mới.

### Bug #25 — So sánh version cập nhật sai
- **Nguyên nhân:** `checkUpdate` dùng `found.replace("v", "")` — xóa **mọi** chữ 'v' trong tag.
- **Cách sửa:** `stripV()` chỉ bỏ prefix "v" đầu tag.

### Bug #26 — Lưu offline toast "đã lưu" trước khi biết kết quả
- **Nguyên nhân:** `saveWebArchive` chạy bất đồng bộ, code cũ toast thành công ngay cả khi
  lưu thất bại.
- **Cách sửa:** dùng bản `saveWebArchive` có callback (API 21+), toast theo kết quả thật.

### Bug #27 — Chụp màn hình dùng API deprecated
- **Nguyên nhân:** `MediaStore.Images.Media.insertImage` deprecated từ API 29.
- **Cách sửa:** API 29+ dùng MediaStore API với `RELATIVE_PATH` `Pictures/Nova`; API cũ
  giữ `insertImage`.

### Bug #31 — Chế độ đọc hiện chữ tiếng Việt dạng `\uXXXX`
- **Nguyên nhân:** `evaluateJavascript` trả chuỗi JSON-escape; code cũ chỉ xử lý `\n`, `\"`,
  `\\` nên ký tự tiếng Việt dạng `\uXXXX` hiện nguyên.
- **Cách sửa:** thêm `unescapeJson()` giải đúng `\uXXXX`, `\n`, `\t`, `\r`, `\"`, `\\`, `\/`.

### Bug #34 — Đóng tab cuối thoát luôn app
- **Nguyên nhân:** đóng tab cuối gọi `finish()` ngay cả khi mở từ màn chuyển tab.
- **Cách sửa:** đóng tab cuối thì về trang chủ thay vì thoát app.

### Bug #46 — Quản lý cookie chỉ xem + xóa hết, không sửa được
- **Nguyên nhân:** ghi chú 1.0.0 nói "xem/sửa/xóa cookie" nhưng code chỉ xem và xóa hết.
- **Cách sửa:** thêm nút "Thêm / sửa cookie" (`CookieManager.setCookie` + `flush()`).

### Bug #49 — Bộ đếm quảng cáo mất đếm do race
- **Nguyên nhân:** `shouldInterceptRequest` chạy trên nhiều thread, `tab.blocked++` không
  đồng bộ có thể mất đếm.
- **Cách sửa:** tăng đếm trong `synchronized (tab)`.

### Bug #50 — Ghi SQLite trên UI thread gây giật
- **Nguyên nhân:** `onPageFinished` ghi lịch sử trực tiếp trên UI thread mỗi lần tải xong.
- **Cách sửa:** ghi lịch sử trên thread nền.

### Bug #53 — Vào PiP mà thanh công cụ vẫn hiện trong cửa sổ PiP
- **Nguyên nhân:** không ẩn toolbar khi vào chế độ PiP.
- **Cách sửa:** override `onPictureInPictureModeChanged`, ẩn/hiện 2 toolbar theo trạng thái PiP.

### Bug #55 — Mở màn hình tải xuống có thể crash
- **Nguyên nhân:** `M_DOWNLOADS` gọi `startActivity(ACTION_VIEW_DOWNLOADS)` không try/catch;
  máy không có app xử lý intent này sẽ `ActivityNotFoundException`.
- **Cách sửa:** bọc try/catch, toast lỗi khi mở không được.

### Bug #56 — Dialog cài đặt chồng 2 lớp
- **Nguyên nhân:** chọn công cụ tìm kiếm xong gọi `showSettings()` lại trong khi dialog cài
  đặt cũ vẫn mở.
- **Cách sửa:** giữ tham chiếu `settingsDialog`, dismiss dialog cũ trước khi mở lại.

### Bug #74 — Đổi theme/accent làm mất hết tab đang mở
- **Nguyên nhân:** `recreate()` hủy mọi WebView trong `onDestroy` nhưng không có gì lưu URL
  các tab.
- **Cách sửa:** thêm `onSaveInstanceState` lưu `tab_urls` + `current_tab`; `onCreate` khôi
  phục lại các tab từ đó.

### Bug #78 — Quyền thừa
- **Nguyên nhân:** khai báo `FOREGROUND_SERVICE` nhưng không có foreground service nào.
- **Cách sửa:** bỏ quyền khỏi manifest.

## Thay đổi giao diện v1.0.1
- Trang chủ căn giữa dọc (flexbox), khoảng cách cân đối, nút truy cập nhanh gọn hơn,
  quick link YouTube trỏ `m.youtube.com`.
- Màu sắc nhất quán toàn app: toolbar + status bar cùng màu theo theme-color từng trang
  (hoặc màu accent khi trang không có theme-color); icon status bar sáng/tối theo màu nền;
  `colorPrimaryDark` đồng bộ `accent_blue` ở Dark/AMOLED; dropdown gợi ý theo theme.
- Sửa mọi chỗ chữ bị cắt: hint ô tìm kiếm trang chủ (`box-sizing:border-box`, bỏ
  `autofocus`), số tab, toast đếm quảng cáo ("trên trang này").
- Icon tab chuyển đổi vẽ lại, phân biệt rõ với nút menu; contentDescription đúng từng nút.

## Đã kiểm chứng là KHÔNG phải bug (giả thuyết đã loại)
- `Vault` (KeyStore AES-256-GCM, IV ngẫu nhiên) và `Userscript.matches` đúng.
- `QRCode.java` đã kiểm chứng 5/5 bằng OpenCV và ZXing ở v1.0.0.
- `Util.isMediaUrl` chỉ khớp đuôi file nên URL `videoplayback` của YouTube không gây
  dialog tải media — không liên quan bug #2.

## Hạn chế còn lại
- **Chưa test trên máy thật** — không có thiết bị/emulator. Build biên dịch sạch, ký hợp
  lệ, badging/dex đúng; VXNQR cần cài lên máy và kiểm tra lại 2 màn hình đã báo bug.
- OTA check trỏ tới repo `vxnqr/NovaBrowser` trên GitHub — repo chưa tồn tại/publish
  release nên hiện tại sẽ báo "Không kiểm tra được cập nhật". Code OTA đã đầy đủ,
  chỉ cần publish release với tag `vX.Y.Z`.

---

## v1.0.2 (2026-12-11) — Rà soát toàn bộ, sửa userscript + ẩn danh, trang chủ Google, giao diện Navy + Gold

VXNQR báo vẫn còn nhiều bug (userscript, tab ẩn danh) và yêu cầu: trang chủ mặc định là Google,
gỡ các web nhanh khác, làm lại giao diện đẹp và sang trọng. Đợt này rà soát lại toàn bộ code
(MainActivity.java 2030 dòng, Userscript.java, IncognitoActivity.java và các file còn lại) và
tìm thêm 33 bug (#79–#111), tiếp nối đánh số từ v1.0.1 (#78).

### Bug đã sửa — Userscript (#79–#87)

- **#79 — Userscript document-start chạy quá muộn.** Nguyên nhân: chạy trong
  `onPageStarted`, lúc đó WebView có thể còn đang ở ngữ cảnh JS của trang cũ; script
  "document-start" thực tế chạy sau khi trang mới đã bắt đầu tải. Sửa: chạy trong
  `onPageCommitVisible` (API 23+, minSdk 24) với cờ `Tab.startScriptsDone` chống chạy
  2 lần cho cùng một lần điều hướng; `onPageFinished` chỉ là fallback nếu
  `onPageCommitVisible` chưa từng được gọi.
- **#80 — Userscript chạy trong tab ẩn danh.** Nguyên nhân: `runScripts` không kiểm tra
  chế độ ẩn danh. Sửa: bỏ qua toàn bộ script khi `isIncognito()` (kể cả document-start
  lẫn document-end).
- **#81 — Không có cách nào đưa file .user.js vào app.** Nguyên nhân: thư mục
  `Userscripts` nằm trong `getExternalFilesDir` (`Android/data/...`), bị scoped storage
  ẩn, người dùng không tìm thấy để copy file vào; app cũng không có chức năng nhập.
  Sửa: thêm nút "Nhập userscript" dùng SAF `ACTION_OPEN_DOCUMENT` (`text/*` +
  `application/javascript`), copy file vào thư mục Userscripts qua `ContentResolver`.
- **#82 — Màn hình userscript chỉ liệt kê, không bật/tắt/xóa được.** Nguyên nhân:
  `showUserscripts` chỉ hiển thị tên. Sửa: bấm vào script để bật/tắt (lưu trạng thái
  theo tên file vào SharedPreferences `us_off_<tên file>`, mặc định bật), bấm giữ để
  xóa (hộp thoại xác nhận), thêm nút "Nhập userscript".
- **#83 — Không hỗ trợ `@exclude`.** Nguyên nhân: parser chỉ đọc `@match`/`@include`.
  Sửa: `Userscript.java` đọc `@exclude`, `@exclude` thắng `@match` trong `matches()`.
- **#84 — `Pattern.compile` chạy mỗi lần match.** Nguyên nhân: `matches()` biên dịch
  regex lại cho mỗi script mỗi lần tải trang. Sửa: biên dịch một lần lúc `parse()`,
  cache trong `Script.matchPatterns` / `excludePatterns`.
- **#85 — Thứ tự chạy userscript ngẫu nhiên.** Nguyên nhân: `loadAll` dùng thứ tự
  `listFiles()` (không đảm bảo). Sửa: sắp xếp theo tên file.
- **#86 — Script thêm khi app đang chạy không được nạp.** Nguyên nhân: `loadScripts`
  chỉ chạy một lần trong `onCreate`. Sửa: `onResume` so sánh `lastModified` của thư
  mục, nạp lại khi thư mục thay đổi.
- **#87 — Script chạy trên URL không phải web.** Nguyên nhân: `runScripts` không
  kiểm tra scheme. Sửa: chỉ chạy trên `http(s)://`, bỏ qua `about:home`,
  `view-source:`, `data:`.

### Bug đã sửa — Tab ẩn danh (#88–#94)

- **#88 — Ẩn danh dùng chung thư mục dữ liệu WebView với tab thường (rò rỉ dữ liệu).**
  Nguyên nhân: process `:incognito` không gọi `WebView.setDataDirectorySuffix`, nên
  cookie/cache/localStorage ẩn danh ghi xuống cùng thư mục `app_webview` và rò sang
  tab thường. Sửa: `IncognitoActivity.attachBaseContext` gọi
  `WebView.setDataDirectorySuffix("incognito")` (API 28+, trước khi WebView đầu tiên
  được tạo trong process). Không đặt trong static block — static block cũng chạy ở
  process chính khi class literal bị tham chiếu.
- **#89 — URL ẩn danh bị lưu vào savedInstanceState.** Nguyên nhân:
  `onSaveInstanceState` lưu URL của mọi tab. Sửa: bỏ qua tab ẩn danh (không lưu
  `tab_urls` khi `isIncognito()`).
- **#90 — Màn hình mật khẩu hiển thị trong ẩn danh.** Nguyên nhân: `showPasswords`
  không kiểm tra chế độ ẩn danh. Sửa: hiện thông báo "Tab ẩn danh không xem mật khẩu
  đã lưu" thay vì mở danh sách.
- **#91 — `savePass` lưu sai host khi đổi tab nhanh.** Nguyên nhân: `NovaBridge.savePass`
  không kiểm tra ẩn danh và dùng `cur()` (tab hiện tại) thay vì tab đã capture lúc
  hiện hộp thoại. Sửa: kiểm tra ẩn danh, dùng `capTab` đã capture, lấy host từ
  `capTab.url`.
- **#92 — Thoát ẩn danh không xóa cookie/storage/cache.** Nguyên nhân: đóng activity
  ẩn danh chỉ hủy WebView, dữ liệu còn lại trên đĩa. Sửa: `onDestroy` của activity
  ẩn danh xóa toàn bộ cookie, WebStorage và cache của process.
- **#93 — PiP không bật được trong ẩn danh.** Nguyên nhân: `IncognitoActivity` thiếu
  `supportsPictureInPicture` trong manifest. Sửa: thêm
  `android:supportsPictureInPicture="true"` cho activity này.
- **#94 — Dấu trang lưu được từ tab ẩn danh.** Nguyên nhân: `toggleBookmark` không
  kiểm tra ẩn danh. Sửa: chặn, hiện "Tab ẩn danh không thêm dấu trang".

### Bug đã sửa — Khác (#95–#110)

- **#95 — Không có cách nào thêm dấu trang.** Nguyên nhân: `toggleBookmark()` là
  dead code (định nghĩa nhưng không gọi ở đâu). Sửa: thêm menu "Thêm dấu trang"
  (`M_ADD_BOOKMARK = 31`), gọi `toggleBookmark()`.
- **#96 — Crash "trying to use a recycled bitmap" khi đóng tab.** Nguyên nhân:
  `onPageFinished` và `closeTab` gọi `thumb.recycle()` trong khi màn chuyển tab vẫn
  đang vẽ bitmap đó. Sửa: chỉ gán `thumb = null`, không recycle (để GC thu hồi).
- **#97 — Một URL media mở nhiều dialog chồng nhau.** Nguyên nhân: `onShowFileChooser`
  / media dialog không có guard. Sửa: cờ `mediaDialogOpen`, chỉ mở 1 dialog tại một
  thời điểm.
- **#98 — Tìm trong trang không reset khi đổi từ khóa.** Nguyên nhân: `findAllAsync`
  chỉ gọi khi bấm "Tìm", đổi chữ không tìm lại. Sửa: `TextWatcher` gọi lại tìm kiếm
  khi query thay đổi (không reset vị trí về đầu một cách vô cớ như bug cũ).
- **#99 — Cờ đã dịch không xóa khi rời trang đã dịch.** Nguyên nhân: `translatedFrom`
  chỉ set khi dịch, không clear khi điều hướng. Sửa: clear trong `loadInTab`.
- **#100 — Tải blob:/data: thất bại im lặng.** Nguyên nhân: `DownloadManager` không
  xử lý được blob/data URL, người dùng không biết vì sao không tải. Sửa: báo rõ
  "Không tải được link blob/data — thử lưu trang offline".
- **#101 — Chế độ máy tính của tab mất khi xoay màn hình.** Nguyên nhân: restore chỉ
  lưu URL, không lưu `tab.desktop`. Sửa: lưu/khôi phục mảng boolean `tab_desktop`
  (kèm helper `toBoolArray`).
- **#102 — Tab nền vẫn chạy JS, tab mới không resume.** Nguyên nhân: `switchTab`
  không pause/resume WebView. Sửa: pause tab cũ (trừ khi bật phát nhạc nền),
  resume tab mới.
- **#103 — Spinner kéo-để-tải kẹt nếu `onPageFinished` không chạy.** Nguyên nhân:
  spinner chỉ ẩn trong `onPageFinished`. Sửa: ẩn thêm khi `onProgressChanged` đạt
  100%.
- **#104 — PiP luôn ép tỉ lệ 16:9.** Nguyên nhân: `enterPip` dùng tỉ lệ cố định.
  Sửa: tính từ kích thước WebView, clamp 0.42–2.39.
- **#105 — Mật khẩu tự điền không được form React nhận.** Nguyên nhân: helper gán
  `.value` trực tiếp, không dispatch sự kiện. Sửa: dispatch `input` event
  (`bubbles: true`) sau khi gán.
- **#106 — Thêm cookie trên URL không phải http(s) thất bại im lặng.** Nguyên nhân:
  `showCookies` cho phép thêm cookie cả trên `about:home`. Sửa: chỉ cho phép trên
  http(s), báo "Chỉ thêm được cookie trên trang web http(s)".
- **#107 — Gõ tìm kiếm rỗng mở Google với query rỗng.** Nguyên nhân: `navigate("")`
  không kiểm tra chuỗi rỗng. Sửa: chuỗi rỗng thì về trang chủ Google.
- **#108 — Có thể NullPointerException từ `cur()` null trong callback WebView.**
  Nguyên nhân: `onPageStarted`/`onPageFinished`/`onReceivedError`/`onProgressChanged`
  dùng `view == cur().wv` khi `cur()` có thể null (đang đóng tab cuối). Sửa: guard
  null ở đầu mỗi callback.
- **#109 — Tab khôi phục có URL rỗng hiện trang trắng.** Nguyên nhân: restore lưu
  URL rỗng thì `switchTab` không tải gì. Sửa: tab có URL rỗng thì tải Google.
- **#110 — `askedMedia` không xóa khi bấm link trong trang.** Nguyên nhân: cờ chỉ
  clear trong `loadInTab`/`goHome`. Sửa: clear trong `shouldOverrideUrlLoading` khi
  điều hướng nội bộ (để media dialog hiện lại cho trang mới khi cần).

### Trang chủ mặc định là Google (#111)

- **#111 — Trang chủ cũ là trang `about:home` tự chế với các nút web nhanh YouTube,
  Wikipedia, Cốc Cốc.** Theo yêu cầu VXNQR: trang chủ mặc định và công cụ tìm kiếm
  mặc định đều là Google; gỡ hết các nút web nhanh khác. Sửa: `goHome()` tải
  `https://www.google.com` (hoặc trang chủ người dùng đã đặt riêng trong Cài đặt),
  xóa hoàn toàn `homeHtml()` và các chuỗi/link liên quan; `prefHome()` mặc định
  `https://www.google.com`; công cụ tìm kiếm mặc định đã là Google (`prefEngine`
  mặc định 0). **Không xóa** lựa chọn công cụ tìm kiếm khác trong Cài đặt — người
  dùng vẫn đổi được (Google, Bing, DuckDuckGo, Cốc Cốc) nếu muốn; chỉ đổi mặc định
  và trang chủ.

### Thiết kế mới — Navy + Gold (sang trọng)

- **Bảng màu:** xanh navy sâu làm chủ đạo (`#0B1220` nền tối / `#0F1B2D` thanh công cụ /
  `#1B2A45` ô địa chỉ), accent vàng gold `#C6A15B` (mặc định). Nền sáng đổi từ trắng
  sang ngà `#FAF7F0`, chữ đậm navy `#14213D`, chữ trên nền tối là trắng kem `#F2EDE3`.
- **Thanh công cụ:** dùng màu navy (không dùng màu accent — toolbar vàng gold + icon
  trắng sẽ tương phản kém); `barColor()` mới trả về navy theo theme, `applyBarColors`
  đồng bộ cả status bar. 6 màu nhấn sang trọng trong Cài đặt: Vàng Gold, Xanh
  Sapphire, Ngọc Lục Bảo, Đỏ Rượu Vang, Tím Hoàng Gia, Bạc Bạch Kim.
- **Ô địa chỉ:** nền navy `#1B2A45`, bo tròn 20dp, viền đổi màu theo focus (vàng gold
  khi focus, xanh navy nhạt khi thường) — vẽ bằng `GradientDrawable` trong code theo
  màu nhấn người dùng chọn; chữ trắng, hint xám xanh `#9AA7BD`.
- **Thanh tiến trình:** màu vàng gold. Đường viền vàng gold 1dp ngăn cách nội dung và
  thanh công cụ dưới (cao 56dp thay cho 52dp).
- **Màn chuyển tab:** thẻ tab dạng card — nền navy `#131E33`, viền vàng mờ, bo góc
  12dp, tiêu đề trắng kem, URL xám xanh, ảnh thu nhỏ nền navy.
- **Trang chủ:** chính là Google — không còn trang tự chế với khoảng trống thừa.
- Chỉ dùng màu, vector drawable và layout có sẵn trong `res` (không thêm thư viện,
  không thêm ảnh nặng) nên APK vẫn dưới 1 MB.

### Build 1.0.2

- APK `NovaBrowser-v1.0.2.apk`: **83.333 byte** (versionCode 3, versionName 1.0.2).
  aapt2 badging: `vn.vxnqr.nova`, sdk 24, target 34. apksigner v2/v3 true, 1 signer,
  testzip OK, 20 entries, single dex.
- **Chưa test trên máy thật** (không có thiết bị/emulator). Build biên dịch sạch,
  ký hợp lệ, badging/dex đúng; dex chứa `onPageCommitVisible` và
  `setDataDirectorySuffix`; không còn `homeHtml`/quick link cũ trong code.
- OTA check vẫn trỏ tới repo `vxnqr/NovaBrowser` trên GitHub — repo chưa tồn tại/
  publish release nên hiện tại sẽ báo "Không kiểm tra được cập nhật". Code OTA đã
  đầy đủ, chỉ cần publish release với tag `vX.Y.Z`.

---

# Nova Browser 1.0.3 (2026-12-11, ~02:40 +07)

- APK: `NovaBrowser-v1.0.3.apk`, **87.497 byte**, versionCode 4, versionName 1.0.3,
  package `vn.vxnqr.nova`, SHA-256 `7af18b498e09f8a47aca4ff3a30d5c788ae3a9a5ea2b5a7f90a7b83cf5646919`
- apksigner v2/v3 true, testzip OK, aapt2 badging đúng. **Chưa test trên máy thật.**
- Nguồn sửa theo 3 báo cáo của VXNQR sau khi test 1.0.2 trên máy thật, cộng
  follow-up xác nhận triệu chứng chính: **dữ liệu ẩn danh rò sang tab thường**.
  Ưu tiên cao nhất của bản này là chặn mọi đường rò rỉ đó.

## A. Tab ẩn danh — chặn rò rỉ dữ liệu sang tab thường (ưu tiên cao nhất)

Kiểm chứng lại cơ chế cách ly chính: `WebView.setDataDirectorySuffix("incognito")`
được gọi trong `IncognitoActivity.attachBaseContext()` — tức là TRƯỚC `onCreate()`
và trước khi WebView đầu tiên của process `:incognito` được tạo — đúng thứ tự
Android yêu cầu. Không có Application class hay ContentProvider nào tạo WebView
trước đó. Tuy nhiên chỉ dựa vào 1 cơ chế là không đủ (trên API 24–27 không có
API này; nếu WebView của máy không tôn trọng suffix thì vẫn rò), nên bản này
chặn từng đường rò rỉ có thể tìm được bằng đọc code, theo hướng "phòng thủ
nhiều lớp": suffix + không ghi + không đọc + xóa sạch khi thoát + tự kiểm tra.

### Các đường rò rỉ đã chặn (mỗi bug có nguyên nhân + cách sửa)

- **Bug #112 — Db lịch sử/dấu trang mở từ process ẩn danh.** `MainActivity.onCreate()`
  gọi `new Db(this)` vô điều kiện, nên `IncognitoActivity` cũng mở cùng file
  `nova.db` từ process `:incognito` — 2 process cùng mở 1 file SQLite dễ gây
  `database is locked` / hỏng DB, và mở đường đọc dữ liệu thường từ phiên ẩn
  danh. **Sửa:** chỉ mở Db khi `!isIncognito()` (`db = null` trong ẩn danh);
  mọi chỗ dùng `db` đã có guard ẩn danh (`onPageFinished`, `toggleBookmark`,
  `showBookmarks`, `showHistory`).
- **Bug #113 — Dữ liệu form bị lưu trong ẩn danh.** `WebSettings` mặc định
  `setSaveFormData(true)` — WebView lưu tên đăng nhập/chữ đã gõ xuống thư mục
  dữ liệu WebView. **Sửa:** trong `createWebView`, nếu ẩn danh thì
  `s.setSaveFormData(false)`.
- **Bug #114 — Mở thêm cửa sổ ẩn danh từ trong ẩn danh.** Menu "Tab ẩn danh"
  trong `IncognitoActivity` lại `startActivity(IncognitoActivity)` — tạo thêm
  1 activity ẩn danh với danh sách tab riêng, stack Back rối, người dùng tưởng
  tab đã đóng nhưng còn. **Sửa:** đang ở ẩn danh thì chỉ `newTab(null, true)` +
  `goHome()` trong cửa sổ hiện tại.
- **Bug #115 — Menu "Tải xuống" mở danh sách tải hệ thống từ ẩn danh.** Lộ toàn
  bộ file đã tải ở tab thường. **Sửa:** chặn trong `onMenuAction` (toast).
- **Bug #116 — Dịch trang trong ẩn danh.** `M_TRANSLATE` gửi URL ẩn danh sang
  Google Translate proxy (bên thứ ba). **Sửa:** chặn trong `onMenuAction`.
- **Bug #117 — Xem dấu trang/lịch sử từ ẩn danh.** `showBookmarks()` /
  `showHistory()` không có guard — từ ẩn danh thấy toàn bộ dấu trang/lịch sử
  tab thường; nút "Xóa hết" trong lịch sử còn xóa sạch lịch sử thường. Đây là
  đường rò rỉ NGƯỢC (thường → ẩn danh) nhưng cùng 1 lỗi gốc: phiên ẩn danh
  đọc được dữ liệu thường. **Sửa:** guard đầu 2 hàm (toast + return).
- **Bug #118 — Gợi ý tìm kiếm gửi từng phím gõ sang Google trong ẩn danh.**
  `fetchSuggest()` gọi Google Suggest với từng ký tự người dùng gõ — rò rỉ nội
  dung gõ sang bên thứ ba. **Sửa:** ẩn danh thì ẩn dropdown và return ngay.
- **Bug #119 — Tải file trong ẩn danh.** `downloadFile()` lưu xuống thư mục
  Downloads công khai + hiện trong giao diện tải hệ thống — file ẩn danh tồn
  tại vĩnh viễn sau khi thoát ẩn danh. **Sửa:** chặn trong `downloadFile()`
  (toast "Tab ẩn danh không tải file xuống").
- **Bug #120 — Lưu trang offline .mht trong ẩn danh.** Ghi nội dung trang ẩn
  danh ra bộ nhớ ngoài. **Sửa:** chặn đầu `saveOffline()`.
- **Bug #121 — Chụp màn hình trong ẩn danh.** `takeScreenshot()` dùng
  `wv.draw()` — VÒNG QUA `FLAG_SECURE` (chỉ chặn chụp màn hình hệ thống) và
  lưu ảnh trang ẩn danh vào `Pictures/Nova` vĩnh viễn. **Sửa:** chặn đầu
  `takeScreenshot()`.
- **Bug #122 — Quản lý userscript từ ẩn danh.** `showUserscripts()` cho nhập/xóa
  file script trong thư mục DÙNG CHUNG với tab thường — script nhập từ ẩn danh
  sẽ chạy ở tab thường. **Sửa:** chặn đầu `showUserscripts()`.
- **Bug #123 — Dọn dẹp khi thoát ẩn danh chưa đủ.** `onDestroy()` chỉ xóa
  cookie + WebStorage. Cache trên đĩa (ảnh/CSS/JS của trang ẩn danh) và dữ
  liệu form còn sót. **Sửa:** trước khi `destroy()` từng WebView trong phiên
  ẩn danh, gọi `clearCache(true)` + `clearFormData()`; thêm
  `removeSessionCookies(null)` (cookie phiên không bị `removeAllCookies` xóa
  đồng bộ ngay).
- **Bug #124 — Không có cách nào biết suffix có hoạt động trên máy thật không.**
  Nếu WebView của máy không tôn trọng `setDataDirectorySuffix` thì mọi cách ly
  cookie/cache/localStorage đều vô hiệu mà app không báo gì. **Sửa:** tự kiểm
  tra trong `onPageFinished` của phiên ẩn danh — sau lần tải trang thứ 2 (để
  tránh báo nhầm khi thư mục chưa kịp tạo ở lần đầu), kiểm tra thư mục
  `app_webview_incognito` có tồn tại không (API 28+); nếu không thì toast cảnh
  báo 1 lần "Cảnh báo: cách ly ẩn danh không hoạt động trên máy này". Chỉ cảnh
  báo, không crash.
- **Bug #125 — Đổi theme/accent trong ẩn danh làm mất hết tab.** `recreate()`
  hủy activity; `onSaveInstanceState` cố tình không lưu URL ẩn danh (bug #89)
  nên tab không khôi phục được. **Sửa:** thêm `applyThemeChange()` — trong ẩn
  danh chỉ áp trực tiếp những gì áp được (màu thanh công cụ, status bar, ô địa
  chỉ, thanh tiến trình) mà không `recreate()`; theme đầy đủ áp khi mở phiên
  ẩn danh mới. Tab thường vẫn `recreate()` bình thường.
- **Bug #126 — Auto Backup đám mây sao lưu cả thư mục WebView.** `allowBackup`
  mặc định bao gồm `app_webview` và `app_webview_incognito` — dữ liệu ẩn danh
  còn sót có thể bị sao lưu lên tài khoản Google. **Sửa:** thêm
  `res/xml/backup_rules.xml` loại 2 thư mục này khỏi backup
  (`android:fullBackupContent="@xml/backup_rules"`); dấu trang/lịch sử
  (`nova.db`) vẫn được sao lưu bình thường.
- **API 24–27 (không có `setDataDirectorySuffix`):** trên các máy này ẩn danh
  dùng chung thư mục dữ liệu WebView với tab thường — chỉ còn lớp dọn dẹp khi
  thoát (bug #92 + #123) bảo vệ. Đã ghi rõ giới hạn này; không có cách tách
  thư mục nào khác trên API < 28 mà không dùng thư viện ngoài.

### Những chỗ đã kiểm tra và KHÔNG rò rỉ (đã đúng từ 1.0.2)

- `onPageFinished` không ghi lịch sử trong ẩn danh (`!isIncognito()` guard);
  `toggleBookmark` không lưu dấu trang trong ẩn danh; `savePass` /
  `injectPasswordHelper` / `runScripts` bỏ qua ẩn danh; `onSaveInstanceState`
  không lưu URL ẩn danh; `onDestroy` xóa cookie/WebStorage; `FLAG_SECURE` bật
  trong `onCreate`; `WebView.setDataDirectorySuffix` gọi đúng lúc trong
  `attachBaseContext` (API 28+).

## B. Userscript chạy ngay trong trang sau khi nhập

- **Trước đây:** nhập file `.user.js` bằng SAF chỉ lưu vào thư mục Userscripts,
  script chỉ chạy ở lần tải trang sau. VXNQR báo muốn chạy luôn.
- **Sửa:** thêm `runScriptNow(script, fromImport)` — inject bằng
  `evaluateJavascript` với đúng nội dung script vào tab hiện tại, tôn trọng
  `@match`/`@exclude` với URL hiện tại (dùng `Userscript.matches()` đã có),
  chỉ chạy trên http(s), không chạy trong ẩn danh (giữ quy tắc đã có).
  - Sau khi nhập xong (`importScriptFromUri`): tìm script vừa nhập và gọi
    `runScriptNow(..., true)`; nếu URL hiện tại không khớp `@match` thì toast
    rõ "Đã nhập <tên file> — không khớp trang này, sẽ chạy khi mở trang khớp"
    thay vì im lặng; vẫn lưu script để chạy ở các lần tải trang sau.
  - Màn quản lý userscript: chạm vào 1 script mở bảng chọn 3 mục — **"Chạy
    ngay"** (mới), "Bật script"/"Tắt script", "Xóa". Trước đây chạm là bật/tắt
    ngay, không có cách nào chạy script đã lưu trong trang đang mở.
  - Nếu script đang tắt thì toast "Script đang tắt, bật lên rồi chạy"; nếu chưa
    mở trang web thì toast "Mở một trang web rồi chạy script".
  - Xóa script tách thành helper `deleteScript()` dùng chung cho bấm giữ và
    bảng chọn (trước đây code xóa lặp 2 nơi).
- Chuỗi mới trong `strings.xml`: `userscript_run_now`, `userscript_ran`,
  `userscript_no_match`, `userscript_no_page`, `userscript_disabled`,
  `userscript_imported_run`, `userscript_imported_nomatch`.

## C. Bộ đếm chặn quảng cáo chỉ hiện số quảng cáo đã chặn

- **Trước đây:** toast khiên và màn thông tin trang hiện dạng
  "Đã chặn N quảng cáo • M luật" / "M luật chăn quảng cáo" (2 chỗ trong
  `MainActivity.java`).
- **Sửa:** bỏ hoàn toàn phần số luật khỏi mọi chỗ hiển thị — toast chỉ còn
  "Đã chặn N quảng cáo" (dùng đúng `R.string.blocked_count` đã có), màn thông
  tin trang chỉ còn dòng "Đã chặn N quảng cáo". Hàm `AdBlock.ruleCount()` vẫn
  giữ trong code nội bộ (không hiện ra giao diện ở đâu nữa).
- **Kiểm chứng:** grep toàn bộ `src/` + `res/` không còn chuỗi "luật"/"luat
  chan"; `resources.arsc` trong APK không chứa "luat"; `classes.dex` không
  chứa "luat chan" (chuỗi "luat" còn sót trong dex chỉ là phần của từ
  "evaluateJavascript").

## D. Viết lại OTA: kiểm tra → tải APK → mở trình cài đặt

- **Trước đây:** `checkUpdate()` chỉ kiểm tra rồi báo "Có bản mới: X" (không
  tải, không cài), so sánh bằng `equals` chuỗi tag nên "1.0.10" < "1.0.3" theo
  thứ tự chuỗi; URL trỏ repo `vxnqr/NovaBrowser` — SAI owner (tài khoản GitHub
  đã xác thực là **LongBuSa**, kiểm chứng bằng `get_me`, login `LongBuSa`).
- **Sửa:**
  - `UPDATE_URL` đổi thành
    `https://api.github.com/repos/LongBuSa/Nova-Browser/releases/latest`
    (1.0.4: sửa tên repo — bản 1.0.3 ghi `LongBuSa/NovaBrowser` thiếu dấu
    gạch ngang nên OTA gọi API sẽ 404; repo thật là `LongBuSa/Nova-Browser`).
  - So sánh version theo từng số: `isNewerVersion()` (tách "." rồi so từng
    phần số, "1.0.10" > "1.0.3").
  - Tìm file APK asset trong release: `findApkAsset()` quét mảng `assets`,
    lấy asset `.apk` đầu tiên kèm `browser_download_url` (parser JSON tay,
    không thư viện).
  - Có bản mới → dialog "Tải và cài đặt" → `startOtaDownload()` tải bằng
    `DownloadManager` xuống thư mục Downloads công khai, đăng ký
    `BroadcastReceiver` chờ `ACTION_DOWNLOAD_COMPLETE`, rồi dùng
    `getUriForDownloadedFile()` (content URI, không cần FileProvider) +
    `Intent.ACTION_INSTALL_PACKAGE` mở trình cài đặt Android.
  - Thêm quyền `REQUEST_INSTALL_PACKAGES` vào manifest (Android 26+ cần để
    cài APK; hệ thống tự hỏi người dùng bật "cài app không rõ nguồn").
  - Nếu release mới không kèm file APK thì chỉ báo như cũ.
  - Ẩn danh không kiểm tra cập nhật (tải APK về máy là lưu file vĩnh viễn).

## Công khai source lên GitHub

- **Repo công khai:** https://github.com/LongBuSa/Nova-Browser
  (owner `LongBuSa`, login xác thực bằng `get_me`, id 367528796).
  **SỬA TÊN (1.0.4):** bản ghi 1.0.3 viết nhầm `LongBuSa/NovaBrowser`
  (không gạch ngang) — repo thật VXNQR đã tạo là `Nova-Browser` (có gạch
  ngang), source 1.0.3 đã đẩy lên đó xong (commit `ad7a85b3`).
- **Trạng thái push (2026-12-11 ~02:50 +07): CHƯA ĐẨY ĐƯỢC.** Tạo repo bằng
  connector GitHub thất bại 2 lần với lỗi `403 Resource not accessible by
  integration` ở `POST /user/repos` — token của GitHub App (integration)
  không có quyền tạo repo dưới tài khoản cá nhân (chỉ OAuth token của người
  dùng mới tạo được). VXNQR cần tự tạo repo rồi cấp quyền cho app, xem các
  bước ở cuối mục này; snapshot đã chuẩn bị sẵn, tạo repo xong là đẩy ngay.
- **Nội dung CHUẨN BỊ đẩy (snapshot 1.0.3, 32 file):** toàn bộ source —
  `src/`, `res/` (kể cả `res/xml/backup_rules.xml` mới),
  `AndroidManifest.xml`, `build.sh`, `strip_mp.py`, `README.md`,
  `NOVA_NOTES.md`, `.gitignore`, `ic_launcher.png.b64` (xem dưới).
  Manifest (NUL-delimited) đã viết sẵn tại
  `~/workspace/builds/nova_snapshot_paths`, sẵn sàng cho lệnh
  `github push-files --owner LongBuSa --repo Nova-Browser --branch main
  --message "Nova Browser 1.0.3" --source-dir ~/workspace/builds/NovaBrowser
  --paths-file ~/workspace/builds/nova_snapshot_paths`.
  Icon launcher PNG là file nhị phân nên không đẩy trực tiếp được qua
  snapshot: đẩy kèm `ic_launcher.png.b64` ở gốc repo (base64 text);
  `build.sh` tự giải mã lại thành `res/mipmap-xxxhdpi/ic_launcher.png` nếu
  file PNG chưa có.
- **KHÔNG có trong repo (đã kiểm tra trước khi push):** keystore ký release
  `nova-release.keystore` (và mật khẩu của nó — `build.sh` đọc từ biến môi
  trường `NOVA_KEYSTORE_PASS` hoặc file local `keystore.pass`, không viết
  cứng trong source), thư mục `tools/` (JDK 21 + android.jar), thư mục
  `build/` (file sinh ra), mọi file `*.apk`/`*.idsig`, file
  `res/mipmap-xxxhdpi/ic_launcher.png` (nhị phân, dùng bản `.b64` thay thế).
  `.gitignore` trong repo chặn các file này cho lần sau.
- **VXNQR cần làm để hoàn tất (2 bước, ~1 phút):**
  1. Tạo repo trống: mở https://github.com/new → Repository name
     `Nova-Browser` → chọn **Public** → KHÔNG tick "Add a README file" (để
     repo trống) → Create repository.
  2. Cấp quyền cho app Muse: mở
     https://github.com/apps/meta-muse-ai/installations/new → chọn repo
     `Nova-Browser` (hoặc "All repositories") → Save. Sau đó báo lại để đẩy
     snapshot 1.0.3 lên nhánh `main`.
- **Cách VXNQR publish bản mới sau này:**
  1. Sửa `VERSION` trong `MainActivity.java` và `--version-code` /
     `--version-name` trong `build.sh`, build APK mới bằng `./build.sh`.
  2. Đẩy source mới lên repo (commit lên nhánh `main`).
  3. Tạo Release trên GitHub với tag `vX.Y.Z` (ví dụ `v1.0.4`) và đính kèm
     file APK `NovaBrowser-vX.Y.Z.apk` — app sẽ tự phát hiện (so sánh version
     theo từng số) và tải về khi người dùng bấm "Kiểm tra cập nhật" trong menu.

## 1.0.5 (2026-12-11) — Trang chủ chỉ còn thanh tìm kiếm, ẩn danh đen tuyền, dán userscript là chạy, dịch tại chỗ, căn chỉnh nút/chữ

Theo phản hồi trực tiếp của VXNQR sau khi test 1.0.4 trên máy thật (5 việc),
cộng 1 lỗi dịch trang báo thêm. **Chưa test trên máy thật** (không có thiết
bị/emulator) — VXNQR cần cài và kiểm tra lại, nhất là dịch trang và ẩn danh.

### Kết quả

| Hạng mục | Giá trị |
|---|---|
| APK release | **125.760 byte** (~123 KB) |
| SHA-256 | `69552c2c2d02ad98a5025989efc3b4b5bac94cce7dce217591dd7c48d19f15f9` |
| Version | 1.0.5 (versionCode 6) |
| Mục tiêu ≤ 1 MB (1.048.576 byte) | **ĐẠT — chỉ bằng 12,0% ngân sách** |
| classes.dex | 158.412 byte |
| `MainActivity.java` | ~3.700 dòng (1.0.4: 3.285) |
| Kiểm chứng | aapt2 badging `vn.vxnqr.nova` v6/1.0.5, apksigner v2/v3 true, testzip OK; dex chứa `translate.googleapis.com/translate_a/single`, `window.__novaT`, `onTranslated`, `.main{flex:1`; dex KHÔNG còn `translate.google.com/translate` hay `gbtn`; resources.arsc chứa "Dán script", "Đang dịch trang", "Đã khôi phục ngôn ngữ gốc" |
| Test trên máy thật | **CHƯA TEST TRÊN MÁY THẬT** |

### 1. Trang chủ chỉ còn thanh tìm kiếm, căn giữa dọc

- **Bỏ nút Google khỏi `about:home`:** xóa khối `<a class='gbtn'>` (logo "G" 4
  màu + chữ Google) và CSS `.gbtn` trong `homeHtml()`. Trang chủ chỉ còn
  logo Nova, phụ đề, thanh tìm kiếm và chân trang LongBuSa.
- **Tìm mặc định vẫn là Google:** không đổi gì ở `navigate()` — gõ vào thanh
  tìm kiếm vẫn tìm bằng `Util.searchUrl(input, prefEngine())`, engine mặc
  định 0 = `https://www.google.com/search?q=`. Nút "Google" trong màn tìm
  kiếm toàn màn hình (Truy cập nhanh) vẫn giữ — yêu cầu chỉ bỏ nút trên
  trang chủ.
- **Thanh tìm kiếm ở giữa màn hình (bổ sung sau):** nguyên nhân cũ là footer
  dùng `margin-top:auto` nên hút hết khoảng trống, đẩy logo + ô tìm kiếm lên
  trên. Sửa cấu trúc: body flex column, khối chính `.main{flex:1;
  justify-content:center}` chứa logo + phụ đề + ô tìm kiếm (căn giữa trong
  khoảng trên footer), footer ở dưới cùng (`padding:0 24px 24px`, bỏ
  `margin-top:auto`/`padding-top:48px`). Cách này đúng cả khi xoay màn hình
  (flexbox tính lại theo chiều cao mới) và khi bàn phím chưa mở (trang chủ
  không autofocus nên bàn phím không tự mở).

### 2. Tab ẩn danh đen tuyền, phân biệt rõ với tab thường

- **Cơ chế:** `isLightTheme()` trả `false` khi ẩn danh;
  `themeBgColor()`/`themeTextColor()`/`themeHintColor()` trả #000000 /
  #E8E8E8 / #9E9E9E khi ẩn danh; `barColor()` trả #000000; thêm
  `chromeSurfaceColor()` = #1A1A1A cho bề mặt nổi (ô nhập, tile, thẻ tab) để
  vẫn phân biệt được với nền #000000. Vì mọi chỗ chrome đều dùng 3 hàm theme
  này nên chỉ cần sửa ở đó là dock, màn tìm kiếm, menu sheet, màn chuyển
  tab, trang chủ và Classic đều đổi màu theo — không cần sửa từng chỗ.
- **Áp dụng cụ thể:** dock đen tuyền + viền xám #333333 (thay viền vàng);
  ô tìm kiếm trong dock #1A1A1A; màn tìm kiếm nền đen, ô nhập #1A1A1A; menu
  sheet nền đen, URL pill + 4 tile #1A1A1A, icon tile xám nhạt thay vì vàng
  gold; màn chuyển tab nền đen, thẻ deck/lưới #1A1A1A; trang chủ `about:home`
  nền đen, ô tìm kiếm #1A1A1A; Classic: 2 toolbar + status bar đen, ô địa
  chỉ #1A1A1A viền xám; status bar đen tuyền cả ở chế độ dock (bình thường
  để trong suốt); nền WebView đen để không chớp trắng khi tải trang.
- **Dấu hiệu nhận biết thêm:** nút Tab trên dock đổi icon thành mặt nạ
  `ic_incognito` khi ở ẩn danh (cả dock lẫn Classic); hint trên dock và
  trong màn tìm kiếm thành "Ẩn danh — Tìm kiếm hoặc nhập địa chỉ web"; phụ
  đề trang chủ ẩn danh thành "Chế độ ẩn danh — không lưu lịch sử, cookie hay
  dữ liệu form". Vàng gold chỉ còn ở điểm nhấn chức năng (thanh tiến trình,
  badge số tab, nhãn "Ẩn danh" trên thẻ tab, nút "+ Tab mới") — nền và chữ
  đều đen/xám/trắng theo đúng yêu cầu.
- **Đổi qua lại ngay lập tức:** cả hai cửa sổ đều dùng chung code
  `MainActivity` (`IncognitoActivity` chỉ override `isIncognito()` = true)
  nên mở/đóng phiên ẩn danh là màu đổi theo đúng loại tab, không cần
  `recreate()`; `applyThemeChange()` trong ẩn danh đã áp màu trực tiếp từ
  1.0.3 (bug #125). Cách ly dữ liệu ẩn danh (suffix, chặn ghi/đọc, xóa khi
  thoát) không đổi — chỉ đổi màu hiển thị.

### 3. Userscript: dán là chạy

- **Trước đây:** bắt buộc chọn file `.user.js` từ bộ nhớ qua SAF — VXNQR
  muốn chỉ cần dán script là chạy.
- **Sửa:** màn quản lý userscript thêm nút **"Dán script"** (neutral button,
  cả khi danh sách trống lẫn khi đã có script). Hộp thoại có 2 ô: tên script
  và ô code (chữ monospace, cao 320dp, cuộn được, không gợi ý chính tả).
  Bấm **"Lưu và chạy"** thì: tên bỏ trống sẽ lấy `// @name` trong metadata
  nếu có, không có thì tự sinh "Script dd-MM HH:mm"; tên file an toàn hóa
  (chỉ giữ chữ/số/`_`/`-`/`.`, tối đa 60 ký tự) + `.user.js`, trùng tên thì
  thêm `_2`, `_3`...; ghi file UTF-8 vào thư mục Userscripts như cũ (để chạy
  ở các lần mở trang sau); rồi **chạy ngay** trong trang hiện tại bằng
  `runScriptNow(..., true)` (tôn trọng `@match`/`@exclude`, không khớp thì
  toast rõ). Nhập bằng file SAF vẫn giữ như lựa chọn phụ. Không chạy trong
  ẩn danh (quy tắc cũ).
- Chuỗi mới: `userscript_paste`, `userscript_paste_title`,
  `userscript_paste_name_hint`, `userscript_paste_code_hint`,
  `userscript_paste_empty`, `userscript_paste_save`; chuỗi
  `userscript_none` cập nhật hướng dẫn cả 2 cách.

### 4. Dịch tại chỗ trong trang (lỗi VXNQR báo thêm)

- **Nguyên nhân thật:** bản cũ chuyển cả tab sang proxy
  `translate.google.com/translate?sl=auto&tl=vi&u=<url>` — Google đã khai
  tử endpoint này (nó chuyển hướng về trang chủ Google Dịch) nên bấm "Dịch
  trang" không có tác dụng gì, lại đúng kiểu "chuyển sang trang Google Dịch"
  mà VXNQR không muốn.
- **Sửa — dịch ngay tại trang, không đi đâu hết:** chèn JavaScript
  (`NOVA_TRANSLATE_JS`, text block trong `MainActivity.java`) vào WebView
  bằng `evaluateJavascript`:
  - Gom các text node chưa dịch (bỏ script/style/input, `translate="no"` /
    `.notranslate`, không có chữ cái), cắt đoạn dài >1800 ký tự theo câu,
    gộp batch (≤25 đoạn, ≤3500 ký tự) nối bằng ký tự riêng U+E000, gọi API
    không khóa `translate.googleapis.com/translate_a/single?client=gtx
    &sl=auto&tl=vi&dt=t&q=...`, tách kết quả theo đúng ký tự đó — số lượng
    không khớp thì bỏ batch đó (giữ nguyên gốc).
  - Thay text tại chỗ, lưu bản gốc để khôi phục; `MutationObserver` dịch
    thêm nội dung tải động (cuộn vô hạn / SPA) sau 800ms debounce.
  - Dịch xong JS gọi về `NovaBridge.onTranslated('done'/'fail')` để toast
    ("Đã dịch sang tiếng Việt" / "Không dịch được trang này..."); trang
    không có nội dung thì báo ngay qua giá trị trả về ("Trang này không có
    nội dung để dịch"). Bấm lại "Dịch trang" thì dịch tiếp nội dung mới.
  - Nút "Xem bản gốc" (`M_TRANSLATE_BACK`, hiện khi `translatedFrom !=
    null`) khôi phục text gốc từ bản đã lưu, không tải lại trang.
    `onPageStarted` giờ xóa `translatedFrom` khi bắt đầu điều hướng/tải lại
    (trạng thái dịch trong JS mất theo trang) thay cho logic cũ kiểm tra URL
    chứa `translate.google.com`.
  - Vẫn chặn dịch trong ẩn danh (dịch gửi nội dung trang sang máy chủ bên
    thứ ba); trang không phải http(s) hoặc tắt JavaScript thì báo rõ.
- **Giới hạn (ghi rõ, chưa kiểm chứng trên máy thật):** chỉ dịch khung chính
  (không dịch iframe), không dịch placeholder/alt/title; trang chặn `fetch`
  bằng CSP hoặc mất mạng thì báo lỗi; API `client=gtx` là endpoint không
  chính thức của Google (không cần key), có thể bị giới hạn nếu gọi quá
  nhiều. Cần VXNQR test trên máy thật với vài trang tiếng Anh/Trung để xác
  nhận API trả về đúng trên WebView của máy.
- **Build:** JS nằm trong text block Java nên `build.sh` đổi cách biên dịch
  (xem dưới) — `MainActivity.java` + `IncognitoActivity.java` biên dịch
  riêng ở `-source 15 -target 15` (text block cần Java 15+), các file khác
  giữ `-source 8` như cũ. Text block chỉ là cú pháp, class biên dịch ra vẫn
  là String thường nên d8 đọc bình thường (đã build thành công, dex chứa đủ
  `translate.googleapis.com/translate_a/single`, `window.__novaT`,
  `MutationObserver`).

### 5. Căn chỉnh nút và chữ (rà soát toàn bộ)

- **Dock:** ô tìm kiếm trong dock cao 56dp (bằng 2 vùng nút 2 bên, trước
  44dp); nút Menu bọc khung 56dp + nút 48dp căn giữa giống hệt nút Tab.
- **Màn tìm kiếm:** khiên + nút Hủy đều cao 52dp bằng ô nhập (trước 48dp);
  3 nhãn mục ("Truy cập nhanh", "Gợi ý", "Lịch sử gần đây") cùng 14sp, cùng
  màu hint (thêm id `search_quick_label` để tô màu bằng code — trước đây
  nhãn mặc định theo theme nên ở chế độ sáng trên nền đen ẩn danh sẽ không
  đọc được); ô nhập, nút Hủy, nút Google nhanh đều 15sp theo tùy chỉnh cỡ
  chữ; khiên tô màu theo chữ; nút bookmark nhanh 1 dòng có dấu "..." thay
  vì tràn 2 dòng lệch hàng.
- **Menu sheet:** URL pill cao 52dp bằng các hàng menu (trước 48dp).
- **Màn chuyển tab:** tiêu đề 18sp, "Đóng tất cả" 14sp, "+ Tab mới" 15sp,
  tiêu đề/URL thẻ 15sp/12sp, nhãn "Ẩn danh" 11sp — tất cả theo tùy chỉnh cỡ
  chữ giao diện; icon X trên thẻ (#333333 gốc, trước đây chìm trên thẻ tối)
  tô màu theo chữ.
- **Classic:** khiên + nút tab ở 2 thanh địa chỉ cao 40dp bằng ô địa chỉ
  (trước 36dp).
- **Cài đặt:** nút cài đặt và dòng checkbox cùng 15sp theo tùy chỉnh cỡ chữ;
  tiêu đề mục "Giao diện" 16sp theo tùy chỉnh.
- **Lưới tab:** tiêu đề/URL 15sp/12sp theo tùy chỉnh; icon X tô màu sáng.
- Vẫn giữ bảng màu Navy + Gold và kiểu Arc Dock; chữ không bị cắt (ellipsize
  ở các nút có chữ dài).

### File thay đổi (so với 1.0.4)

- Sửa: `src/vn/vxnqr/nova/MainActivity.java` (VERSION 1.0.5, bỏ nút Google
  + căn giữa `homeHtml()`, đen ẩn danh, dán userscript, dịch tại chỗ,
  căn chỉnh chữ), `res/values/strings.xml` (chuỗi dán script + dịch),
  `res/layout/activity_main.xml` (dock 56dp, khung nút Menu),
  `res/layout/activity_main_classic.xml` (icon 40dp),
  `res/layout/search_screen.xml` (hàng nhập 52dp, id `search_quick_label`),
  `res/layout/menu_sheet.xml` (URL pill 52dp), `build.sh` (versionCode 6,
  versionName 1.0.5, biên dịch 2 đợt source 8 + source 15),
  `README.md` (1.0.5, 125.760 byte).
- Không thêm file mới — snapshot GitHub (`~/workspace/builds/nova_snapshot_paths`,
  53 file) khớp bộ source 1.0.5, **CHƯA PUSH** (đẩy lên
  `LongBuSa/Nova-Browser` để lượt sau làm).

## 1.0.4 — Arc Dock × Navy–Gold Luxe (2026-12-11)

Phong cách mới theo đặc tả `UI_DESIGN_v104.md` (đã được VXNQR duyệt "ok"):
dock pill nổi đáy + Navy + Gold. **Chỉ đổi giao diện** — không đổi tính
năng, không thêm thư viện, không thêm ảnh nặng. Giao diện tiếng Việt chuẩn,
branding LongBuSa / Telegram @longbusa giữ nguyên.

### Sửa gấp trước khi build: tên repo OTA

- Repo thật VXNQR đã tạo là **`LongBuSa/Nova-Browser`** (CÓ gạch ngang),
  source 1.0.3 đã đẩy lên đó xong (commit `ad7a85b3`).
- Code OTA 1.0.3 trỏ `LongBuSa/NovaBrowser` (KHÔNG gạch ngang) nên kiểm tra
  cập nhật sẽ 404. **Đã sửa** `UPDATE_URL` trong `MainActivity.java` thành
  `https://api.github.com/repos/LongBuSa/Nova-Browser/releases/latest`.
- Đã sửa đúng tên repo trong `README.md` và mục "Công khai source lên
  GitHub" ở trên (URL repo, lệnh `push-files --repo Nova-Browser`, các bước
  tạo repo / cấp quyền).

### Kết quả

| Hạng mục | Giá trị |
|---|---|
| APK release | **121.661 byte** (~119 KB) |
| SHA-256 | `b787b3b645862458773211a7d9779ef1fd5d47ad76fcbfb3b5c5dbc50728b6e3` |
| Version | 1.0.4 (versionCode 5) |
| Mục tiêu ≤ 1 MB (1.048.576 byte) | **ĐẠT — chỉ bằng 11,6% ngân sách** |
| classes.dex | 146.908 byte |
| `MainActivity.java` | 3.285 dòng (1.0.3: 2.360) |
| Kiểm chứng | aapt2 badging `vn.vxnqr.nova` v5/1.0.4, apksigner v2/v3 true, testzip OK |
| Test trên máy thật | **CHƯA TEST TRÊN MÁY THẬT** (không có thiết bị/emulator) |

### Đã áp dụng từ đặc tả

- **Arc Dock (mặc định):** `activity_main.xml` viết lại — WebView toàn màn
  hình, dock pill nổi 64dp cách đáy/bên 16dp, bo tròn 32dp, viền vàng gold
  mờ, 3 vùng Tab · Tìm kiếm · Menu. Nút Tab có badge số tab (vòng tròn
  accent, 11sp bold). Thanh tiến trình vàng 3dp đặt ngay trên dock.
  Cuộn xuống ẩn dock, cuộn lên hiện lại (200ms, ngưỡng 8px); ẩn dock khi
  bàn phím mở. Status bar trong suốt, WebView chạy tràn lên trên.
- **Màn tìm kiếm toàn màn hình:** mở khi bấm ô tìm kiếm trong dock hoặc ô
  tìm kiếm trên trang chủ; input 52dp + nút Hủy + khiên (bấm hiện số quảng
  cáo đã chặn), Truy cập nhanh (Google + tối đa 4 bookmark đầu), Gợi ý
  (tối đa 8, chỉ khi đang gõ trong màn này), Lịch sử gần đây (5 mục).
  Gợi ý không bao giờ đè lên WebView (quy tắc 1.0.1). Ẩn danh: không gợi ý
  mạng, không lịch sử, không bookmark nhanh (bug #117/118).
- **Menu sheet:** trượt lên từ đáy, góc trên 24dp, scrim sau lưng, bấm scrim
  hoặc Back để đóng. Hàng URL pill (bấm sao chép link sạch), 4 ô lớn
  Trang chủ · Tìm trong trang · Chia sẻ · Dịch trang, 11 hàng menu
  (Lịch sử, Dấu trang, Tải xuống, Tab ẩn danh mới, Chế độ máy tính, Chế
  độ đọc, Userscript, Mật khẩu, Cài đặt, Giới thiệu, Xóa dữ liệu — hàng
  Xóa dữ liệu màu đỏ), chân trang "Nova Browser — LongBuSa · Telegram
  @longbusa" (bấm mở Telegram). Các hàng dùng lại `onMenuAction` nên giữ
  nguyên mọi guard 1.0.3 (ẩn danh chặn tải xuống/dịch/bookmark/lịch sử).
  Xóa dữ liệu: hộp xác nhận rồi xóa lịch sử + cookie + cache + WebStorage
  (dùng API sẵn có).
- **Màn chuyển tab xếp bài:** Dialog toàn màn hình, tiêu đề "Tab đang mở
  (N)", nút "Đóng tất cả", nút đổi kiểu xem, nút "+ Tab mới" (vàng gradient).
  Deck mặc định: thẻ xếp chồng (lề âm 140dp), thẻ sau nhỏ hơn 8% + mờ hơn
  15% (phối cảnh giả, không 3D thật), bấm mở tab, X đóng tab, vuốt lên đóng
  tab, vuốt ngang đưa thẻ xuống cuối deck. Thẻ ẩn danh có nhãn "Ẩn danh".
  Lưới 2 cột dùng lại adapter cũ với `item_tab.xml`.
- **Trang chủ `about:home` (mới):** logo "Nova Browser" 30sp ("Nova" vàng
  gold), phụ đề "Trình duyệt siêu nhẹ — không thư viện ngoài", ô tìm kiếm
  52dp (bấm mở màn tìm kiếm), nút Google duy nhất (logo "G" 4 màu dạng SVG
  inline), chân trang "Nova Browser 1.0.4 — Nhà phát triển: LongBuSa" +
  nút vàng gradient "Telegram: @longbusa". Không JS, không autofocus (quy
  tắc 1.0.1). Trang chủ mặc định vẫn là Google như yêu cầu 1.0.2 — chỉ đổi
  hình thức hiển thị; người dùng đặt trang chủ riêng vẫn dùng trang đó.
- **Màu + nút:** Navy + Gold giữ nguyên từ 1.0.2; thêm token mới
  (`dock_bg_*`, `dock_border_*`, `scrim`, `sheet_bg_*`, `divider_gold`,
  `gold_gradient_*`, `text_danger`). Nút vàng gradient chỉ dùng cho 2 chỗ:
  "Telegram: @longbusa" và "+ Tab mới". `windowLightStatusBar` /
  `windowLightNavigationBar` theo theme. 10 vector icon mới cho các hàng
  menu sheet (lịch sử, tải xuống, ẩn danh, máy tính, đọc, script, mật
  khẩu, cài đặt, giới thiệu, xóa) + icon chia sẻ/dịch.
- **Chế độ Classic:** `activity_main_classic.xml` = layout 1.0.3 + hàng địa
  chỉ đáy (hiện khi `ui_address_pos` = 0, kèm số tab). Chuyển qua lại giữa
  Dock/Classic bằng `recreate()` (tab được khôi phục từ saved state,
  bug #74).

### 10 tùy chỉnh giao diện mới (Cài đặt → Giao diện)

| # | Key SharedPreferences | Lựa chọn | Mặc định | Áp dụng |
|---|---|---|---|---|
| 1 | `theme` (đã có) | Hệ thống / Sáng / Tối / AMOLED | Hệ thống | recreate |
| 2 | `accent` (đã có) | Gold / Sapphire / Emerald / Wine / Royal / Silver | Gold | recreate |
| 3 | `ui_bar_style` | Dock nổi (Arc) / Cổ điển (2 thanh) | Dock nổi | recreate |
| 4 | `ui_address_pos` | Trong dock (dưới đáy) / Trên đầu | Dưới đáy | recreate (chỉ Classic) |
| 5 | `ui_button_shape` | Tròn (pill) / Bo góc 12dp / Vuông 2dp | Tròn | recreate |
| 6 | `ui_tab_style` | Xếp bài / Lưới 2 cột | Xếp bài | ngay khi mở chuyển tab |
| 7 | `ui_font_scale` | Nhỏ 0.85 / Vừa 1.0 / Lớn 1.15 | Vừa | ngay (chữ giao diện) |
| 8 | `ui_home_bg` | Navy chuyển sắc / Navy đặc / Ngà sáng | Chuyển sắc | ngay (tải lại about:home) |
| 9 | `ui_anim` | Bật / Tắt hiệu ứng | Bật | ngay (0ms khi tắt) |
| 10 | `ui_density` | Gọn 56dp / Thoải mái 64dp | Thoải mái | ngay (chiều cao dock) |

### Lệch khỏi đặc tả (có chủ ý, ghi rõ)

- **Nền dock/sheet/ô vẽ bằng code (`GradientDrawable`) thay vì drawable XML**
  (`bg_dock.xml`, `bg_sheet.xml`, `bg_tile.xml`...): màu phụ thuộc theme +
  accent + kiểu nút lúc chạy, XML tĩnh không làm được. Kết quả hiển thị
  giống đặc tả. Chỉ `bg_btn_gold.xml` (gradient vàng tĩnh) làm bằng XML.
- **Đánh số theme:** đặc tả §6 ghi 0 Sáng/1 Tối/2 AMOLED, nhưng code từ
  1.0.2 dùng 0 hệ thống/1 sáng/2 tối/3 AMOLED — **giữ nguyên map của code**,
  không đổi (đổi sẽ làm lệch theme đã lưu của người dùng).
- **`paddingBottom` 96dp cho WebView (đặc tả §5.2) không áp được:** padding
  của View không cuộn nội dung WebView; dock vẫn nổi đè lên đáy trang như
  Arc thật. Nội dung ở đáy trang có thể bị dock che khi cuộn hết cỡ.
- **Địa chỉ ở chế độ Classic + "dưới đáy":** hàng địa chỉ đáy là một hàng
  riêng giữa WebView và thanh công cụ dưới (không nhét vào thanh nút).
- **Trang chủ:** đặc tả viết lại `homeHtml()`; bản 1.0.2 đã bỏ `about:home`
  theo yêu cầu Google mặc định — 1.0.4 khôi phục `about:home` nhưng nội
  dung vẫn lấy Google làm trung tâm (ô tìm kiếm Google + nút Google).
- **Vuốt dock để đổi tab (đặc tả §4.1):** chưa làm — dock hiện chỉ có bấm;
  vuốt ngang trên thẻ trong màn chuyển tab đã làm.
- **Icon khiên trên dock:** là chấm vàng 8dp (chỉ báo), không bấm được;
  bật/tắt chặn quảng cáo qua khiên trong màn tìm kiếm (toast số đã chặn)
  hoặc qua menu (không có mục chặn trong sheet — giữ như 1.0.3).

### File thay đổi (so với 1.0.3)

- Mới: `res/layout/activity_main_classic.xml`, `search_screen.xml`,
  `menu_sheet.xml`, `tab_switcher.xml`, `item_tab_card.xml`;
  `res/drawable/bg_btn_gold.xml`, `bg_dot_gold.xml`, `ic_share.xml`,
  `ic_translate.xml`, `ic_history.xml`, `ic_download.xml`,
  `ic_incognito.xml`, `ic_desktop.xml`, `ic_reader.xml`, `ic_script.xml`,
  `ic_password.xml`, `ic_settings.xml`, `ic_about.xml`, `ic_clear.xml`.
- Sửa: `src/vn/vxnqr/nova/MainActivity.java` (VERSION 1.0.4, UPDATE_URL
  Nova-Browser, dock/search/sheet/deck/homeHtml, 8 pref mới, mục Giao diện
  trong Cài đặt), `res/layout/activity_main.xml` (viết lại dock),
  `res/values/colors.xml` (token mới), `res/values/styles.xml`
  (windowLightStatusBar/NavigationBar), `res/values/strings.xml`
  (chuỗi mới + about_text 1.0.4), `build.sh` (versionCode 5),
  `README.md` (repo Nova-Browser, kích thước APK), `UI_DESIGN_v104.md`
  (đặc tả, đã có từ trước).
- Snapshot GitHub (`~/workspace/builds/nova_snapshot_paths`) đã cập nhật
  khớp bộ source 1.0.4 — **CHƯA PUSH** (đẩy lên `LongBuSa/Nova-Browser`
  để lượt sau làm).

## 1.0.6 (2026-12-11) — Bỏ dock ở trang chủ, làm lại Giới thiệu / Cài đặt / Lịch sử theo theme Navy + Gold

VXNQR gửi 3 ảnh chụp màn hình máy thật sau khi test 1.0.5 và chê 3 chỗ:
dock dưới đáy trang chủ che mất chân trang + chữ hint bị cắt, hộp thoại
Giới thiệu và Cài đặt trắng/xám đơn sơ không theo theme. Thêm 1 màn nữa
VXNQR báo sau đó: Lịch sử truy cập cũng xấu, làm lại cùng đợt.

| Hạng mục | Giá trị |
|---|---|
| APK release | **133.949 byte** (~131 KB, vẫn ≤ 1 MB — 12,8% ngân sách) |
| SHA-256 | `33350ce503dd064f212c38dc8fb64aceb793c2fce5911ef713d3be0f71ad37fc` |
| Version | 1.0.6 (versionCode 7) |
| Kiểm chứng | aapt2 badging `vn.vxnqr.nova` v7/1.0.6, apksigner v2/v3 true, 1 signer, testzip OK, 40 entries; dex chứa `nova://tabs`, `nova://menu`, `updateChromeForPage`, `showHistoryDialog`, `delHistory`, `Hôm nay`, `Hôm qua`; resources.arsc chứa "Xóa tất cả", "Phiên bản", "Trang web"; dex KHÔNG còn `about_text` cứng "Nova Browser 1.0.4" |
| Trạng thái test | **Chưa test trên máy thật** (không có thiết bị/emulator) |

### 1. Dock ở trang chủ — bỏ hẳn, không che chân trang nữa

- **Nguyên nhân:** trang chủ `about:home` đã có ô tìm kiếm lớn ở giữa
  (1.0.5) nên dock dưới đáy là thừa; dock nổi đè lên đáy WebView nên che
  mất chân trang "Nova Browser 1.0.5 — Nhà phát triển: LongBuSa", và ô tìm
  kiếm trong dock hẹp (dock trừ 2 nút 56dp 2 đầu) nên hint bị cắt thành
  "Tìm kiếm ...ịa chỉ web" (ảnh 1). VXNQR: "cái thanh tìm kiếm ở dưới khỏi
  cần đi, nhìn vướng quá".
- **Sửa:** `updateChromeForPage()` — khi tab hiện tại là `about:home` thì
  ẩn dock (`View.GONE`, hủy animation cuộn); sang trang khác thì hiện lại
  (trừ khi đang bị ẩn do cuộn). Gọi ở `onPageStarted`, `onPageFinished`
  (tab hiện tại) và `switchTab`; `applyDock(true)` và listener bàn phím và
  `onPictureInPictureModeChanged` đều tôn trọng cờ mới `dockHiddenByHome`.
  Chế độ Classic không đổi (layout LinearLayout, thanh công cụ không đè
  lên nội dung nên chân trang không bị che).
- **Vẫn mở được Tab/Menu ở trang chủ:** trang chủ thêm 2 nút tròn nhỏ ở
  góc trên-phải (icon tab xếp chồng + icon menu 3 gạch, nền surface bo
  tròn, viền gold mờ), bấm gọi link nội bộ mới `nova://tabs` /
  `nova://menu` (xử lý trong `shouldOverrideUrlLoading`, cùng cơ chế với
  `nova://search` đã có): mở màn chuyển tab / menu sheet (dock) hoặc
  PopupMenu (Classic). Ô tìm kiếm giữa trang chủ vẫn mở màn tìm kiếm.

### 2. Hộp thoại Giới thiệu — làm lại theo theme

- Trước: nền trắng, nút "MỞ TELEGRAM @LONGBUSA" xám đơn sơ, nút "ĐÓNG"
  vàng, tiêu đề mặc định; `about_text` ghi cứng "Nova Browser 1.0.4"
  trong khi app đã 1.0.5 (ảnh 2).
- Sau: nền = màu nền theme (navy sâu tối / ngà sáng, bo tròn 20dp),
  tiêu đề "Giới thiệu" vàng gold, logo "Nova" gold + "Browser" màu chữ
  theme 26sp in đậm căn giữa, dòng "Phiên bản 1.0.6" lấy động từ `VERSION`
  (không ghi cứng nữa), đường kẻ gold mờ, mô tả + nhà phát triển màu chữ
  theme, nút Telegram pill gradient vàng chữ navy đậm full-width, nút
  "Đóng" chữ gold không viết hoa.

### 3. Hộp thoại Cài đặt — làm lại theo theme, hết chữ hoa, hết ngắt dòng

- Trước: nền trắng, mỗi mục là 1 nút xám chữ HOA ("CÔNG CỤ TÌM KIẾM:
  GOOGLE"), 2 mục dài bị ngắt 2 dòng ("VỊ TRÍ THANH ĐỊA CHỈ: TRONG DOCK
  (DƯỚI ĐÁY)", "TRANG CHỦ: HTTPS://WWW.GOOGLE.COM") (ảnh 3).
- Sau: nền theme bo tròn 20dp, tiêu đề vàng gold; mỗi mục là 1 thẻ
  (surface + viền gold mờ, bo 12dp): nhãn trái màu chữ theme + giá trị
  phải màu accent + dấu "›", tất cả 1 dòng có "..." (giá trị tối đa 55%
  chiều rộng màn hình — "Trong dock (dưới đáy)" và URL trang chủ không
  còn ngắt dòng); checkbox thành hàng thẻ với ô tick tint vàng gold
  (bấm cả hàng để đổi); tiêu đề mục ("Giao diện", "Trang web", "Nhà phát
  triển") vàng gold in đậm 14sp, chữ thường; nút Telegram pill gradient
  vàng; nút "Đóng" chữ gold không viết hoa.
- Các hộp chọn trong Cài đặt (10 hộp: công cụ tìm kiếm, giao diện, màu
  nhấn, kiểu thanh, vị trí địa chỉ, kiểu nút, kiểu tab, cỡ chữ, nền trang
  chủ, mật độ) cũng làm lại bằng `showPickerDialog()` chung: nền theme,
  mỗi lựa chọn 1 dòng, mục đang chọn có dấu "✓" vàng + nền surface.
  Hộp nhập trang chủ: EditText nền surface bo tròn, chữ/hint theo theme.
- Hành vi giữ nguyên 100%: cùng key SharedPreferences, cùng logic
  recreate/áp ngay/tải lại trang chủ; chỉ đổi giao diện.

### 4. Màn Lịch sử — làm lại theo theme, nhóm theo ngày

- Trước: `AlertDialog` + `ListView` `simple_list_item_1` (nền trắng, 1
  dòng tiêu đề + 1 dòng URL), không nhóm ngày, không giờ, không xóa lẻ
  cho lịch sử (bấm giữ không làm gì), nút "Xóa hết" xóa luôn không hỏi.
- Sau (`showHistoryDialog()`, thay `showRowList` cho lịch sử; dấu trang
  vẫn dùng `showRowList` cũ):
  - Nền theme bo tròn 20dp, tiêu đề "Lịch sử" vàng gold; ẩn danh vẫn
    đen tuyền qua cùng helper theme (và vẫn chặn xem lịch sử ở ẩn danh
    như quy tắc cách ly 1.0.3 — toast "Tab ẩn danh không xem lịch sử").
  - Nhóm theo ngày: "Hôm nay", "Hôm qua", ngày cụ thể `dd/MM/yyyy`
    (tiêu đề mục vàng gold); mỗi dòng là 1 thẻ: ô icon tròn chữ cái đầu
    của host (favicon không được lưu trong Db nên dùng chữ cái — vẫn
    nhận diện được trang ngay) + tiêu đề 15sp + URL 12sp màu hint +
    giờ truy cập `HH:mm` bên phải.
  - Bấm dòng mở lại trang; bấm giữ hỏi xác nhận rồi xóa 1 mục
    (`Db.delHistory(id)` mới); nút "Xóa tất cả" pill vàng gold, hỏi xác
    nhận rồi mới `clearHistory()`; đầu màn hiện số mục ("12 trang").
  - Trống: icon lịch sử 64dp màu hint + chữ "Chưa có lịch sử" căn giữa.
- `Db.Row` thêm trường `ts`; `listHistory()`/`listBookmarks()` giờ
  `SELECT ... ts` để nhóm ngày + hiện giờ (dữ liệu cũ đã có `ts` trong
  bảng nên nhóm được ngay, không cần migrate).

### Helper dùng chung (cho cả 3 màn + dialog sau này)

- `dp(float)`, `roundedBgStroke(...)`, `dialogTitleView(...)`,
  `styleThemedDialog(AlertDialog)` (nền cửa sổ theme bo 20dp + nút màu
  accent, chữ thường), `showPickerDialog(...)`,
  `settingRowCard()` / `addSettingRow()` / `addSettingCheckRow()` /
  `addSectionTitle()`. Các dialog khác (userscript, mật khẩu, cookie...)
  chưa đổi — vẫn dùng dialog hệ thống, làm sau nếu VXNQR yêu cầu.

### File thay đổi (so với 1.0.5)

- Sửa: `src/vn/vxnqr/nova/MainActivity.java` (VERSION 1.0.6, ẩn dock ở
  trang chủ + `nova://tabs`/`nova://menu`, helper dialog theme, viết lại
  `showSettings`/`showAbout`, màn Lịch sử mới),
  `src/vn/vxnqr/nova/Db.java` (Row.ts, `delHistory`),
  `res/values/strings.xml` (`about_text` bỏ version cứng, thêm
  `about_version`, `web_section`, `clear_all`, `history_count`,
  `history_clear_confirm`, `history_delete_title`),
  `build.sh` (versionCode 7, versionName 1.0.6),
  `README.md` (1.0.6, 133.949 byte).
- Snapshot GitHub (`~/workspace/builds/nova_snapshot_paths`) khớp bộ
  source 1.0.6 (53 file, không thêm file mới) — **CHƯA PUSH** (đẩy lên
  `LongBuSa/Nova-Browser` để lượt sau làm).
