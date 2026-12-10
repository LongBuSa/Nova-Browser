# Đặc tả thiết kế giao diện Nova Browser — bản 1.0.4

> Mục đích: bản đặc tả DUY NHẤT để builder áp dụng thành 1.0.4. Chỉ đổi giao diện
> và thêm tinh chỉnh giao diện — KHÔNG đổi tính năng, KHÔNG thêm thư viện,
> KHÔNG thêm ảnh nặng. APK phải giữ ≤ 1 MB. Pure Java + màu + vector drawable
> + layout XML như hiện tại. Giao diện tiếng Việt. Branding LongBuSa /
> Telegram @longbusa giữ nguyên.
>
> Trạng thái lúc viết: 1.0.2 đã có phong cách Navy + Gold
> (`#0B1220` / `#0F1B2D` / `#1B2A45` / gold `#C6A15B` / ngà `#FAF7F0`),
> 6 màu nhấn, 3 theme (Sáng / Tối / AMOLED). 1.0.3 đang build song song —
> đặc tả này áp dụng SAU 1.0.3, trên nền code 1.0.3.

---

## 1. Phong cách đã chọn: "Arc Dock × Navy–Gold Luxe"

**Tên gọi: Dock Nổi Arc + Sang Trọng Navy–Gold.**

Kết hợp 2 thứ đã được chứng minh là đẹp và độc:

1. **Bố cục Arc Search** (The Browser Company, iOS/Android 2024–2026):
   thanh công cụ KHÔNG còn là 2 thanh dài trên + dưới. Thay vào đó là **một
   dock hình viên thuốc (pill) nổi ở đáy màn hình**, chỉ có 3 vùng: **Tab ·
   Tìm kiếm / Tab mới · Menu**. Bấm Tìm kiếm mở **màn tìm kiếm toàn màn
   hình**. Vuốt lên từ dock mở **menu sheet**. Vuốt trái/phải trên dock để
   chuyển tab. Dock tự ẩn khi cuộn xuống, hiện lại khi cuộn lên. Trình
   chuyển tab dạng **xếp bài (card deck)** có phối cảnh, vuốt lên để đóng tab.
2. **Bảng màu sang trọng Navy + Gold đã có từ 1.0.2** (nền navy sâu, accent
   vàng gold, nền sáng màu ngà): giữ nguyên hướng này, chỉ tinh chỉnh thêm
   chi tiết (viền sáng, gradient vàng, chữ kem) để dock nổi trông "sang"
   chứ không chỉ "tối".

### 1.1. Vì sao chọn kiểu này (4 lý do)

1. **Độc lạ nhất trong các trình duyệt mobile hiện nay.** Mọi trình duyệt
   khác (Chrome, Brave, Yue, Velo, Via, Samsung Internet) đều là thanh
   dài trên + dưới. Dock pill nổi của Arc là dấu nhận diện duy nhất nhìn
   một phát là biết, được MacStories/HowToGeek khen là "thiết kế cho ngón
   cái" và đã có bản clone trên Android (Ark Browser) chứng minh làm được.
2. **Giải quyết đúng các bug giao diện cũ của Nova.** Bỏ hẳn thanh trên thì
   hết vĩnh viễn lỗi "status bar lệch màu toolbar". Màn hình web được thêm
   ~100dp chiều cao. Mọi nút đều nằm trong tầm ngón cái — đúng yêu cầu
   người dùng Việt dùng một tay.
3. **Làm được bằng đúng công cụ hiện có, không tốn dung lượng.** Dock pill
   chỉ là `shape` bo tròn + `elevation` (bóng hệ thống) + `selector` đổi
   màu khi bấm. Không cần blur, không cần ảnh, không cần thư viện. Arc
   dock là mặt đặc (solid) chứ không phải kính mờ, nên không dính vấn đề
   `RenderEffect` (API 31+, nặng trên WebView).
4. **Giữ liên tục với thương hiệu đã có.** Navy + Gold đã ở 1.0.2, người
   dùng đã quen; 1.0.4 chỉ "lên đời" bố cục chứ không lật lại toàn bộ màu,
   rủi ro thấp, vẫn sang trọng và hợp branding LongBuSa.

### 1.2. Các kiểu đã tham khảo và lý do LOẠI

| Kiểu / Trình duyệt | Điểm đẹp / độc | Vì sao KHÔNG chọn cho Nova |
|---|---|---|
| **Arc Search** (dock pill, search-first) | Thanh pill nổi đáy, 3 nút, menu sheet, card tab switcher, dùng một tay cực tốt | ✅ CHỌN — làm nền bố cục |
| **Glassmorphism / Night Glass** (navy + kính mờ + viền sáng, tím/cyan) | Rất đẹp trên web/dashboard, cảm giác cao cấp, tương lai | ❌ Cần blur thật (`RenderEffect` API 31+, tốn GPU); trên WebView (surface đục) blur giả bằng màu trong suốt trông bẩn, dễ vỡ trên máy yếu |
| **Dark Editorial Luxe** (nền tối + gold + serif, góc nhọn) | Sang trọng, hợp Navy+Gold hiện tại | ⚠️ Chỉ là bảng màu, không phải bố cục — đã lấy phần màu của nó, còn bố cục lấy Arc |
| **Neumorphism / Claymorphism** (nổi/chìm mềm, pastel phồng) | Mềm, thân thiện | ❌ Tương phản thấp, nút nhỏ trên toolbar khó nhìn, trông lỗi thời, không "sang" |
| **Brutalist** (góc vuông, màu gắt, chữ to) | Độc, gây ấn tượng mạnh | ❌ Khó đọc khi duyệt web cả ngày, không hợp trình duyệt dùng hằng ngày |
| **Material 3 Expressive** (Google, pill lớn, màu động) | Hiện đại, chuẩn Android mới | ❌ Cần androidx/Material lib — vỡ ngân sách 1 MB |
| **Brave / Chrome** (thanh trên + dưới cổ điển) | Quen thuộc, không cần học lại | ❌ Không độc lạ, giống hệt Yue/Velo — đúng thứ VXNQR muốn vượt qua |
| **Vivaldi** (tùy biến cực sâu, tab trên/dưới) | Tùy biến mạnh nhất | ❌ Quá phức tạp cho màn hình nhỏ, nặng về tùy biến hơn là đẹp |
| **Via Browser** (tối giản cực đoan, ~1 MB) | Nhẹ, nhanh, đúng tinh thần Nova | ❌ Quá trơ, không "mê"; Nova cần đẹp + độc chứ không chỉ nhẹ |
| **Soul Browser** (nút nổi, kéo thả mọi nút) | Tùy biến layout triệt để, 3 nút nổi | ❌ Tổng thể rối và lỗi thời; chỉ mượn ý "nút trong tầm tay", không lấy toàn bộ |
| **Samsung Internet** (toolbar dưới tùy biến) | Một tay tốt, quen thuộc | ❌ Đẹp nhưng an toàn, không độc |
| **Kiwi / Firefox / Edge / Opera / Aloha / Mises / xBrowser** | Mỗi cái có điểm mạnh riêng (extension, đọc sách, VPN...) | ❌ Không có dấu ấn giao diện đủ độc để làm bản sắc cho Nova |

---

## 2. Bảng màu chính xác (mở rộng từ 1.0.2, KHÔNG đổi mã màu cũ)

Thêm các màu mới vào `res/values/colors.xml`. Màu cũ giữ nguyên mã hex.

### 2.1. Nền và bề mặt

| Token | Hex | Dùng ở đâu |
|---|---|---|
| `navy_900` (có sẵn) | `#0B1220` | Nền tối sâu, nền dock, nền menu sheet (Tối/AMOLED) |
| `navy_800` (có sẵn) | `#0F1B2D` | Toolbar cổ điển, nền màn chuyển tab |
| `navy_700` (có sẵn) | `#1B2A45` | Ô địa chỉ trong dock, thẻ tab, nền nút nhấn |
| `navy_600` (có sẵn) | `#2E425F` | Viền mờ, trạng thái disabled |
| `ivory` (có sẵn) | `#FAF7F0` | Nền sáng, nền trang chủ sáng |
| `paper` (có sẵn) | `#FFFFFF` | Nền sáng, nền sheet sáng |
| `dock_bg_dark` (MỚI) | `#101B30` | Nền dock pill ở theme Tối (nhạt hơn navy_900 một chút để dock tách khỏi nền web tối) |
| `dock_bg_light` (MỚI) | `#FFFFFF` | Nền dock pill ở theme Sáng |
| `dock_border_dark` (MỚI) | `#C6A15B` ở alpha 40% (`#66C6A15B`) | Viền vàng mờ quanh dock (Tối) |
| `dock_border_light` (MỚI) | `#C6A15B` ở alpha 55% (`#8CC6A15B`) | Viền vàng mờ quanh dock (Sáng) |
| `scrim` (MỚI) | `#000000` ở alpha 55% (`#8C000000`) | Lớp phủ tối sau menu sheet / màn tìm kiếm |
| `sheet_bg_dark` (MỚI) | `#0F1B2D` | Nền menu sheet (Tối) |
| `sheet_bg_light` (MỚI) | `#FAF7F0` | Nền menu sheet (Sáng) |
| `divider_gold` (MỚI) | `#C6A15B` ở alpha 25% (`#40C6A15B`) | Đường chia mỏng giữa các mục menu |

### 2.2. Accent và chữ

| Token | Hex | Dùng ở đâu |
|---|---|---|
| `gold` (có sẵn) | `#C6A15B` | Accent mặc định: viền focus, thanh tiến trình, icon đang chọn, số tab |
| `gold_light` (có sẵn) | `#E3C98F` | Chữ/chi tiết vàng nhạt trên nền tối, gradient đầu |
| `gold_dark` (có sẵn) | `#9A7B2D` | Trạng thái pressed của nút vàng, gradient cuối |
| `gold_gradient_start` (MỚI) | `#E3C98F` | Gradient vàng cho nút chính trang chủ (đầu) |
| `gold_gradient_end` (MỚI) | `#9A7B2D` | Gradient vàng cho nút chính trang chủ (cuối) |
| `text_on_navy` (có sẵn) | `#F2EDE3` | Chữ chính trên nền tối (trắng kem) |
| `text_hint_navy` (có sẵn) | `#9AA7BD` | Chữ gợi ý / phụ trên nền tối |
| `ink` (có sẵn) | `#14213D` | Chữ chính trên nền sáng |
| `ink_soft` (có sẵn) | `#4A5568` | Chữ phụ trên nền sáng |
| `text_danger` (MỚI) | `#D64545` | Chữ/xóa/đóng tab ẩn danh (chỉ dùng cho hành động nguy hiểm) |
| 6 màu nhấn (có sẵn) | Gold `#C6A15B`, Sapphire `#2E5AAC`, Emerald `#0F766E`, Wine `#7F1D2D`, Royal `#5B2A86`, Silver `#8A94A6` | Người dùng chọn trong Cài đặt; accent được chọn thay thế `gold` ở: viền focus, thanh tiến trình, icon đang chọn, nút chính |

**Quy tắc dùng accent (bắt buộc):** accent chỉ xuất hiện ở ≤ 5% diện tích màn
hình: viền focus, thanh tiến trình, icon đang chọn, nút chính, số tab.
Không tô cả thanh toolbar bằng accent (đã rút kinh nghiệm 1.0.2: toolbar
dùng navy để giữ tương phản).

### 2.3. Màu theo theme (áp dụng trong `styles.xml` + `applyTheme()`)

| Thành phần | Sáng | Tối | AMOLED |
|---|---|---|---|
| Nền cửa sổ | `#FAF7F0` | `#0B1220` | `#000000` |
| Dock pill | `#FFFFFF` + viền vàng 55% | `#101B30` + viền vàng 40% | `#000000` + viền vàng 40% |
| Menu sheet | `#FAF7F0` | `#0F1B2D` | `#000000` |
| Chữ chính | `#14213D` | `#F2EDE3` | `#F2EDE3` |
| Chữ phụ | `#4A5568` | `#9AA7BD` | `#9AA7BD` |
| Status bar | Cùng màu nền trang web (theme-color) hoặc `#FAF7F0` khi ở trang chủ sáng; icon tối | Cùng màu nền trang web hoặc `#0B1220`; icon sáng | `#000000`; icon sáng |
| Thanh tiến trình | accent đã chọn | accent đã chọn | accent đã chọn |

---

## 3. Chữ

- **Font:** font hệ thống mặc định của Android (Roboto trên hầu hết máy).
  KHÔNG bundle font (tốn dung lượng). Không dùng serif cho UI (chỉ dùng
  serif trong chế độ đọc nếu muốn, không bắt buộc).
- **Cỡ chữ (sp):**
  - Ô địa chỉ / ô tìm kiếm trong dock: **15sp**, weight thường.
  - Tiêu đề trang chủ "Nova Browser": **30sp**, bold.
  - Phụ đề trang chủ: **14sp**, thường, màu chữ phụ.
  - Nút truy cập nhanh trang chủ: **15sp**, medium (bold nhẹ).
  - Tiêu đề tab (màn chuyển tab): **15sp**; URL tab: **12sp**.
  - Mục menu sheet (tile): nhãn **12sp** dưới icon; mục danh sách: **15sp**.
  - Số tab (badge): **11sp**, bold, màu accent.
  - Toast / chữ nhỏ (footer LongBuSa): **12sp**.
- **Cỡ chữ web** vẫn dùng setting `text_zoom` có sẵn (50–200%), không đổi.

---

## 4. Thiết kế từng nút bấm (quy tắc chung rồi tới từng nút)

### 4.1. Quy tắc chung cho mọi nút

- **Hình dạng mặc định: pill** (bo tròn hết cỡ, radius = 1/2 chiều cao).
  Setting `ui_button_shape` cho phép đổi sang **bo tròn 12dp** hoặc
  **vuông 2dp** (xem §6).
- **Kích thước chạm tối thiểu: 48dp × 48dp** (chuẩn Material, dùng một tay).
  Icon bên trong 24dp, không nhỏ hơn.
- **Hiệu ứng khi bấm (bắt buộc, rẻ tài nguyên):**
  - Nút trên nền tối/sáng: `?android:attr/selectableItemBackgroundBorderless`
    (ripple tròn hệ thống) + đổi màu icon sang accent trong 120ms.
  - Nút chính (vàng): scale 0.96 trong 80ms rồi trở lại (dùng
    `View.animate().scaleX/Y`, không dùng animator XML nặng).
  - KHÔNG dùng hiệu ứng nảy/spring, KHÔNG dùng animation XML phức tạp.
- **Trạng thái:**
  - `normal`: icon màu chữ chính (trắng kem trên tối, ink trên sáng).
  - `pressed`: nền accent alpha 15% + icon accent.
  - `disabled` (vd: nút Tiến khi không có lịch sử tiến): icon alpha 35%,
    không nhận bấm.
  - `selected` (vd: khiên khi chặn quảng cáo đang bật): icon accent + chấm
    vàng nhỏ 6dp ở góc trên phải icon.
- **Padding:** icon cách viền nút tối thiểu 12dp; khoảng cách giữa 2 nút
  trong dock tối thiểu 4dp.

### 4.2. Dock nổi dưới đáy (thành phần chính mới)

- **Vị trí:** nổi, cách đáy màn hình **16dp**, cách trái/phải **16dp**,
  cao **64dp**, rộng `match_parent` trừ margin. Không dính sát đáy như
  toolbar cũ (nổi = sang + tránh thanh điều hướng hệ thống).
- **Hình dạng:** pill, radius **32dp**, nền `dock_bg_dark/light` theo theme,
  viền 1dp `dock_border_*`, `elevation` **8dp** (bóng hệ thống, rẻ).
- **Bố cục trong dock (3 vùng, từ trái sang phải):**
  1. **Nút Tab** (rộng 56dp): icon `ic_tabs` 24dp + badge số tab (11sp
     bold, màu accent) đặt chồng góc trên phải icon. Bấm → màn chuyển tab.
     Vuốt trái/phải trên dock → chuyển tab trước/sau (giữ cử chỉ này).
  2. **Ô tìm kiếm / địa chỉ** (chiếm hết phần còn lại): pill con bên trong
     dock, nền `navy_700` (Tối) hoặc `#EFEAE0` (Sáng), radius 20dp, cao
     44dp, icon kính lúp 20dp + text URL hiện tại (15sp, max 1 dòng,
     ellipsize giữa) hoặc hint "Tìm kiếm hoặc nhập địa chỉ web". Bấm →
     mở **màn tìm kiếm toàn màn hình** (xem §5.3), KHÔNG gõ trực tiếp
     trong dock. Khi focus: viền 2dp accent.
  3. **Nút Menu** (rộng 56dp): icon `ic_menu` 24dp. Bấm → **menu sheet**
     trượt lên từ đáy (xem §5.4). Vuốt lên từ dock cũng mở menu sheet.
- **Hành vi ẩn/hiện:** cuộn web xuống → dock trượt xuống khỏi màn hình
  (translateY + fade, 200ms); cuộn lên → hiện lại. Khi bàn phím mở, dock
  ẩn hẳn. Khi ở trang chủ, dock luôn hiện.
- **Nút Quay lại / Tiến tới / Trang chủ:** KHÔNG còn trong dock (đúng kiểu
  Arc). Quay lại = nút back hệ thống + cử chỉ vuốt cạnh; Tiến tới và Trang
  chủ nằm trong menu sheet dạng tile lớn (xem §5.4). Nút Trang chủ cũng có
  trong màn tìm kiếm toàn màn hình.

### 4.3. Thanh địa chỉ (trong dock + trong màn tìm kiếm)

- Trong dock: như §4.2 (pill con 44dp, chỉ hiển thị, bấm để mở màn tìm kiếm).
- Trong màn tìm kiếm toàn màn hình: ô nhập lớn, cao 52dp, pill, nền
  `navy_700`/trắng, viền 2dp accent khi focus, icon kính lúp trái, nút X
  xóa chữ phải (36dp), bàn phím tự mở khi vào màn này. Dưới là gợi ý tìm
  kiếm (tối đa 8 dòng, mỗi dòng cao 48dp, icon 20dp + text 15sp).
- **Khiên chặn quảng cáo:** icon khiên đặt ở ĐẦU ô địa chỉ trong màn tìm
  kiếm (bấm → bật/tắt chặn cho trang này + hiện "Đã chặn N quảng cáo" —
  chỉ số quảng cáo, không hiện số luật). Trên dock, khiên thu gọn thành
  chấm trạng thái nhỏ 8dp màu accent ở góc ô địa chỉ khi đang chặn.

### 4.4. Nút truy cập nhanh trang chủ

- Dạng **thẻ pill ngang**: cao 52dp, bo 26dp, nền trắng (Sáng) /
  `navy_700` (Tối), viền 1dp `divider_gold`, icon Google "G" nhiều màu vẽ
  bằng vector (4 mảnh màu Google: `#4285F4` `#EA4335` `#FBBC05`
  `#34A853` — vẽ bằng `path` vector, không dùng ảnh PNG), chữ "Google"
  15sp. Chỉ còn **1 nút duy nhất là Google** (theo yêu cầu 1.0.2: trang chủ
  mặc định Google, đã gỡ YouTube/Wikipedia/Cốc Cốc).
- Bấm → tải `https://www.google.com`. Bấm giữ → mở menu nhỏ: "Mở trong
  tab mới / tab ẩn danh".

### 4.5. Nút trong menu sheet và Cài đặt

- **Menu sheet — 4 tile lớn hàng đầu** (Tóm tắt/Chia sẻ không có thì thay
  bằng tính năng Nova có sẵn): **Trang chủ · Tìm trong trang · Chia sẻ ·
  Dịch trang**. Mỗi tile: 72dp × 64dp, bo 16dp, nền `navy_700`/trắng,
  icon 24dp accent + nhãn 12sp bên dưới. Bấm: ripple + đóng sheet rồi
  thực hiện.
- **Menu sheet — danh sách dưới:** mỗi dòng cao 52dp, icon 24dp trái +
  nhãn 15sp + (mũi tên/toggle phải nếu có): Lịch sử, Dấu trang, Tải
  xuống, Tab ẩn danh mới, Chế độ máy tính, Chế độ đọc, Userscript, Mật
  khẩu, Cài đặt, Giới thiệu. Dòng nguy hiểm (Xóa dữ liệu) chữ
  `text_danger`.
- **Cài đặt:** mỗi mục là một dòng 56dp: nhãn 15sp trái + giá trị hiện
  tại 14sp màu phụ phải. Mục chọn (theme/accent/kiểu nút...) mở dialog
  `singleChoice` như hiện tại. Mục bật/tắt dùng switch hệ thống
  (`Switch`, thumb accent). Nút "Nhà phát triển: LongBuSa" + nút
  "Telegram: @longbusa" dạng pill vàng gradient (xem §4.6).
- **Nút chính vàng gradient:** dùng cho đúng 2 chỗ: nút "Telegram:
  @longbusa" ở trang chủ/Giới thiệu và nút "Cài đặt bản cập nhật" khi có
  bản mới. Gradient tuyến tính từ `gold_gradient_start` → `gold_gradient_end`,
  chữ `#14213D` bold 15sp, cao 48dp, bo 24dp, elevation 4dp, pressed scale
  0.96. Không dùng gradient cho nút thường.

### 4.6. Nút đóng tab / badge / toast

- Nút đóng tab (X): 36dp, icon 20dp, nền ripple tròn, bấm → đóng tab với
  animation fade+scale 150ms (không recycle bitmap — đã sửa ở 1.0.1).
- Badge số tab: hình tròn 20dp, nền accent, chữ trắng/kem 11sp bold, đặt
  chồng góc trên phải icon tab trong dock.
- Toast: nền `#1B2A45` (Tối) / `#14213D` (Sáng), chữ `#F2EDE3` 14sp, bo
  20dp, padding 12dp × 16dp, hiện 2 giây. Nội dung chặn quảng cáo chỉ
  "Đã chặn N quảng cáo" (theo yêu cầu 1.0.3, không ghi số luật).

---

## 5. Layout từng màn

### 5.1. Trang chủ (`about:home`, HTML nội bộ — viết lại)

- Nền: gradient dọc nhẹ từ `navy_900` → `navy_800` (Tối) hoặc `ivory` →
  trắng (Sáng). Nội dung căn giữa dọc (flexbox, đã làm ở 1.0.1), padding
  ngang 24dp.
- Thứ tự từ trên xuống: logo chữ "Nova Browser" 30sp bold, màu accent
  (vàng gold) cho chữ "Nova", chữ chính cho "Browser"; phụ đề "Trình duyệt
  siêu nhẹ — không thư viện ngoài" 14sp màu phụ; ô tìm kiếm lớn (pill,
  cao 52dp, icon kính lúp + hint, bấm → màn tìm kiếm toàn màn hình);
  nút Google duy nhất (§4.4); khoảng trống linh hoạt; footer: "Nova
  Browser 1.0.4 — Nhà phát triển: LongBuSa" 12sp + nút pill Telegram
  (§4.5). KHÔNG còn khoảng trống khổng lồ như 1.0.0.
- Không autofocus ô tìm kiếm (tránh bàn phím tự bật — đã sửa ở 1.0.1).

### 5.2. Màn duyệt web (WebView + dock)

- WebView chiếm toàn bộ màn hình (từ đỉnh tới đáy, sau status bar). Dock
  nổi đè lên phía dưới WebView (không chiếm layout cố định như toolbar cũ
  — WebView được thêm `paddingBottom` 96dp để nội dung không bị dock che).
- Thanh tiến trình vàng 3dp: đặt NGAY TRÊN dock (không đặt trên đỉnh màn
  hình nữa), rộng theo dock, bo 2dp, chỉ hiện khi đang tải.
- Thanh trạng thái (status bar): trong suốt (`FLAG_TRANSLUCENT_STATUS`
  hoặc `setStatusBarColor(Color.TRANSPARENT)` + `SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN`),
  màu icon sáng/tối theo theme-color của trang (đã có `applyBarColors()`
  ở 1.0.1 — giữ, chỉ bỏ phần tô màu thanh trên vì không còn thanh trên).
- Gợi ý tìm kiếm: chỉ hiện trong màn tìm kiếm toàn màn hình, không hiện
  đè lên WebView (đã sửa ở 1.0.1 — giữ nguyên quy tắc này).

### 5.3. Màn tìm kiếm toàn màn hình (MỚI, thay cho gõ trong dock)

- Mở khi bấm ô địa chỉ trong dock hoặc nút tìm kiếm. Nền `sheet_bg_*`,
  trượt lên từ đáy 200ms, có scrim mờ sau.
- Trên cùng: ô nhập 52dp (xem §4.3) + nút "Hủy" chữ 15sp màu accent bên
  phải. Dưới: mục "Truy cập nhanh" (Google + các dấu trang hàng đầu, dạng
  pill ngang), rồi "Gợi ý" (tối đa 8 dòng), rồi "Lịch sử gần đây" (5 mục
  gần nhất, bấm để mở). Vuốt xuống hoặc bấm Hủy để đóng.
- Bàn phím tự mở khi vào màn này; đóng bàn phím khi chọn một gợi ý.

### 5.4. Menu sheet (thay cho menu popup cũ)

- Trượt lên từ đáy, bo góc trên 24dp, nền `sheet_bg_*`, tối đa 75% chiều
  cao màn hình, có scrim. Kéo xuống hoặc bấm ngoài để đóng.
- Hàng 1: ô URL pill (hiển thị URL trang hiện tại, bấm → copy link).
- Hàng 2: 4 tile lớn (§4.5).
- Hàng 3: danh sách các mục (§4.5), mỗi dòng 52dp, có divider vàng mờ
  giữa các nhóm.
- Footer sheet: "Nova Browser — LongBuSa · Telegram @longbusa" 12sp,
  bấm → mở `https://t.me/longbusa`.

### 5.5. Màn chuyển tab (card deck — làm mới từ list cũ)

- Nền `navy_800` (Tối) / `ivory` (Sáng), tiêu đề "Tab đang mở (N)" 18sp
  bold + nút "Đóng tất cả" chữ accent 14sp + nút chuyển kiểu xem
  (Xếp bài / Lưới).
- **Kiểu Xếp bài (mặc định, mới):** các thẻ tab xếp chồng có phối cảnh
  (thẻ sau nhỏ hơn 8%, tối hơn 15%, lệch lên 24dp), vuốt ngang để chuyển
  thẻ, vuốt lên để đóng tab, bấm để mở tab. Mỗi thẻ: thumbnail 16:9, tiêu
  đề 15sp, URL 12sp, nút X 36dp. Thẻ tab ẩn danh có viền tím/đen + nhãn
  "Ẩn danh" nhỏ.
- **Kiểu Lưới (giữ từ cũ):** 2 cột, thẻ bo 12dp viền vàng mờ như
  `item_tab.xml` 1.0.2 (giữ layout cũ, chỉ đổi màu theo accent mới).
- Nút "+" tab mới: nút tròn 56dp màu accent, đặt góc dưới phải, bấm → tab
  mới (trang chủ Google).
- Tab ẩn danh hiển thị tách nhóm ở dưới với tiêu đề nhóm "Tab ẩn danh".

### 5.6. Màn Cài đặt / Giới thiệu / các màn phụ

- Giữ cấu trúc hiện tại (dialog `singleChoice` + `addSettingButton`),
  chỉ đổi màu: nền theo theme, nhãn 15sp, giá trị 14sp màu phụ, switch
  thumb accent, divider vàng mờ. Thêm mục "Giao diện" mới chứa các tinh
  chỉnh §6.
- Giới thiệu: logo "Nova Browser" 24sp bold (chữ "Nova" accent), phiên
  bản, "Nhà phát triển: LongBuSa", nút pill vàng gradient "Telegram:
  @longbusa", nút "Kiểm tra cập nhật" (OTA GitHub).

---

## 6. Tùy chỉnh giao diện mới trong Cài đặt (mục "Giao diện")

Tất cả lưu trong `SharedPreferences` file **`"nova"`** (đã dùng sẵn trong
`MainActivity.java` dòng 228), đọc qua các hàm `pref*()` hiện có. Thêm
mục "Giao diện" trong màn Cài đặt, mỗi mục mở dialog chọn như theme/accent
hiện tại.

| # | Tùy chỉnh | Key (SharedPreferences "nova") | Kiểu / giá trị | Mặc định | Ảnh hưởng tới |
|---|---|---|---|---|---|
| 1 | Theme (có sẵn) | `theme` (int) | 0 Sáng · 1 Tối · 2 AMOLED | 1 (Tối) | Toàn app |
| 2 | Màu nhấn (có sẵn) | `accent` (int) | 0 Gold · 1 Sapphire · 2 Emerald · 3 Wine · 4 Royal · 5 Silver | 0 (Gold) | Viền focus, thanh tiến trình, icon chọn, nút chính, badge tab |
| 3 | Kiểu thanh công cụ | `ui_bar_style` (int) | 0 Dock nổi Arc (mới) · 1 Cổ điển (2 thanh như 1.0.2) | 0 | Màn duyệt web (đổi layout `activity_main.xml` ↔ `activity_main_classic.xml`) |
| 4 | Vị trí thanh địa chỉ | `ui_address_pos` (int) | 0 Trong dock (dưới) · 1 Trên đỉnh | 0 | Màn duyệt web (chỉ có tác dụng khi kiểu = Cổ điển thì mới đổi được lên trên; khi Dock nổi thì luôn ở dưới) |
| 5 | Kiểu nút bấm | `ui_button_shape` (int) | 0 Pill (bo hết cỡ) · 1 Bo tròn 12dp · 2 Vuông 2dp | 0 | Dock, ô địa chỉ, tile menu, nút trang chủ, nút Cài đặt |
| 6 | Kiểu màn chuyển tab | `ui_tab_style` (int) | 0 Xếp bài (card deck) · 1 Lưới 2 cột | 0 | Màn chuyển tab |
| 7 | Cỡ chữ giao diện | `ui_font_scale` (float) | 0.85 Nhỏ · 1.0 Thường · 1.15 Lớn | 1.0 | Chữ UI (không phải chữ web — chữ web vẫn dùng `text_zoom` có sẵn) |
| 8 | Nền trang chủ | `ui_home_bg` (int) | 0 Gradient Navy · 1 Trơn Navy · 2 Trơn Ngà (sáng) | 0 | Trang chủ `about:home` |
| 9 | Hiệu ứng chuyển động | `ui_anim` (boolean) | true Bật · false Tắt | true | Dock ẩn/hiện, menu sheet, chuyển tab, scale nút. Tắt → mọi animation = 0ms, đổi trạng thái ngay |
| 10 | Mật độ hiển thị | `ui_density` (int) | 0 Gọn (compact: nút 48dp, khoảng cách 4dp) · 1 Thoải mái (nút 56dp, khoảng cách 8dp) | 1 | Dock, menu sheet, màn chuyển tab, Cài đặt |

**Quy tắc áp dụng setting:** đọc setting trong `onCreate()` và
`onResume()`; đổi theme/accent/kiểu thanh/kiểu nút → `recreate()` activity
(đã làm với theme ở 1.0.2 — giữ cách này, không làm live-update nửa vời);
đổi cỡ chữ/mật độ → áp dụng ngay qua `applyUiPrefs()` không cần recreate;
đổi hiệu ứng → cờ `prefAnim()` kiểm tra trước mọi `animate()`.

---

## 7. Hiệu ứng chuyển động (tối giản, rẻ tài nguyên)

| Hiệu ứng | Thông số | Ghi chú |
|---|---|---|
| Dock ẩn/hiện khi cuộn | translateY 64dp + alpha, 200ms, `DecelerateInterpolator` | Chỉ chạy khi đổi hướng cuộn, không chạy liên tục mỗi frame |
| Menu sheet mở/đóng | slide từ đáy, 200ms, scrim fade 150ms | Đóng khi kéo xuống > 1/3 chiều cao sheet |
| Màn tìm kiếm mở/đóng | slide từ đáy 200ms + bàn phím mở theo | |
| Chuyển tab (card deck) | thẻ trượt ngang, 180ms | Không dùng animation phối cảnh 3D thật (tốn GPU) — phối cảnh giả bằng scale/alpha |
| Bấm nút | ripple hệ thống + scale 0.96, 80ms (chỉ nút chính) | Tắt hết khi `ui_anim=false` |
| Chuyển trang web | KHÔNG animation | WebView tự tải, không thêm hiệu ứng |
| Toast | fade in/out 150ms | |

**Cấm:** animation lặp vô hạn, blur động, gradient động, parallax — tất cả
đều tốn pin và vỡ trên máy yếu.

---

## 8. Checklist triển khai cho builder (làm theo đúng thứ tự)

1. [ ] Đọc `NOVA_NOTES.md` mục 1.0.3 để biết code mới nhất, tránh đè mất
       sửa chữa 1.0.3. Làm trên nhánh/code 1.0.3, ra bản **1.0.4
       (versionCode 5, versionName 1.0.4)**.
2. [ ] `res/values/colors.xml`: thêm các màu MỚI ở §2 (không đổi mã hex cũ).
3. [ ] `res/values/styles.xml`: thêm style cho dock/sheet nếu cần; giữ 3
       theme hiện có, thêm `windowLightStatusBar`/`windowLightNavigationBar`
       theo theme.
4. [ ] Drawable mới (vector XML, không ảnh): `bg_dock.xml` (pill + viền
       + selector theo theme), `bg_dock_search.xml` (pill con), `bg_sheet.xml`
       (bo góc trên 24dp), `bg_tile.xml` (tile menu 16dp), `bg_btn_gold.xml`
       (gradient vàng, dùng `<gradient>`), `bg_btn_shape_*.xml` cho 3 kiểu
       nút (pill/12dp/2dp). Icon mới nếu cần: `ic_search_big.xml`,
       `ic_anonymous.xml` (nhãn tab ẩn danh) — vẽ bằng `path` vector.
5. [ ] Layout mới: `activity_main.xml` viết lại thành WebView toàn màn
       hình + dock nổi + thanh tiến trình trên dock; `activity_main_classic.xml`
       giữ layout 2 thanh cũ (cho setting kiểu Cổ điển); `search_screen.xml`
       (màn tìm kiếm toàn màn hình); `menu_sheet.xml`; `tab_switcher.xml`
       (card deck + grid); `item_tab_card.xml` (thẻ xếp bài).
6. [ ] Trang chủ `about:home` (HTML trong `homeHtml()`): viết lại theo
       §5.1 — gradient nền, logo, ô tìm kiếm, nút Google duy nhất, footer
       LongBuSa.
7. [ ] `MainActivity.java`: thêm `applyUiPrefs()` (đọc §6), `applyDock()`
       (ẩn/hiện dock khi cuộn), `openSearchScreen()`, `openMenuSheet()`,
       `openTabSwitcher()` (card deck), chuyển Quay lại/Tiến tới/Trang chủ
       vào menu sheet; giữ lại mọi hàm `pref*()` cũ, thêm `prefBarStyle()`,
       `prefAddressPos()`, `prefButtonShape()`, `prefTabStyle()`,
       `prefFontScale()`, `prefHomeBg()`, `prefAnim()`, `prefDensity()`.
8. [ ] Cài đặt: thêm mục "Giao diện" với 10 mục §6 (dùng dialog
       `singleChoice` sẵn có); mục Nhà phát triển LongBuSa / Telegram giữ nguyên.
9. [ ] Kiểm tra: không còn tham chiếu tới `toolbar_top`/`toolbar_bottom`
       cũ khi ở kiểu Dock; setting Cổ điển vẫn chạy được layout cũ; đổi
       theme/accent không mất tab (đã sửa ở 1.0.1 — kiểm tra lại sau khi
       thêm `recreate()` cho setting mới).
10. [ ] Build 1.0.4 bằng `build.sh`, đo APK (phải ≤ 1 MB), kiểm chứng
        aapt2 badging + apksigner v2/v3 + testzip; cập nhật `NOVA_NOTES.md`
        mục 1.0.4; ghi rõ "chưa test trên máy thật" nếu không có thiết bị.

---

## 9. Nguồn tham khảo đã đọc

- Arc Search — MacStories review; Ark Browser (bản clone Arc trên Android,
  GeckoView + Material 3 Expressive) — bố cục dock 3 nút, menu sheet,
  card tab switcher, swipe đổi tab.
- Via Browser — tối giản cực đoan, ~1 MB, tùy biến trang chủ; Kiwi —
  Chromium + extension, giao diện sạch.
- Brave / Samsung Internet / Vivaldi — toolbar dưới tùy biến, chặn quảng
  cáo, tab; Vivaldi tùy biến sâu nhất nhưng nặng.
- Soul Browser — nút nổi và kéo thả mọi nút (chỉ mượn ý, không lấy toàn bộ).
- GliaKit "Night Glass" (dark glassmorphism navy + violet/cyan) và "Dark
  Editorial Luxe" (nền tối + gold + serif) — tham khảo bảng màu và cảm
  giác sang trọng; loại glassmorphism vì cần blur thật.
- Báo cáo tổng hợp browser 2026 (tankuday21/browse): đồng thuận ngành là
  thanh công cụ dưới thống nhất, tab dạng lưới, menu icon-row, trang chủ
  lưới shortcut — Arc Dock đi xa hơn đồng thuận đó một bước, đúng thứ
  "độc lạ" VXNQR cần.
