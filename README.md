# Nova Browser 1.0.3

Trình duyệt Android siêu nhẹ — **APK chỉ 87.497 byte**, pure Java, **không thư viện ngoài**,
chạy bằng WebView hệ thống.

**Nhà phát triển: LongBuSa — Telegram: @longbusa (https://t.me/longbusa)**
Package: `vn.vxnqr.nova` • minSdk 24 • targetSdk 34
Repo GitHub công khai: **https://github.com/LongBuSa/NovaBrowser**
(repo đang chờ tạo — xem `NOVA_NOTES.md` mục "Công khai source lên GitHub")

## Tính năng

- Đa tab + màn chuyển tab có thumbnail
- Thanh địa chỉ (sao chép/chia sẻ/sửa link) + thanh công cụ dưới đáy
- Chặn quảng cáo (danh sách host tự biên + binary search) + chặn popup + đếm số đã chặn
- Tab ẩn danh (process riêng `:incognito` + FLAG_SECURE)
- Tải file bằng DownloadManager + bắt link media (mp4/m3u8/mp3/webm) hỏi tải
- Chế độ máy tính, cỡ chữ 50–200%, chế độ đọc, xem mã nguồn, tìm trong trang
- Dấu trang + lịch sử (SQLite), gợi ý tìm kiếm Google Suggest
- Công cụ tìm kiếm: Google, DuckDuckGo, Bing, Cốc Cốc
- Giao diện tối / AMOLED + 6 màu nhấn + đồng bộ màu theo theme-color của trang
- PiP + phát nhạc nền, tạo mã QR offline (encoder thuần Java tự viết), quét QR qua app ngoài
- Dịch trang (Google Translate proxy), userscript `.user.js`
- Lưu mật khẩu (AndroidKeyStore AES-256-GCM), kiểm tra cập nhật OTA (GitHub Releases)
- Dọn link sạch, lưu trang offline `.mht`, chụp màn hình, in/lưu PDF, quản lý cookie,
  thông tin trang, kéo xuống làm mới (tự viết)

Giao diện tiếng Việt chuẩn, có dấu đầy đủ.

## Build (không Gradle)

Yêu cầu:
- JDK 21 (Temurin): https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse
  → giải nén vào `tools/jdk-21.0.13.1+2/`
- android.jar API 34: https://github.com/Sable/android-platforms/raw/master/android-34/android.jar
  → đặt tại `tools/android.jar`
- Build-tools android-14 (aapt2, d8, apksigner, zipalign): có sẵn ở
  `~/workspace/builds/PTG_LongBusa_Cleaned/micubase/tools/android-14/` — sửa biến `BT`
  trong `build.sh` nếu đặt ở chỗ khác.

```bash
./build.sh
# -> NovaBrowser-v1.0.3.apk, apksigner verify v2/v3 true
```

Quy trình trong `build.sh`: aapt2 compile/link → javac (Java 8, chỉ android.jar) →
`strip_mp.py` (gỡ attribute MethodParameters tên null do javac 21 sinh ra, d8 8.2.2
NPE nếu không gỡ) → d8 single dex → jar thêm classes.dex → zipalign → apksigner ký
bằng keystore mới `nova-release.keystore` (alias `nova`, tự tạo nếu chưa có).

## Trạng thái

- APK 87.497 byte, SHA-256 `7af18b498e09f8a47aca4ff3a30d5c788ae3a9a5ea2b5a7f90a7b83cf5646919`
- Nhẹ hơn Velo (1.361.743 byte) ~15 lần, nhẹ hơn Yue (~5,1 MB) ~58 lần
- **Chưa test trên máy thật** (không có thiết bị/emulator) — v1.0.3 sửa rò rỉ dữ liệu
  ẩn danh sang tab thường, userscript chạy ngay sau khi nhập, bỏ số luật khỏi bộ
  đếm chặn quảng cáo, viết lại OTA (tải APK + mở trình cài đặt), chuẩn bị công
  khai source lên GitHub (repo đang chờ VXNQR tạo — xem `NOVA_NOTES.md`)
- Chi tiết đầy đủ: xem `NOVA_NOTES.md` (mục v1.0.3 liệt kê từng bug + nguyên nhân + cách sửa)

## Cập nhật OTA trong app

App tự kiểm tra release mới nhất của repo `LongBuSa/NovaBrowser` qua GitHub
Releases API, so sánh version theo từng số (1.0.10 > 1.0.3), nếu có bản mới thì
tải file APK asset bằng DownloadManager rồi mở trình cài đặt Android.

## Publish bản mới (cho nhà phát triển)

1. Sửa `VERSION` trong `MainActivity.java` và `--version-code`/`--version-name`
   trong `build.sh`, build ra APK mới bằng `./build.sh`.
2. Đẩy source lên repo (xem `NOVA_NOTES.md` mục "Công khai source lên GitHub").
3. Tạo Release trên GitHub với tag `vX.Y.Z` (ví dụ `v1.0.3`) và đính kèm file APK
   `NovaBrowser-vX.Y.Z.apk` — app sẽ tự phát hiện và tải về khi người dùng bấm
   "Kiểm tra cập nhật".

**Keystore ký release (`nova-release.keystore`) và mật khẩu của nó KHÔNG có trong
repo này** — mỗi máy build tự tạo keystore riêng khi chạy `build.sh`; mật khẩu
lấy từ biến môi trường `NOVA_KEYSTORE_PASS` hoặc file local `keystore.pass`
(tự sinh ngẫu nhiên nếu chưa có, có trong `.gitignore`).
Không commit keystore hay mật khẩu lên repo công khai.
