package vn.vxnqr.nova;

import android.content.Context;
import android.os.Build;
import android.webkit.WebView;

/**
 * Tab an danh: chay process rieng (:incognito), FLAG_SECURE (chan chup man hinh /
 * xem truoc trong recent apps), khong ghi lich su.
 * Nha phat trien: LongBuSa — Telegram: @longbusa
 */
public class IncognitoActivity extends MainActivity {
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        // 1.0.2 (bug #88): tach thu muc du lieu WebView cua process an danh.
        // Khong co dong nay, process :incognito dung chung thu muc app_webview
        // voi process chinh -> cookie/cache/localStorage an danh ghi xuong dia
        // chung va ro ri sang tab thuong (va nguoc lai). Phai goi TRUOC KHI
        // WebView dau tien duoc tao trong process — attachBaseContext chay
        // truoc onCreate, va chi chay trong process :incognito (activity nay
        // bi khoa android:process=":incognito" trong manifest). Chi co tu
        // API 28; API 24-27 chap nhan cach ly yeu hon (xoa cookie/storage khi
        // thoat, xem MainActivity.onDestroy).
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                WebView.setDataDirectorySuffix("incognito");
            } catch (Exception ignored) {}
        }
    }

    @Override
    protected boolean isIncognito() {
        return true;
    }
}
