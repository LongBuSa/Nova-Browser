package vn.vxnqr.nova;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.app.PictureInPictureParams;
import android.print.PrintManager;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Rational;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Nova Browser 1.0.1 — Activity chinh.
 * Pure Java, khong thu vien ngoai. WebView he thong lam engine.
 * Nha phat trien: LongBuSa — Telegram: @longbusa (https://t.me/longbusa)
 */
public class MainActivity extends Activity {

    protected boolean isIncognito() { return false; }

    // --- ID menu (PopupMenu tu them bang code) ---
    private static final int M_NEW_TAB = 1, M_INCOGNITO = 2, M_BOOKMARKS = 3, M_HISTORY = 4,
            M_DOWNLOADS = 5, M_DESKTOP = 6, M_TEXT_SIZE = 7, M_READER = 8, M_SOURCE = 9,
            M_FIND = 10, M_SHARE = 11, M_COPY_LINK = 12, M_QR = 13, M_SCAN_QR = 14,
            M_TRANSLATE = 15, M_SAVE_OFFLINE = 16, M_SCREENSHOT = 17, M_PRINT = 18,
            M_COOKIES = 19, M_PAGE_INFO = 20, M_PASSWORDS = 21, M_USERSCRIPTS = 22,
            M_SETTINGS = 23, M_ABOUT = 24, M_UPDATE = 25, M_REFRESH = 26, M_CLOSE_TAB = 27,
            M_ADBLOCK = 28, M_PIP = 29, M_TRANSLATE_BACK = 30, M_ADD_BOOKMARK = 31;

    private static final int REQ_SCAN_QR = 1001;
    private static final int REQ_STORAGE = 1002;
    private static final int REQ_IMPORT_SCRIPT = 1003;
    private static final String VERSION = "1.0.3";
    private static final String UPDATE_URL = "https://api.github.com/repos/LongBuSa/NovaBrowser/releases/latest";

    private static final String DESKTOP_UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36";
    private static final String MOBILE_UA = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36";

    static class Tab {
        WebView wv;
        String title = "";
        String url = "";
        int blocked = 0;
        Bitmap thumb = null; // thumbnail cache cho man chuyen tab (bug #16)
        boolean desktop = false;
        Set<String> askedMedia = new HashSet<>();
        boolean startScriptsDone = false; // 1.0.2: document-start da chay cho trang hien tai
    }

    private SharedPreferences prefs;
    private Db db;
    private Vault vault;
    private List<Userscript.Script> scripts = new ArrayList<>();


    private FrameLayout webContainer;
    private PullRefreshLayout pullRefresh;
    private EditText addressBar;
    private TextView tabCountView;
    private ProgressBar progressBar;
    private ListView suggestList;
    private LinearLayout toolbarTop, toolbarBottom;
    private ImageButton btnShield;

    private final List<Tab> tabs = new ArrayList<>();
    private int currentTab = -1;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Handler suggestHandler = new Handler(Looper.getMainLooper());
    private Runnable suggestTask;
    private String suggestQuery = null; // query cua lan fetchSuggest gan nhat (bug #2)
    private boolean mediaDialogOpen = false; // 1.0.2: chi 1 dialog tai media tai 1 thoi diem (bug #97)
    private long scriptsDirMtime = -1; // 1.0.2: nap lai userscript khi thu muc doi (bug #86)
    private String translatedFrom = null;
    private String pendingUser, pendingPass, pendingHost;
    private String pendingDownloadUrl = null; // cho xin quyen storage (bug #19)
    private AlertDialog settingsDialog = null; // tranh chong dialog cai dat (bug #56)
    private long otaDownloadId = -1; // 1.0.3: id download OTA de doi hoan tat
    private android.content.BroadcastReceiver otaReceiver = null; // 1.0.3: doi download OTA
    private int incognitoPageCount = 0; // 1.0.3: dem so trang da tai trong an danh (bug #124)
    private boolean incognitoDirChecked = false; // 1.0.3: da kiem tra thu muc an danh chua

    // --- Prefs helpers ---
    private boolean prefAdblock() { return prefs.getBoolean("adblock", true); }
    private boolean prefBlockPopup() { return prefs.getBoolean("block_popup", true); }
    private boolean prefJs() { return prefs.getBoolean("javascript", true); }
    private boolean prefBgAudio() { return prefs.getBoolean("bg_audio", false); }
    private boolean prefPullRefresh() { return prefs.getBoolean("pull_refresh", true); }
    private int prefEngine() { return prefs.getInt("engine", 0); }
    private int prefTextZoom() { return prefs.getInt("text_zoom", 100); }
    private String prefHome() { return prefs.getString("homepage", "https://www.google.com"); } // 1.0.2: trang chu mac dinh la Google

    private int accentColor() {
        // 1.0.2: bang mau nhan sang trong Navy + Gold — mac dinh Vang Gold.
        int[] acc = {0xFFC6A15B, 0xFF2E5AAC, 0xFF0F766E, 0xFF7F1D2D, 0xFF5B2A86, 0xFF8A94A6};
        int i = prefs.getInt("accent", 0);
        return acc[Math.max(0, Math.min(acc.length - 1, i))];
    }

    // 1.0.2: mau thanh cong cu theo theme — xanh navy sau. Khong dung mau accent
    // cho toolbar nua (toolbar vang gold + icon trang se tuong phan kem); accent
    // chi dung cho diem nhan (vien o dia chi khi focus, thanh tien trinh).
    private int barColor() {
        int theme = prefs.getInt("theme", 0);
        if (theme == 3) return 0xFF000000;
        if (theme == 2) return 0xFF0B1220;
        if (theme == 1) return 0xFF0F1B2D;
        int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (night == Configuration.UI_MODE_NIGHT_YES) return 0xFF0B1220;
        return 0xFF0F1B2D;
    }

    // 1.0.2: nen o dia chi — vien doi mau theo focus (vang gold mac dinh khi
    // focus), theo dung mau nhan nguoi dung chon trong Cai dat.
    private void applyAddressBarBg(boolean focused) {
        float d = getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable g =
                new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        g.setCornerRadius(20 * d);
        g.setColor(0xFF1B2A45);
        g.setStroke(focused ? (int) (2 * d) : (int) (1 * d),
                focused ? accentColor() : 0xFF2E425F);
        addressBar.setBackground(g);
    }

    private void applyThemePref() {
        int theme = prefs.getInt("theme", 0);
        if (theme == 2) setTheme(R.style.NovaTheme_Dark);
        else if (theme == 3) setTheme(R.style.NovaTheme_Amoled);
        else if (theme == 1) setTheme(R.style.NovaTheme);
        else {
            int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if (night == Configuration.UI_MODE_NIGHT_YES) setTheme(R.style.NovaTheme_Dark);
            else setTheme(R.style.NovaTheme);
        }
    }

    // Bug #4 (v1.0.0): truoc day chi doi mau 2 thanh cong cu theo theme-color cua trang,
    // khong doi mau status bar, khong khoi phuc mau accent khi trang khong co theme-color,
    // nen status bar xanh #2196F3 trong khi toolbar den #0f0f0f (mau theme-color cua YouTube)
    // sau khi quay lai trang chu. Ham nay doi mau ca 3 cho cung luc.
    private void applyBarColors(int color) {
        toolbarTop.setBackgroundColor(color);
        toolbarBottom.setBackgroundColor(color);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(color);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            View decor = getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (isLightColor(color)) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            decor.setSystemUiVisibility(flags);
        }
    }

    private static boolean isLightColor(int c) {
        double lum = 0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c);
        return lum > 160;
    }

    // ================= onCreate =================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = getSharedPreferences("nova", MODE_PRIVATE);
        applyThemePref();
        super.onCreate(savedInstanceState);
        if (isIncognito()) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        setContentView(R.layout.activity_main);
        // 1.0.3 (bug #112): Db (dau trang + lich su) CHI mo o process chinh.
        // Truoc day IncognitoActivity cung mo cung file nova.db tu process
        // :incognito — 2 process cung mo 1 file SQLite de gay "database is
        // locked" / hong DB, va mo duong doc du lieu thuong tu phien an danh.
        // An danh khong bao gio doc/ghi Db (da chan o showBookmarks,
        // showHistory, toggleBookmark, onPageFinished).
        db = isIncognito() ? null : new Db(this);
        vault = new Vault(this);
        loadScripts();

        webContainer = findViewById(R.id.web_container);
        pullRefresh = findViewById(R.id.pull_refresh);
        addressBar = findViewById(R.id.address_bar);
        tabCountView = findViewById(R.id.tab_count);
        progressBar = findViewById(R.id.progress);
        suggestList = findViewById(R.id.suggest_list);
        toolbarTop = findViewById(R.id.toolbar_top);
        toolbarBottom = findViewById(R.id.toolbar_bottom);
        btnShield = findViewById(R.id.btn_shield);

        // Mau thanh cong cu + status bar theo theme (bug #4, 1.0.2: mau navy)
        applyBarColors(barColor());
        // 1.0.2: mau nhan (mac dinh Vang Gold) dung cho thanh tien trinh.
        if (Build.VERSION.SDK_INT >= 21) {
            progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(accentColor()));
        }
        applyAddressBarBg(false);

        pullRefresh.setRefreshEnabled(prefPullRefresh());
        pullRefresh.setOnRefreshListener(new PullRefreshLayout.OnRefreshListener() {
            // Bug #17 (v1.0.0): truoc day an spinner sau 1200ms co dinh du trang chua tai
            // xong. Gio chi reload; onPageFinished/onReceivedError se tat spinner.
            @Override public void onRefresh() {
                Tab t = cur();
                if (t != null) t.wv.reload();
            }
        });

        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { Tab t = cur(); if (t != null && t.wv.canGoBack()) t.wv.goBack(); }
        });
        findViewById(R.id.btn_forward).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { Tab t = cur(); if (t != null && t.wv.canGoForward()) t.wv.goForward(); }
        });
        findViewById(R.id.btn_home).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { goHome(); }
        });
        View.OnClickListener tabsClick = new View.OnClickListener() {
            @Override public void onClick(View v) { showTabSwitcher(); }
        };
        findViewById(R.id.btn_tabs).setOnClickListener(tabsClick);
        findViewById(R.id.btn_tabs_top).setOnClickListener(tabsClick);
        findViewById(R.id.btn_menu).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showMenu(v); }
        });
        btnShield.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Tab t = cur();
                int b = 0;
                if (t != null) { synchronized (t) { b = t.blocked; } }
                // 1.0.3: CHI hien so quang cao da chan — bo han phan so luat
                // ("• N luat") khoi moi cho hien thi (VXNQR yeu cau).
                Toast.makeText(MainActivity.this, getString(R.string.blocked_count, b), Toast.LENGTH_SHORT).show();
            }
        });

        addressBar.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_GO || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    navigate(addressBar.getText().toString());
                    hideKeyboard();
                    suggestList.setVisibility(View.GONE);
                    return true;
                }
                return false;
            }
        });
        addressBar.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View v, boolean hasFocus) {
                applyAddressBarBg(hasFocus); // 1.0.2: vien o dia chi doi mau theo focus
                if (hasFocus) {
                    addressBar.selectAll();
                    // Bug #2: truoc day focus la goi fetchSuggest ngay, dropdown co the
                    // bat mo khi nguoi dung chua go gi. Chi goi y khi nguoi dung go.
                } else {
                    suggestList.setVisibility(View.GONE);
                }
            }
        });
        addressBar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                // Bug #2 (nguyen nhan chinh): setText() tu code (onPageStarted,
                // onPageFinished, switchTab) cung kich hoat TextWatcher, lam dropdown
                // goi y bat len de len WebView sau moi lan tai trang. Chi fetch khi
                // nguoi dung dang go that (address bar dang focus).
                if (!addressBar.hasFocus()) return;
                if (suggestTask != null) suggestHandler.removeCallbacks(suggestTask);
                final String q = s.toString();
                suggestTask = new Runnable() {
                    @Override public void run() { fetchSuggest(q); }
                };
                suggestHandler.postDelayed(suggestTask, 300);
            }
        });

        // Tab dau tien — khoi phuc tab cu khi activity bi recreate (doi theme/accent,
        // he thong kill app), bug #74 (v1.0.0): doi theme lam mat het tab dang mo vi
        // onDestroy huy WebView ma khong luu lai URL nao.
        boolean restored = false;
        if (savedInstanceState != null) {
            ArrayList<String> urls = savedInstanceState.getStringArrayList("tab_urls");
            int savedCurrent = savedInstanceState.getInt("current_tab", 0);
            if (urls != null && !urls.isEmpty()) {
                boolean[] desktops = savedInstanceState.getBooleanArray("tab_desktop");
                for (int i = 0; i < urls.size(); i++) {
                    String u = urls.get(i);
                    Tab tb = newTab(null, false);
                    // 1.0.2 (bug #101): khoi phuc ca che do may tinh cua tab.
                    if (desktops != null && i < desktops.length && desktops[i]) {
                        tb.desktop = true;
                        tb.wv.getSettings().setUserAgentString(DESKTOP_UA);
                    }
                    if (u != null && !u.isEmpty() && !u.startsWith("about:")) loadInTab(tb, u);
                }
                int idx = Math.max(0, Math.min(savedCurrent, tabs.size() - 1));
                switchTab(idx);
                if (tabs.get(idx).url == null || tabs.get(idx).url.isEmpty()) goHome();
                restored = true;
            }
        }
        if (!restored) {
            String startUrl = null;
            Intent intent = getIntent();
            if (intent != null && Intent.ACTION_VIEW.equals(intent.getAction()) && intent.getData() != null) {
                startUrl = intent.getData().toString();
            }
            newTab(startUrl, true);
            if (startUrl == null) goHome();
        }
    }

    private void loadScripts() {
        try {
            java.io.File dir = new java.io.File(getExternalFilesDir(null), "Userscripts");
            scripts = Userscript.loadAll(dir);
            scriptsDirMtime = dir.exists() ? dir.lastModified() : -1;
            // 1.0.2: khoi phuc trang thai bat/tat theo ten file (mac dinh bat).
            for (Userscript.Script s : scripts) {
                s.enabled = prefs.getBoolean("us_enabled_" + s.fileName, true);
            }
        } catch (Exception e) {
            scripts = new ArrayList<>();
        }
    }

    private void hideKeyboard() {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(addressBar.getWindowToken(), 0);
            addressBar.clearFocus();
        } catch (Exception ignored) {}
    }

    private Tab cur() {
        if (currentTab < 0 || currentTab >= tabs.size()) return null;
        return tabs.get(currentTab);
    }

    // ================= Tab =================
    private Tab newTab(String url, boolean focus) {
        Tab t = new Tab();
        t.wv = createWebView(t);
        tabs.add(t);
        if (focus) switchTab(tabs.size() - 1);
        updateTabCount();
        if (url != null && !url.isEmpty()) loadInTab(t, url);
        return t;
    }

    private void switchTab(int idx) {
        if (idx < 0 || idx >= tabs.size()) return;
        Tab old = cur();
        if (old != null) {
            if (old.wv.getParent() != null) webContainer.removeView(old.wv);
            // 1.0.2 (bug #102): tam dung tab cu (tru khi bat nhac nen), tranh
            // tab nen chay JS ngam ton pin.
            if (!prefBgAudio()) { try { old.wv.onPause(); } catch (Exception ignored) {} }
        }
        currentTab = idx;
        Tab t = tabs.get(idx);
        try { t.wv.onResume(); } catch (Exception ignored) {}
        // 1.0.2 (bug #109): tab khoi phuc co URL rong thi ve Google thay vi
        // de trang trang.
        if (t.url == null || t.url.isEmpty()) {
            loadInTab(t, "https://www.google.com");
        }
        if (t.wv.getParent() == null) webContainer.addView(t.wv);
        pullRefresh.setWebView(t.wv);
        addressBar.setText(t.url == null ? "" : t.url);
        suggestList.setVisibility(View.GONE); // bug #2: doi tab khong duoc mo dropdown
        updateTabCount();
        applyThemeColor(t);
    }

    private void closeTab(int idx) {
        if (idx < 0 || idx >= tabs.size()) return;
        if (tabs.size() <= 1) {
            // Bug #34 (v1.0.0): dong tab cuoi cung thi finish() thoat app ngay ca khi
            // dang o man chuyen tab. Gio ve trang chu thay vi thoat.
            Tab only = tabs.get(0);
            synchronized (only) { only.blocked = 0; }
            only.askedMedia.clear();
            goHome();
            return;
        }
        Tab t = tabs.remove(idx);
        if (t.wv.getParent() != null) webContainer.removeView(t.wv);
        // 1.0.2 (bug #96): KHONG recycle o day — man chuyen tab van co the dang
        // ve bitmap nay (dong tab tu trong dialog), recycle se crash.
        t.thumb = null;
        t.wv.destroy();
        // Bug #7 (v1.0.0): "if (currentTab >= idx) currentTab--" tru ca khi dong tab
        // o SAU tab hien tai, lam nhay ve tab truoc. Chi tru khi dong tab o truoc.
        if (idx < currentTab) currentTab--;
        else if (idx == currentTab && currentTab >= tabs.size()) currentTab = tabs.size() - 1;
        if (currentTab < 0) currentTab = 0;
        if (!tabs.isEmpty()) switchTab(currentTab);
        updateTabCount();
    }

    private void updateTabCount() {
        tabCountView.setText(getString(R.string.tab_count, tabs.size()));
    }

    private void goHome() {
        // 1.0.2 (bug #111): trang chu mac dinh la Google (theo yeu cau VXNQR);
        // go cac web nhanh khac (YouTube/Wikipedia/Coc Coc) va bo han trang
        // chu tuy chinh about:home. Neu nguoi dung dat trang chu rieng trong
        // Cai dat thi dung trang do; de trong thi ve Google.
        Tab t = cur();
        if (t == null) return;
        synchronized (t) { t.blocked = 0; }
        t.askedMedia.clear();
        suggestList.setVisibility(View.GONE);
        String home = prefHome();
        if (home == null || home.isEmpty()) home = "https://www.google.com";
        navigate(home);
    }

    private void navigate(String input) {
        Tab t = cur();
        if (t == null) return;
        // 1.0.2 (bug #107): go tim kiem rong -> Google voi q rong, vo nghia.
        if (input == null || input.trim().isEmpty()) return;
        suggestList.setVisibility(View.GONE); // bug #2: dieu huong la dong dropdown
        String url = Util.normalizeUrl(input);
        if (url == null) url = Util.searchUrl(input.trim(), prefEngine());
        loadInTab(t, url);
    }

    private void loadInTab(Tab t, String url) {
        t.url = url;
        synchronized (t) { t.blocked = 0; }
        t.askedMedia.clear();
        t.wv.loadUrl(url);
    }

    private void applyThemeColor(final Tab t) {
        if (t == null || t.wv == null) return;
        t.wv.evaluateJavascript(
            "(function(){var m=document.querySelector('meta[name=\"theme-color\"]');return m?m.content:''})();",
            new ValueCallback<String>() {
                @Override public void onReceiveValue(String v) {
                    // Bug #12 (v1.0.0): callback bat dong bo, neu nguoi dung doi tab truoc
                    // khi callback ve thi mau cua tab cu ap len toolbar. Chi ap khi tab
                    // van la tab hien tai.
                    if (t != cur()) return;
                    // Bug #4: trang khong co theme-color thi KHOI PHUC mau thanh
                    // navy theo theme (1.0.2: khong dung mau accent cho toolbar nua).
                    if (v == null) { applyBarColors(barColor()); return; }
                    v = v.replace("\"", "").trim();
                    if (v.isEmpty()) { applyBarColors(barColor()); return; }
                    try {
                        applyBarColors(Color.parseColor(v));
                    } catch (Exception ignored) {
                        applyBarColors(barColor());
                    }
                }
            });
    }

    // ================= WebView =================
    private WebView createWebView(final Tab tab) {
        WebView wv = new WebView(this);
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(prefJs());
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        // 1.0.3 (bug #113): an danh KHONG luu du lieu form (ten dang nhap, chu
        // da go) xuong dia — mac dinh WebView luu form data vao thu muc du
        // lieu WebView; tat han trong phien an danh.
        if (isIncognito()) s.setSaveFormData(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSupportMultipleWindows(false);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(prefTextZoom());
        s.setUserAgentString(MOBILE_UA);

        wv.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void savePass(final String user, final String pass) {
                if (user == null || pass == null || pass.isEmpty()) return;
                // 1.0.2 (bug #91): KHONG luu mat khau tu phien an danh; dung tab
                // da capture (tab cua WebView nay) thay vi cur() — doi tab nhanh
                // lam sai host.
                if (isIncognito()) return;
                pendingUser = user; pendingPass = pass;
                pendingHost = Util.hostOf(tab.url);
                ui.post(new Runnable() {
                    @Override public void run() {
                        new AlertDialog.Builder(MainActivity.this)
                            .setMessage(R.string.save_password_q)
                            .setPositiveButton(R.string.save, new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface d, int w) {
                                    vault.save(pendingHost, pendingUser, pendingPass);
                                    Toast.makeText(MainActivity.this, R.string.password_saved, Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNegativeButton(R.string.cancel, null)
                            .show();
                    }
                });
            }
        }, "NovaBridge");

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("about:")
                        || url.startsWith("view-source:") || url.startsWith("data:")) {
                    return false; // de WebView tu tai
                }
                // Link app khac (tel:, mailto:, intent:...) -> mo app ngoai
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(i);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, R.string.open_external, Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                // Bat link media -> hoi tai (chi hoi 1 lan moi link, 1 dialog tai
                // 1 thoi diem — 1.0.2 bug #97: truoc day moi link media mo 1 dialog,
                // trang nhieu video chong dialog len nhau).
                if (Util.isMediaUrl(url) && !request.isForMainFrame() && !tab.askedMedia.contains(url)) {
                    tab.askedMedia.add(url);
                    final String u = url;
                    ui.post(new Runnable() {
                        @Override public void run() {
                            if (mediaDialogOpen) return;
                            mediaDialogOpen = true;
                            new AlertDialog.Builder(MainActivity.this)
                                .setMessage(getString(R.string.download_media) + "\n" + Util.fileNameOf(u))
                                .setPositiveButton(R.string.download_started, new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface d, int w) { downloadFile(u); }
                                })
                                .setNegativeButton(R.string.cancel, null)
                                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                    @Override public void onDismiss(DialogInterface d) { mediaDialogOpen = false; }
                                })
                                .show();
                        }
                    });
                }
                // Chan quang cao (tru main frame)
                if (prefAdblock() && !request.isForMainFrame() && AdBlock.isBlocked(url)) {
                    // Bug #49 (v1.0.0): shouldInterceptRequest chay tren nhieu thread,
                    // tab.blocked++ khong dong bo co the mat dem.
                    synchronized (tab) { tab.blocked++; }
                    return new WebResourceResponse("text/plain", "UTF-8",
                            new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                tab.url = url;
                // Bug #1: reset bo dem theo tung trang — ca dieu huong bang link trong
                // trang va Back/Forward (khong qua loadInTab) cung reset.
                synchronized (tab) { tab.blocked = 0; }
                tab.askedMedia.clear(); // 1.0.2 (bug #110): trang moi duoc hoi tai media lai
                // 1.0.2 (bug #99): roi khoi trang dich thi quen URL goc cu.
                if (translatedFrom != null && (url == null || !url.contains("translate.google.com"))) {
                    translatedFrom = null;
                }
                Tab c = cur(); // 1.0.2 (bug #108): cur() co the null -> tranh NPE
                if (c != null && view == c.wv) {
                    addressBar.setText(url);
                    progressBar.setVisibility(View.VISIBLE);
                    suggestList.setVisibility(View.GONE); // bug #2
                }
                // Userscript document-start KHONG chay o day nua (1.0.2, bug #79):
                // onPageStarted qua muon, JS co the chay trong context cua trang cu.
                // Chi danh dau, chay that o onPageCommitVisible.
                tab.startScriptsDone = false;
            }

            // 1.0.2 (bug #79): document-start chay o day thay vi onPageStarted.
            // API 23+: trang da commit, JS context la cua trang moi, chay truoc
            // hau het script cua trang.
            @Override
            public void onPageCommitVisible(WebView view, String url) {
                super.onPageCommitVisible(view, url);
                runScripts(tab, url, true);
                tab.startScriptsDone = true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                tab.url = url;
                // 1.0.3 (bug #124): TU KIEM tra cach ly an danh tren may that.
                // setDataDirectorySuffix("incognito") phai tao ra thu muc
                // app_webview_incognito rieng; neu sau 2 lan tai trang trong
                // an danh ma thu muc nay van khong ton tai thi WebView tren may
                // do khong ton trong suffix -> bao nguoi dung 1 lan (chi canh
                // bao, khong crash). Kiem tra muon (lan tai thu 2) de tranh
                // bao nham khi thu muc chua kip tao o lan dau.
                if (isIncognito() && !incognitoDirChecked) {
                    incognitoPageCount++;
                    if (incognitoPageCount >= 2) {
                        incognitoDirChecked = true;
                        if (Build.VERSION.SDK_INT >= 28) {
                            java.io.File d = new java.io.File(getApplicationInfo().dataDir, "app_webview_incognito");
                            if (!d.exists()) {
                                Toast.makeText(MainActivity.this, R.string.incognito_dir_warn, Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                }
                // 1.0.2 (bug #96): KHONG recycle thumbnail o day — man chuyen tab co
                // the van dang ve bitmap nay, recycle se crash "recycled bitmap".
                // Chi bo tham chieu, de GC thu hoi (anh nho 96x64).
                tab.thumb = null;
                Tab c = cur(); // 1.0.2 (bug #108): tranh NPE khi cur() null
                if (c != null && view == c.wv) {
                    addressBar.setText(url);
                    progressBar.setVisibility(View.GONE);
                    pullRefresh.setRefreshing(false);
                    applyThemeColor(tab);
                }
                if (!isIncognito() && !url.startsWith("about:") && !url.startsWith("view-source:")) {
                    // Bug #50 (v1.0.0): ghi SQLite tren UI thread moi lan tai xong gay giat.
                    final String fTitle = view.getTitle(), fUrl = url;
                    new Thread(new Runnable() {
                        @Override public void run() { db.addHistory(fTitle, fUrl); }
                    }).start();
                }
                // 1.0.2: phong tru onPageCommitVisible khong chay (trang loi...),
                // chay bu document-start truoc document-end, khong chay 2 lan
                // nho co startScriptsDone.
                if (!tab.startScriptsDone) {
                    runScripts(tab, url, true);
                    tab.startScriptsDone = true;
                }
                // Userscript document-end + tu dien mat khau
                runScripts(tab, url, false);
                injectPasswordHelper(tab, url);
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                Tab c = cur(); // 1.0.2 (bug #108)
                if (c != null && view == c.wv) {
                    pullRefresh.setRefreshing(false);
                    Toast.makeText(MainActivity.this, R.string.error_load, Toast.LENGTH_SHORT).show();
                }
            }

            // Bug #18 (v1.0.0): ban 3 tham so da deprecated, tren API 23+ he thong goi
            // ban nay thay the; khong override thi loi tai trang chinh im lang.
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, android.webkit.WebResourceError error) {
                Tab c = cur(); // 1.0.2 (bug #108)
                if (request != null && request.isForMainFrame() && c != null && view == c.wv) {
                    pullRefresh.setRefreshing(false);
                    Toast.makeText(MainActivity.this, R.string.error_load, Toast.LENGTH_SHORT).show();
                }
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int progress) {
                Tab c = cur(); // 1.0.2 (bug #108): tranh NPE khi cur() null
                if (c != null && view == c.wv) {
                    progressBar.setProgress(progress);
                    if (progress >= 100) {
                        progressBar.setVisibility(View.GONE);
                        // 1.0.2 (bug #103): tat ca spinner keo-lam-moi o day nua,
                        // phong tru onPageFinished khong toi (tai bi huy giua chung).
                        pullRefresh.setRefreshing(false);
                    } else if (progressBar.getVisibility() != View.VISIBLE) progressBar.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                tab.title = title == null ? "" : title;
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, android.os.Message resultMsg) {
                if (prefBlockPopup()) return false; // chan popup
                // Bug #14 (v1.0.0): truoc day return false ca hai nhanh, tat chan popup
                // van khong mo duoc link target=_blank. Gio mo popup vao tab moi.
                Tab nt = newTab(null, true);
                android.webkit.WebView.WebViewTransport transport =
                        (android.webkit.WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(nt.wv);
                resultMsg.sendToTarget();
                return true;
            }
        });

        wv.setDownloadListener(new android.webkit.DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition,
                                        String mimetype, long contentLength) {
                // 1.0.2 (bug #100): DownloadManager khong tai duoc blob:/data: URL
                // (du lieu nam trong bo nho trang) — bao ro thay vi that bai im lang.
                if (url != null && (url.startsWith("blob:") || url.startsWith("data:"))) {
                    Toast.makeText(MainActivity.this, R.string.download_blob, Toast.LENGTH_SHORT).show();
                    return;
                }
                downloadFile(url);
            }
        });

        wv.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return wv;
    }

    // Bug #10 (v1.0.0): truoc day dung cur() (tab hien tai) thay vi tab vua tai xong;
    // chuyen tab nhanh trong luc tai lam script/mat khau chay nham tab.
    // 1.0.2 (bug #80/#87): KHONG chay userscript trong tab an danh va chi chay
    // tren URL http(s) — tranh ro ri du lieu an danh va chay nham tren
    // about:home / view-source: / data:.
    private void runScripts(Tab t, String url, boolean start) {
        if (t == null || t.wv == null || scripts.isEmpty() || isIncognito()) return;
        if (url == null || (!url.startsWith("http://") && !url.startsWith("https://"))) return;
        for (Userscript.Script s : scripts) {
            if (!s.enabled) continue;
            boolean isStart = "document-start".equals(s.runAt);
            if (isStart != start) continue;
            if (!Userscript.matches(s, url)) continue;
            try { t.wv.evaluateJavascript(s.code, null); } catch (Exception ignored) {}
        }
    }

    private void injectPasswordHelper(final Tab t, String url) {
        // Bug #11 (v1.0.0): truoc day helper chay ca trong tab an danh, hoi luu mat
        // khau tu phien an danh. An danh thi khong dien, khong luu mat khau.
        if (t == null || t.wv == null || isIncognito()) return;
        final String host = Util.hostOf(url);
        if (host.isEmpty()) return;
        final String[] creds = vault.load(host);
        StringBuilder js = new StringBuilder("(function(){");
        js.append("var ps=document.querySelector('input[type=password]');if(!ps)return;");
        if (creds != null) {
            js.append("var f=ps.form;var us=f?f.querySelector('input[type=text],input[type=email],input:not([type])'):null;");
            // 1.0.2 (bug #105): dispatch su kien input sau khi dien — form React
            // chi nhan gia tri khi co su kien input (gan .value truc tiep khong du).
            js.append("function nv(el,v){if(!el)return;el.value=v;el.dispatchEvent(new Event('input',{bubbles:true}));}");
            js.append("nv(us,'").append(escJs(creds[0])).append("');");
            js.append("nv(ps,'").append(escJs(creds[1])).append("');");
        }
        js.append("var f=ps.form;if(!f)return;");
        js.append("f.addEventListener('submit',function(){var us=f.querySelector('input[type=text],input[type=email],input:not([type])');");
        js.append("NovaBridge.savePass(us?us.value:'',ps.value);});");
        js.append("})();");
        try { t.wv.evaluateJavascript(js.toString(), null); } catch (Exception ignored) {}
    }

    private String escJs(String s) {
        return s.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n").replace("\r", "\\r");
    }

    // ================= Dieu huong / tai xuong =================
    private void downloadFile(String url) {
        // 1.0.3 (bug #119): tai file trong an danh luu xuong thu muc Downloads
        // cong khai + hien trong giao dien tai xuong he thong — file an danh
        // ton tai vinh vien sau khi thoat an danh. Chan han (bao ro).
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_download, Toast.LENGTH_SHORT).show();
            return;
        }
        // Bug #19 (v1.0.0): tren API 24-28 DownloadManager can WRITE_EXTERNAL_STORAGE
        // runtime; truoc day khong xin quyen nen tai that bai im lang.
        if (Build.VERSION.SDK_INT >= 23 && Build.VERSION.SDK_INT < 29
                && checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            pendingDownloadUrl = url;
            requestPermissions(new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_STORAGE);
            return;
        }
        enqueueDownload(url);
    }

    private void enqueueDownload(String url) {
        try {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setTitle(Util.fileNameOf(url));
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, Util.fileNameOf(url));
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.allowScanningByMediaScanner();
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            dm.enqueue(req);
            Toast.makeText(this, R.string.download_started, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_STORAGE && pendingDownloadUrl != null) {
            String u = pendingDownloadUrl;
            pendingDownloadUrl = null;
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                enqueueDownload(u);
            } else {
                Toast.makeText(this, R.string.error_load, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void shareCurrent() {
        Tab t = cur();
        if (t == null || t.url == null) return;
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, Util.cleanUrl(t.url));
        startActivity(Intent.createChooser(i, getString(R.string.menu_share)));
    }

    private void copyCleanLink() {
        Tab t = cur();
        if (t == null || t.url == null) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("url", Util.cleanUrl(t.url)));
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
    }

    // ================= Goi y tim kiem =================
    private void fetchSuggest(final String q) {
        // 1.0.3 (bug #118): goi y gui TUNG PHIM nguoi dung go sang may chu
        // Google Suggest — trong an danh la ro ri noi dung go sang ben thu
        // ba. An danh khong goi y mang, an luon dropdown.
        if (isIncognito()) {
            suggestList.setVisibility(View.GONE);
            return;
        }
        if (q == null || q.trim().isEmpty()) {
            suggestList.setVisibility(View.GONE);
            return;
        }
        suggestQuery = q; // bug #2/#37: nho query de kiem tra khi ket qua ve
        new Thread(new Runnable() {
            @Override public void run() {
                final List<String> out = new ArrayList<>();
                try {
                    URL u = new URL("https://suggestqueries.google.com/complete/search?client=firefox&hl=vi&q=" + Util.encode(q));
                    HttpURLConnection c = (HttpURLConnection) u.openConnection();
                    c.setConnectTimeout(4000);
                    c.setReadTimeout(4000);
                    InputStream in = c.getInputStream();
                    StringBuilder sb = new StringBuilder();
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) sb.append(new String(buf, 0, n, "UTF-8"));
                    in.close();
                    out.addAll(parseSuggest(sb.toString()));
                } catch (Exception ignored) {}
                ui.post(new Runnable() {
                    @Override public void run() { showSuggest(out); }
                });
            }
        }).start();
    }

    /** Goi y tra ve dang ["q",["s1","s2"...],["d1"...],{...metadata...}].
     * Bug #2 (v1.0.0): parser cu trich MOI chuoi trong ngoac kep sau chuoi dau,
     * ke ca key metadata "google:suggestsubtypes" va cac chuoi mo ta — do la ly do
     * anh 2 hien dong "google:suggestsubtypes" va cac URL thua. Chi doc mang thu 2. */
    private List<String> parseSuggest(String json) {
        List<String> out = new ArrayList<>();
        if (json == null) return out;
        int first = json.indexOf('[');
        if (first < 0) return out;
        int second = json.indexOf('[', first + 1);
        if (second < 0) return out;
        int i = second + 1;
        while (i < json.length() && out.size() < 8) {
            char c = json.charAt(i);
            if (c == ']') break;
            if (c == '"') {
                StringBuilder sb = new StringBuilder();
                i++;
                while (i < json.length()) {
                    char ch = json.charAt(i);
                    if (ch == '\\' && i + 1 < json.length()) {
                        char nx = json.charAt(i + 1);
                        if (nx == 'u' && i + 5 < json.length()) {
                            try { sb.append((char) Integer.parseInt(json.substring(i + 2, i + 6), 16)); } catch (Exception ignored) {}
                            i += 6;
                        } else {
                            if (nx == 'n') sb.append('\n');
                            else if (nx == 't') sb.append('\t');
                            else if (nx == 'r') sb.append('\r');
                            else sb.append(nx);
                            i += 2;
                        }
                        continue;
                    }
                    if (ch == '"') break;
                    sb.append(ch);
                    i++;
                }
                String s = sb.toString().trim();
                if (!s.isEmpty() && !s.startsWith("google:")) out.add(s);
            }
            i++;
        }
        return out;
    }

    private void showSuggest(final List<String> items) {
        // Bug #2: chi hien khi nguoi dung dang go that (address bar focus) va query
        // van khop chu hien tai — ket qua cua query cu (race) hoac do setText() tu
        // code kich hoat deu bi chan, khong de len WebView nua.
        if (items.isEmpty() || !addressBar.hasFocus()) {
            suggestList.setVisibility(View.GONE);
            return;
        }
        if (suggestQuery == null || !suggestQuery.equals(addressBar.getText().toString())) {
            suggestList.setVisibility(View.GONE);
            return;
        }
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        suggestList.setAdapter(ad);
        suggestList.setVisibility(View.VISIBLE);
        suggestList.post(new Runnable() {
            @Override public void run() { capSuggestHeight(); }
        });
        suggestList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                suggestList.setVisibility(View.GONE);
                navigate(items.get(pos));
                hideKeyboard();
            }
        });
    }

    // Bug #2: ListView wrap_content voi nhieu item chiem gan het man hinh.
    // Gioi han chieu cao toi da 320dp.
    private void capSuggestHeight() {
        if (suggestList.getAdapter() == null) return;
        int max = (int) (320 * getResources().getDisplayMetrics().density);
        int total = 0;
        int count = suggestList.getAdapter().getCount();
        for (int i = 0; i < count; i++) {
            View v = suggestList.getAdapter().getView(i, null, suggestList);
            v.measure(View.MeasureSpec.makeMeasureSpec(suggestList.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            total += v.getMeasuredHeight();
            if (total >= max) break;
        }
        ViewGroup.LayoutParams lp = suggestList.getLayoutParams();
        lp.height = Math.min(total, max);
        suggestList.setLayoutParams(lp);
    }

    // ================= Menu =================
    private void showMenu(View anchor) {
        final Tab t = cur();
        PopupMenu pm = new PopupMenu(this, anchor);
        android.view.Menu m = pm.getMenu();
        m.add(0, M_NEW_TAB, 0, R.string.menu_new_tab);
        m.add(0, M_INCOGNITO, 0, R.string.menu_incognito);
        m.add(0, M_BOOKMARKS, 0, R.string.menu_bookmarks);
        m.add(0, M_ADD_BOOKMARK, 0, R.string.menu_add_bookmark);
        m.add(0, M_HISTORY, 0, R.string.menu_history);
        m.add(0, M_DOWNLOADS, 0, R.string.menu_downloads);
        m.add(0, M_DESKTOP, 0, t != null && t.desktop ? R.string.desktop_off : R.string.desktop_on);
        m.add(0, M_TEXT_SIZE, 0, R.string.menu_text_size);
        m.add(0, M_READER, 0, R.string.menu_reader);
        m.add(0, M_SOURCE, 0, R.string.menu_source);
        m.add(0, M_FIND, 0, R.string.menu_find);
        m.add(0, M_SHARE, 0, R.string.menu_share);
        m.add(0, M_COPY_LINK, 0, R.string.menu_copy_link);
        m.add(0, M_QR, 0, R.string.menu_qr);
        m.add(0, M_SCAN_QR, 0, R.string.menu_scan_qr);
        m.add(0, M_TRANSLATE, 0, R.string.menu_translate);
        if (translatedFrom != null) m.add(0, M_TRANSLATE_BACK, 0, R.string.translate_back);
        m.add(0, M_SAVE_OFFLINE, 0, R.string.menu_save_offline);
        m.add(0, M_SCREENSHOT, 0, R.string.menu_screenshot);
        m.add(0, M_PRINT, 0, R.string.menu_print);
        m.add(0, M_COOKIES, 0, R.string.menu_cookies);
        m.add(0, M_PAGE_INFO, 0, R.string.menu_page_info);
        m.add(0, M_PASSWORDS, 0, R.string.menu_passwords);
        m.add(0, M_USERSCRIPTS, 0, R.string.menu_userscripts);
        m.add(0, M_PIP, 0, R.string.pip);
        m.add(0, M_ADBLOCK, 0, getString(R.string.menu_adblock) + (prefAdblock() ? " (Bật)" : " (Tắt)"));
        m.add(0, M_REFRESH, 0, R.string.menu_refresh);
        m.add(0, M_CLOSE_TAB, 0, R.string.menu_close_tab);
        m.add(0, M_SETTINGS, 0, R.string.menu_settings);
        m.add(0, M_ABOUT, 0, R.string.menu_about);
        m.add(0, M_UPDATE, 0, R.string.menu_check_update);
        pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override public boolean onMenuItemClick(MenuItem item) {
                return onMenuAction(item.getItemId());
            }
        });
        pm.show();
    }

    private boolean onMenuAction(int id) {
        final Tab t = cur();
        switch (id) {
            case M_NEW_TAB: newTab(null, true); goHome(); return true;
            case M_INCOGNITO:
                // 1.0.3 (bug #114): dang o an danh ma mo them IncognitoActivity
                // nua se tao them 1 cua so an danh rieng (tab rieng, stack Back
                // roi) — chi mo tab moi trong cua so an danh hien tai.
                if (isIncognito()) { newTab(null, true); goHome(); }
                else startActivity(new Intent(this, IncognitoActivity.class));
                return true;
            case M_BOOKMARKS: showBookmarks(); return true;
            case M_ADD_BOOKMARK: toggleBookmark(); return true;
            case M_HISTORY: showHistory(); return true;
            case M_DOWNLOADS:
                // 1.0.3 (bug #115): mo man tai xuong he thong tu an danh se lo
                // danh sach file da tai o tab thuong — chan.
                if (isIncognito()) {
                    Toast.makeText(this, R.string.incognito_no_downloads, Toast.LENGTH_SHORT).show();
                    return true;
                }
                // Bug #55 (v1.0.0): mot so may khong co app xu ly ACTION_VIEW_DOWNLOADS
                // -> ActivityNotFoundException crash vi khong try/catch.
                try {
                    startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS));
                } catch (Exception e) {
                    Toast.makeText(this, R.string.error_load, Toast.LENGTH_SHORT).show();
                }
                return true;
            case M_DESKTOP:
                if (t != null) {
                    t.desktop = !t.desktop;
                    t.wv.getSettings().setUserAgentString(t.desktop ? DESKTOP_UA : MOBILE_UA);
                    t.wv.getSettings().setUseWideViewPort(true);
                    t.wv.getSettings().setLoadWithOverviewMode(true);
                    t.wv.reload();
                    Toast.makeText(this, t.desktop ? R.string.desktop_on : R.string.desktop_off, Toast.LENGTH_SHORT).show();
                }
                return true;
            case M_TEXT_SIZE: showTextSize(); return true;
            case M_READER: showReader(); return true;
            case M_SOURCE:
                if (t != null && t.url != null && t.url.startsWith("http")) loadInTab(t, "view-source:" + t.url);
                return true;
            case M_FIND: showFind(); return true;
            case M_SHARE: shareCurrent(); return true;
            case M_COPY_LINK: copyCleanLink(); return true;
            case M_QR: showQr(); return true;
            case M_SCAN_QR: scanQr(); return true;
            case M_TRANSLATE:
                // 1.0.3 (bug #116): dich trang gui URL an danh sang may chu
                // Google Translate (ben thu ba) — ro ri URL an danh. Chan.
                if (isIncognito()) {
                    Toast.makeText(this, R.string.incognito_no_translate, Toast.LENGTH_SHORT).show();
                    return true;
                }
                if (t != null && t.url != null && t.url.startsWith("http")) {
                    translatedFrom = t.url;
                    loadInTab(t, "https://translate.google.com/translate?sl=auto&tl=vi&u=" + Util.encode(t.url));
                }
                return true;
            case M_TRANSLATE_BACK:
                if (translatedFrom != null && t != null) {
                    loadInTab(t, translatedFrom);
                    translatedFrom = null;
                }
                return true;
            case M_SAVE_OFFLINE: saveOffline(); return true;
            case M_SCREENSHOT: takeScreenshot(); return true;
            case M_PRINT: printPage(); return true;
            case M_COOKIES: showCookies(); return true;
            case M_PAGE_INFO: showPageInfo(); return true;
            case M_PASSWORDS: showPasswords(); return true;
            case M_USERSCRIPTS: showUserscripts(); return true;
            case M_PIP: enterPip(); return true;
            case M_ADBLOCK:
                prefs.edit().putBoolean("adblock", !prefAdblock()).apply();
                if (t != null) {
                    synchronized (t) { t.blocked = 0; } // doi trang thai chan thi dem lai tu 0
                    t.wv.reload();
                }
                return true;
            case M_REFRESH:
                if (t != null) t.wv.reload();
                return true;
            case M_CLOSE_TAB: closeTab(currentTab); return true;
            case M_SETTINGS: showSettings(); return true;
            case M_ABOUT: showAbout(); return true;
            case M_UPDATE: checkUpdate(); return true;
        }
        return false;
    }

    // ================= Chuyen tab =================
    private void showTabSwitcher() {
        final AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(R.string.tabs_title)
                .setPositiveButton(R.string.new_tab, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { newTab(null, true); goHome(); }
                })
                .setNegativeButton(R.string.close, null)
                .create();
        ListView lv = new ListView(this);
        // 1.0.2: the tab dang card bo goc — tat divider mac dinh cho gon.
        lv.setDivider(null);
        lv.setDividerHeight(0);
        final List<Tab> snapshot = new ArrayList<>(tabs);
        ArrayAdapter<Tab> ad = new ArrayAdapter<Tab>(this, R.layout.item_tab, snapshot) {
            @Override
            public View getView(final int pos, View convertView, ViewGroup parent) {
                View v = convertView;
                if (v == null) v = getLayoutInflater().inflate(R.layout.item_tab, parent, false);
                Tab tb = snapshot.get(pos);
                TextView title = v.findViewById(R.id.tab_title);
                TextView url = v.findViewById(R.id.tab_url);
                ImageView thumb = v.findViewById(R.id.tab_thumb);
                title.setText(tb.title == null || tb.title.isEmpty() ? tb.url : tb.title);
                url.setText(tb.url == null ? "" : tb.url);
                // Bug #16 (v1.0.0): truoc day chup thumbnail moi lan getView, ke ca
                // WebView chua attach (tab nen) -> anh trang, giat, ton RAM, khong
                // recycle. Gio chi chup khi WebView dang attach, cache theo tab.
                if (tb.thumb == null) tb.thumb = captureThumb(tb.wv);
                thumb.setImageBitmap(tb.thumb);
                v.findViewById(R.id.tab_close).setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View vv) {
                        int idx = tabs.indexOf(snapshot.get(pos));
                        if (idx >= 0) closeTab(idx);
                        dlg.dismiss();
                    }
                });
                return v;
            }
        };
        lv.setAdapter(ad);
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                int idx = tabs.indexOf(snapshot.get(pos));
                if (idx >= 0) switchTab(idx);
                dlg.dismiss();
            }
        });
        dlg.setView(lv);
        dlg.show();
    }

    private Bitmap captureThumb(WebView wv) {
        try {
            // WebView chua attach (tab nen) hoac chua co kich thuoc -> khong chup
            // (truoc day tra ve bitmap trang).
            if (wv == null || wv.getParent() == null || wv.getWidth() <= 0 || wv.getHeight() <= 0) return null;
            int w = wv.getWidth();
            int h = wv.getHeight();
            Bitmap full = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565);
            Canvas c = new Canvas(full);
            wv.draw(c);
            Bitmap scaled = Bitmap.createScaledBitmap(full, 96, 64, true);
            full.recycle();
            return scaled;
        } catch (Exception e) {
            return null;
        }
    }

    // ================= Dialog: dau trang / lich su =================
    private void showBookmarks() {
        // 1.0.3 (bug #117): tu an danh mo "Dau trang" se THAY duoc toan bo
        // dau trang o tab thuong (va xoa duoc qua bam giu / "Xoa het") — ro ri
        // nguoc tu thuong sang an danh. Chan han.
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_bookmarks, Toast.LENGTH_SHORT).show();
            return;
        }
        final List<Db.Row> rows = db.listBookmarks();
        showRowList(getString(R.string.menu_bookmarks), rows, R.string.no_bookmarks, true);
    }

    private void showHistory() {
        // 1.0.3 (bug #117): nhu dau trang — tu an danh mo "Lich su" se thay
        // toan bo lich su tab thuong, nut "Xoa het" con xoa sach lich su
        // thuong. Chan han.
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_history, Toast.LENGTH_SHORT).show();
            return;
        }
        final List<Db.Row> rows = db.listHistory();
        showRowList(getString(R.string.menu_history), rows, R.string.no_history, false);
    }

    private void showRowList(String title, final List<Db.Row> rows, int emptyRes, final boolean isBookmark) {
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle(title);
        if (rows.isEmpty()) {
            b.setMessage(emptyRes);
            if (!isBookmark) {
                b.setPositiveButton(R.string.close, null);
            } else {
                b.setPositiveButton(R.string.close, null);
            }
            b.show();
            return;
        }
        List<String> labels = new ArrayList<>();
        for (Db.Row r : rows) labels.add((r.title == null || r.title.isEmpty() ? r.url : r.title) + "\n" + r.url);
        ListView lv = new ListView(this);
        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
        final AlertDialog dlg = b.setView(lv)
                .setPositiveButton(R.string.close, null)
                .setNeutralButton(R.string.clear, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        if (isBookmark) {
                            for (Db.Row r : rows) db.delBookmark(r.url);
                            Toast.makeText(MainActivity.this, R.string.bookmark_removed, Toast.LENGTH_SHORT).show();
                        } else {
                            db.clearHistory();
                            Toast.makeText(MainActivity.this, R.string.history_cleared, Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .create();
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                navigate(rows.get(pos).url);
                dlg.dismiss();
            }
        });
        lv.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override public boolean onItemLongClick(AdapterView<?> p, View v, int pos, long id) {
                if (isBookmark) {
                    db.delBookmark(rows.get(pos).url);
                    Toast.makeText(MainActivity.this, R.string.bookmark_removed, Toast.LENGTH_SHORT).show();
                    dlg.dismiss();
                }
                return true;
            }
        });
        dlg.show();
    }

    private void toggleBookmark() {
        // 1.0.2 (bug #94/#95): an danh khong ghi dau trang (ro ri URL an danh
        // vao danh sach chung); chi them trang http(s).
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_bookmark, Toast.LENGTH_SHORT).show();
            return;
        }
        Tab t = cur();
        if (t == null || t.url == null || !t.url.startsWith("http")) return;
        if (db.isBookmarked(t.url)) {
            db.delBookmark(t.url);
            Toast.makeText(this, R.string.bookmark_removed, Toast.LENGTH_SHORT).show();
        } else {
            db.addBookmark(t.title, t.url);
            Toast.makeText(this, R.string.bookmark_added, Toast.LENGTH_SHORT).show();
        }
    }

    // ================= Dialog: co chu / tim / doc =================
    private void showTextSize() {
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(40, 30, 40, 10);
        final TextView tv = new TextView(this);
        tv.setText(getString(R.string.text_size_title, prefTextZoom()));
        final SeekBar sb = new SeekBar(this);
        sb.setMax(150);
        sb.setProgress(prefTextZoom() - 50);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int v = p + 50;
                tv.setText(getString(R.string.text_size_title, v));
                Tab t = cur();
                if (t != null) t.wv.getSettings().setTextZoom(v);
                prefs.edit().putInt("text_zoom", v).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        lay.addView(tv);
        lay.addView(sb);
        new AlertDialog.Builder(this).setTitle(R.string.menu_text_size).setView(lay)
                .setPositiveButton(R.string.ok, null).show();
    }

    private void showFind() {
        final Tab t = cur();
        if (t == null) return;
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.HORIZONTAL);
        lay.setPadding(30, 20, 30, 10);
        final EditText et = new EditText(this);
        et.setHint(R.string.find_hint);
        et.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button next = new Button(this);
        next.setText(R.string.find_next);
        Button prev = new Button(this);
        prev.setText(R.string.find_prev);
        lay.addView(et);
        lay.addView(next);
        lay.addView(prev);
        // Bug #15 (v1.0.0): nut "Tiep" goi findAllAsync lai tu dau thay vi findNext.
        final boolean[] searched = {false};
        // 1.0.2 (bug #98): doi query sau lan tim dau phai tim lai tu dau,
        // khong duoc findNext tren query cu.
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { searched[0] = false; }
        });
        t.wv.setFindListener(new WebView.FindListener() {
            @Override public void onFindResultReceived(int activeMatchOrdinal, int numberOfMatches, boolean isDoneCounting) {
                if (isDoneCounting && numberOfMatches == 0) {
                    Toast.makeText(MainActivity.this, R.string.no_match, Toast.LENGTH_SHORT).show();
                }
            }
        });
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String q = et.getText().toString();
                if (q.isEmpty()) return;
                if (!searched[0]) { t.wv.findAllAsync(q); searched[0] = true; }
                else t.wv.findNext(true);
            }
        });
        prev.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { t.wv.findNext(false); }
        });
        et.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                String q = et.getText().toString();
                if (!q.isEmpty()) { t.wv.findAllAsync(q); searched[0] = true; }
                return true;
            }
        });
        new AlertDialog.Builder(this).setTitle(R.string.menu_find).setView(lay)
                .setPositiveButton(R.string.close, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        t.wv.clearMatches();
                        t.wv.setFindListener(null);
                    }
                }).show();
    }

    private void showReader() {
        final Tab t = cur();
        if (t == null) return;
        t.wv.evaluateJavascript(
            "(function(){var a=document.querySelector('article');var t=a?a.innerText:document.body.innerText;return t||''})();",
            new ValueCallback<String>() {
                @Override public void onReceiveValue(String v) {
                    // Bug #31 (v1.0.0): evaluateJavascript tra chuoi JSON-escape; code cu
                    // chi xu ly \n \" \\ nen chu tieng Viet dang U+XXXX hien thua.
                    String text = unescapeJson(v);
                    if (text.trim().length() < 10) {
                        Toast.makeText(MainActivity.this, R.string.reader_unavailable, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    TextView tv = new TextView(MainActivity.this);
                    tv.setText(text);
                    tv.setPadding(30, 20, 30, 20);
                    tv.setTextSize(16);
                    ScrollView sv = new ScrollView(MainActivity.this);
                    sv.addView(tv);
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(t.title == null ? "" : t.title)
                            .setView(sv)
                            .setPositiveButton(R.string.close, null)
                            .show();
                }
            });
    }

    // Giai chuoi JSON-escape tu evaluateJavascript: U+XXXX, \n, \", \\, \/, \t, \r.
    private String unescapeJson(String v) {
        if (v == null || v.length() < 2) return "";
        String s = v.substring(1, v.length() - 1);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(i + 1);
                if (n == 'u' && i + 5 < s.length()) {
                    try { out.append((char) Integer.parseInt(s.substring(i + 2, i + 6), 16)); i += 5; continue; }
                    catch (Exception e) { out.append(c); continue; }
                }
                if (n == 'n') { out.append('\n'); i++; continue; }
                if (n == 't') { out.append('\t'); i++; continue; }
                if (n == 'r') { out.append('\r'); i++; continue; }
                out.append(n); i++; continue;
            }
            out.append(c);
        }
        return out.toString();
    }

    // ================= Dialog: QR / quet / cookie / thong tin =================
    private void showQr() {
        Tab t = cur();
        if (t == null || t.url == null) return;
        boolean[][] m = QRCode.encode(t.url);
        if (m == null) {
            Toast.makeText(this, R.string.qr_too_long, Toast.LENGTH_SHORT).show();
            return;
        }
        int size = m.length, scale = 12, border = 4;
        int px = (size + border * 2) * scale;
        Bitmap bmp = Bitmap.createBitmap(px, px, Bitmap.Config.RGB_565);
        Canvas c = new Canvas(bmp);
        c.drawColor(Color.WHITE);
        android.graphics.Paint p = new android.graphics.Paint();
        p.setColor(Color.BLACK);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (m[y][x]) c.drawRect((x + border) * scale, (y + border) * scale,
                        (x + border + 1) * scale, (y + border + 1) * scale, p);
            }
        }
        ImageView iv = new ImageView(this);
        iv.setImageBitmap(bmp);
        iv.setPadding(20, 20, 20, 20);
        new AlertDialog.Builder(this).setTitle(R.string.qr_title).setView(iv)
                .setPositiveButton(R.string.ok, null).show();
    }

    private void scanQr() {
        try {
            Intent i = new Intent("com.google.zxing.client.android.SCAN");
            i.putExtra("SCAN_MODE", "QR_CODE_MODE");
            startActivityForResult(i, REQ_SCAN_QR);
        } catch (Exception e) {
            Toast.makeText(this, R.string.scan_qr_none, Toast.LENGTH_SHORT).show();
        }
    }

    private void showCookies() {
        final Tab t = cur();
        if (t == null || t.url == null) return;
        // 1.0.2 (bug #106): chi them/sua cookie tren trang http(s) — setCookie
        // voi about:home that bai im lang.
        final boolean httpUrl = t.url.startsWith("http://") || t.url.startsWith("https://");
        String cookies = CookieManager.getInstance().getCookie(t.url);
        TextView tv = new TextView(this);
        tv.setPadding(30, 20, 30, 20);
        tv.setText(cookies == null || cookies.isEmpty() ? getString(R.string.no_cookies) : cookies);
        ScrollView sv = new ScrollView(this);
        sv.addView(tv);
        new AlertDialog.Builder(this).setTitle(R.string.cookies_title).setView(sv)
                .setPositiveButton(R.string.close, null)
                // Bug #46 (v1.0.0): ghi chu 1.0.0 noi "xem/sua/xoa cookie" nhung code chi
                // xem + xoa het, khong sua duoc. Them nut them/sua cookie.
                .setNeutralButton(R.string.cookie_add, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        if (!httpUrl) {
                            Toast.makeText(MainActivity.this, R.string.cookies_need_http, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        final EditText et = new EditText(MainActivity.this);
                        et.setHint("name=value");
                        new AlertDialog.Builder(MainActivity.this).setTitle(R.string.cookie_add).setView(et)
                                .setPositiveButton(R.string.save, new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dd, int ww) {
                                        String c = et.getText().toString().trim();
                                        if (!c.isEmpty()) {
                                            CookieManager.getInstance().setCookie(t.url, c);
                                            if (Build.VERSION.SDK_INT >= 21) CookieManager.getInstance().flush();
                                            Toast.makeText(MainActivity.this, R.string.saved, Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                })
                                .setNegativeButton(R.string.cancel, null).show();
                    }
                })
                .setNegativeButton(R.string.clear, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        CookieManager.getInstance().removeAllCookies(null);
                        Toast.makeText(MainActivity.this, R.string.cookies_cleared, Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    private void showPageInfo() {
        Tab t = cur();
        if (t == null) return;
        // 1.0.3: chi hien so quang cao da chan — bo dong so luat.
        String info = (t.title == null ? "" : t.title) + "\n\n" + (t.url == null ? "" : t.url)
                + "\n\n" + getString(R.string.blocked_count, t.blocked);
        new AlertDialog.Builder(this).setTitle(R.string.page_info).setMessage(info)
                .setPositiveButton(R.string.ok, null)
                .setNeutralButton(R.string.menu_copy_link, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { copyCleanLink(); }
                }).show();
    }

    private void showPasswords() {
        // 1.0.2 (bug #90): phien an danh khong duoc xem/xoa mat khau da luu.
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_passwords, Toast.LENGTH_SHORT).show();
            return;
        }
        List<String> hosts = vault.hosts();
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle(R.string.menu_passwords);
        if (hosts.isEmpty()) {
            b.setMessage(R.string.no_passwords).setPositiveButton(R.string.close, null).show();
            return;
        }
        final List<String> hs = new ArrayList<>(hosts);
        ListView lv = new ListView(this);
        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, hs));
        final AlertDialog dlg = b.setView(lv).setPositiveButton(R.string.close, null).create();
        lv.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override public boolean onItemLongClick(AdapterView<?> p, View v, int pos, long id) {
                vault.delete(hs.get(pos));
                dlg.dismiss();
                return true;
            }
        });
        dlg.show();
    }

    // 1.0.2 (bug #81/#82): man userscript co them: cham de bat/tat tung script
    // (luu theo ten file), nhan giu de xoa file, nut "Nhap userscript" mo SAF
    // de chon file .user.js o bat ky dau (thu muc Userscripts trong Android/data
    // bi scoped storage an, nguoi dung khong tim thay de chep file vao).
    // 1.0.3 (bug #122): quan ly userscript tu an danh se sua thu muc script
    // DUNG CHUNG voi tab thuong (nhap/xoa file anh huong tab thuong) — chan.
    private void showUserscripts() {
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_userscript, Toast.LENGTH_SHORT).show();
            return;
        }
        loadScripts();
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle(R.string.menu_userscripts);
        if (scripts.isEmpty()) {
            b.setMessage(R.string.userscript_none)
                    .setPositiveButton(R.string.userscript_import, new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int w) { importUserscript(); }
                    })
                    .setNegativeButton(R.string.close, null).show();
            return;
        }
        List<String> names = new ArrayList<>();
        for (Userscript.Script s : scripts) {
            names.add((s.enabled ? "[Bật] " : "[Tắt] ") + s.name + "  (" + s.fileName + ")");
        }
        ListView lv = new ListView(this);
        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        final AlertDialog dlg = b.setView(lv)
                .setPositiveButton(R.string.userscript_import, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { importUserscript(); }
                })
                .setNegativeButton(R.string.close, null)
                .create();
        // 1.0.3: cham vao script mo bang chon — "Chay ngay" (chay luon trong
        // trang hien tai), "Bat/Tat", "Xoa". Truoc day cham la bat/tat ngay,
        // khong co cach nao chay script da luu trong trang dang mo.
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                final Userscript.Script s = scripts.get(pos);
                String toggle = s.enabled ? "Tắt script" : "Bật script";
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(s.name)
                        .setItems(new String[]{getString(R.string.userscript_run_now), toggle,
                                getString(R.string.delete)}, new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int which) {
                                if (which == 0) {
                                    runScriptNow(s, false);
                                } else if (which == 1) {
                                    s.enabled = !s.enabled;
                                    prefs.edit().putBoolean("us_enabled_" + s.fileName, s.enabled).apply();
                                    dlg.dismiss();
                                    showUserscripts();
                                    Toast.makeText(MainActivity.this, s.enabled ? R.string.userscript_on : R.string.userscript_off, Toast.LENGTH_SHORT).show();
                                } else {
                                    deleteScript(s, dlg);
                                }
                            }
                        }).show();
            }
        });
        lv.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override public boolean onItemLongClick(AdapterView<?> p, View v, int pos, long id) {
                deleteScript(scripts.get(pos), dlg);
                return true;
            }
        });
        dlg.show();
    }

    // 1.0.3: xoa script (dung chung cho bam giu va bang chon) — tach ra de
    // khoi lap lai code xoa file + pref + nap lai danh sach.
    private void deleteScript(final Userscript.Script s, final AlertDialog parentDlg) {
        new AlertDialog.Builder(MainActivity.this)
                .setMessage(getString(R.string.userscript_delete_q, s.fileName))
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        try {
                            java.io.File dir = new java.io.File(getExternalFilesDir(null), "Userscripts");
                            new java.io.File(dir, s.fileName).delete();
                        } catch (Exception ignored) {}
                        prefs.edit().remove("us_enabled_" + s.fileName).apply();
                        loadScripts();
                        if (parentDlg != null) parentDlg.dismiss();
                        showUserscripts();
                    }
                })
                .setNegativeButton(R.string.cancel, null).show();
    }

    // 1.0.3: chay 1 script NGAY trong trang hien tai (khong doi lan tai trang
    // sau). Dung sau khi nhap script (fromImport=true) va nut "Chay ngay"
    // trong man quan ly. Ton trong @match/@exclude voi URL hien tai va quy
    // tac khong chay trong an danh; neu URL khong khop thi bao ro thay vi
    // chay lang le sai trang.
    private void runScriptNow(Userscript.Script s, boolean fromImport) {
        if (s == null) return;
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_userscript, Toast.LENGTH_SHORT).show();
            return;
        }
        Tab t = cur();
        if (t == null || t.wv == null || t.url == null
                || (!t.url.startsWith("http://") && !t.url.startsWith("https://"))) {
            Toast.makeText(this, R.string.userscript_no_page, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!s.enabled) {
            Toast.makeText(this, R.string.userscript_disabled, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Userscript.matches(s, t.url)) {
            if (fromImport) {
                Toast.makeText(this, getString(R.string.userscript_imported_nomatch, s.fileName), Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, R.string.userscript_no_match, Toast.LENGTH_LONG).show();
            }
            return;
        }
        try {
            t.wv.evaluateJavascript(s.code, null);
            if (fromImport) {
                Toast.makeText(this, getString(R.string.userscript_imported_run, s.fileName), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, getString(R.string.userscript_ran, s.name), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception ignored) {}
    }

    private void importUserscript() {
        // SAF: nguoi dung chon file .user.js o bat ky dau, app copy ve thu muc
        // Userscripts cua minh (khong can quyen doc bo nho).
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_IMPORT_SCRIPT);
        } catch (Exception e) {
            Toast.makeText(this, R.string.userscript_import_fail, Toast.LENGTH_SHORT).show();
        }
    }

    private void importScriptFromUri(Uri uri) {
        try {
            String name = "script.user.js";
            android.database.Cursor c = getContentResolver().query(uri, null, null, null, null);
            if (c != null) {
                int idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                if (c.moveToFirst() && idx >= 0) {
                    String n = c.getString(idx);
                    if (n != null && !n.isEmpty()) name = n;
                }
                c.close();
            }
            if (!name.endsWith(".user.js")) name = name + ".user.js";
            java.io.File dir = new java.io.File(getExternalFilesDir(null), "Userscripts");
            if (!dir.exists()) dir.mkdirs();
            java.io.InputStream in = getContentResolver().openInputStream(uri);
            java.io.FileOutputStream out = new java.io.FileOutputStream(new java.io.File(dir, name));
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.close();
            in.close();
            loadScripts();
            // 1.0.3: nhap xong chay NGAY trong trang hien tai neu khop @match
            // (runScriptNow tu bao ro khi khong khop); van luu script de chay
            // o cac lan tai trang sau nhu cu.
            Userscript.Script imported = null;
            for (Userscript.Script sc : scripts) {
                if (name.equals(sc.fileName)) { imported = sc; break; }
            }
            if (imported != null) runScriptNow(imported, true);
            else Toast.makeText(this, getString(R.string.userscript_imported, name), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.userscript_import_fail, Toast.LENGTH_SHORT).show();
        }
    }

    // ================= Dialog: cai dat / gioi thieu =================
    private void showSettings() {
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(40, 20, 40, 20);
        sv.addView(lay);

        addSettingButton(lay, getString(R.string.search_engine) + ": " + Util.ENGINES[prefEngine()],
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle(R.string.search_engine)
                                .setSingleChoiceItems(Util.ENGINES, prefEngine(), new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface d, int which) {
                                        prefs.edit().putInt("engine", which).apply();
                                        d.dismiss();
                                        // Bug #56 (v1.0.0): truoc day mo dialog cai dat moi ma khong
                                        // dong dialog cu -> 2 dialog chong nhau.
                                        if (settingsDialog != null) settingsDialog.dismiss();
                                        showSettings();
                                    }
                                }).show();
                    }
                });
        final String[] themes = {getString(R.string.theme_system), getString(R.string.theme_light),
                getString(R.string.theme_dark), getString(R.string.theme_amoled)};
        addSettingButton(lay, getString(R.string.theme) + ": " + themes[prefs.getInt("theme", 0)],
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle(R.string.theme)
                                .setSingleChoiceItems(themes, prefs.getInt("theme", 0), new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface d, int which) {
                                        prefs.edit().putInt("theme", which).apply();
                                        d.dismiss();
                                        applyThemeChange();
                                    }
                                }).show();
                    }
                });
        final String[] accents = {"Vàng Gold", "Xanh Sapphire", "Ngọc Lục Bảo", "Đỏ Rượu Vang", "Tím Hoàng Gia", "Bạc Bạch Kim"};
        addSettingButton(lay, getString(R.string.accent) + ": " + accents[prefs.getInt("accent", 0)],
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle(R.string.accent)
                                .setSingleChoiceItems(accents, prefs.getInt("accent", 0), new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface d, int which) {
                                        prefs.edit().putInt("accent", which).apply();
                                        d.dismiss();
                                        applyThemeChange();
                                    }
                                }).show();
                    }
                });
        addSettingButton(lay, getString(R.string.homepage) + ": " + (prefHome().isEmpty() ? "Google" : prefHome()),
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        final EditText et = new EditText(MainActivity.this);
                        et.setText(prefHome());
                        et.setHint("https://...");
                        new AlertDialog.Builder(MainActivity.this).setTitle(R.string.homepage).setView(et)
                                .setPositiveButton(R.string.save, new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface d, int w) {
                                        prefs.edit().putString("homepage", et.getText().toString().trim()).apply();
                                    }
                                })
                                .setNegativeButton(R.string.cancel, null).show();
                    }
                });

        addSettingCheck(lay, R.string.javascript, "javascript", prefJs(), new Runnable() {
            @Override public void run() {
                Tab t = cur();
                if (t != null) t.wv.getSettings().setJavaScriptEnabled(prefJs());
            }
        });
        addSettingCheck(lay, R.string.block_popup, "block_popup", prefBlockPopup(), null);
        addSettingCheck(lay, R.string.bg_audio, "bg_audio", prefBgAudio(), null);
        addSettingCheck(lay, R.string.pull_refresh, "pull_refresh", prefPullRefresh(), new Runnable() {
            @Override public void run() { pullRefresh.setRefreshEnabled(prefPullRefresh()); }
        });
        addSettingCheck(lay, R.string.menu_adblock, "adblock", prefAdblock(), null);

        // Muc nha phat trien
        TextView devTitle = new TextView(this);
        devTitle.setText("\n" + getString(R.string.developer));
        devTitle.setTextSize(16);
        lay.addView(devTitle);
        TextView dev = new TextView(this);
        dev.setText(getString(R.string.developer_name) + "\n" + getString(R.string.developer_telegram));
        dev.setPadding(0, 8, 0, 8);
        lay.addView(dev);
        addSettingButton(lay, getString(R.string.open_telegram), new View.OnClickListener() {
            @Override public void onClick(View v) { openTelegram(); }
        });

        settingsDialog = new AlertDialog.Builder(this).setTitle(R.string.menu_settings).setView(sv)
                .setPositiveButton(R.string.close, null).create();
        settingsDialog.show();
    }

    private void addSettingButton(LinearLayout lay, String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(l);
        lay.addView(b);
    }

    private void addSettingCheck(LinearLayout lay, int labelRes, final String key, boolean checked, final Runnable after) {
        final CheckBox cb = new CheckBox(this);
        cb.setText(labelRes);
        cb.setChecked(checked);
        cb.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putBoolean(key, cb.isChecked()).apply();
                if (after != null) after.run();
            }
        });
        lay.addView(cb);
    }

    // 1.0.3 (bug #125): doi theme/accent trong an danh ma recreate() thi mat
    // het tab an danh (onSaveInstanceState co tinh khong luu URL an danh,
    // bug #89). Trong an danh: ap dung ngay nhung gi ap duoc truc tiep (mau
    // thanh cong cu, status bar, o dia chi, thanh tien trinh) ma khong
    // recreate; theme day du ap khi mo phien an danh moi. Tab thuong van
    // recreate binh thuong (tab duoc khoi phuc tu saved state, bug #74).
    private void applyThemeChange() {
        if (isIncognito()) {
            applyBarColors(barColor());
            if (Build.VERSION.SDK_INT >= 21) {
                progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(accentColor()));
            }
            applyAddressBarBg(addressBar.hasFocus());
        } else {
            recreate();
        }
    }

    private void openTelegram() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/longbusa")));
        } catch (Exception e) {
            Toast.makeText(this, R.string.open_telegram, Toast.LENGTH_SHORT).show();
        }
    }

    private void showAbout() {
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(40, 20, 40, 10);
        TextView tv = new TextView(this);
        tv.setText(getString(R.string.about_text));
        lay.addView(tv);
        Button tg = new Button(this);
        tg.setText(R.string.open_telegram);
        tg.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openTelegram(); }
        });
        lay.addView(tg);
        new AlertDialog.Builder(this).setTitle(R.string.menu_about).setView(lay)
                .setPositiveButton(R.string.close, null).show();
    }

    // ================= Luu offline / chup man hinh / in / PiP =================
    private void saveOffline() {
        // 1.0.3 (bug #120): luu .mht trong an danh ghi noi dung trang an danh
        // xuong bo nho ngoai — ton tai sau khi thoat an danh. Chan han.
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_offline, Toast.LENGTH_SHORT).show();
            return;
        }
        Tab t = cur();
        if (t == null) return;
        try {
            String name = "Nova-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".mht";
            final String path = new java.io.File(getExternalFilesDir(null), name).getAbsolutePath();
            // Bug #26 (v1.0.0): saveWebArchive chay bat dong bo, code cu toast "da luu"
            // ngay ca khi luu that bai. Dung ban co callback (API 21+).
            t.wv.saveWebArchive(path, false, new ValueCallback<String>() {
                @Override public void onReceiveValue(String v) {
                    Toast.makeText(MainActivity.this,
                            v != null ? getString(R.string.offline_saved) + ": " + path : getString(R.string.error_load),
                            Toast.LENGTH_LONG).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_SHORT).show();
        }
    }

    private void takeScreenshot() {
        // 1.0.3 (bug #121): chup man hinh trong app dung wv.draw() — VONG QUA
        // FLAG_SECURE (chi chan chup man hinh he thong) va luu anh trang an
        // danh vao Pictures/Nova vinh vien. Chan han.
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_screenshot, Toast.LENGTH_SHORT).show();
            return;
        }
        Tab t = cur();
        if (t == null) return;
        try {
            int w = t.wv.getWidth(), h = t.wv.getHeight();
            if (w <= 0 || h <= 0) return;
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565);
            Canvas c = new Canvas(bmp);
            t.wv.draw(c);
            String title = "Nova-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
            String url = null;
            // Bug #27 (v1.0.0): insertImage da deprecated tu API 29, tren Android 10+
            // dung MediaStore API voi RELATIVE_PATH.
            if (Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues cv = new android.content.ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, title + ".jpg");
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Nova");
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    java.io.OutputStream os = getContentResolver().openOutputStream(uri);
                    bmp.compress(Bitmap.CompressFormat.JPEG, 90, os);
                    if (os != null) os.close();
                    url = uri.toString();
                }
            } else {
                url = MediaStore.Images.Media.insertImage(getContentResolver(), bmp, title, "Nova Browser");
            }
            bmp.recycle();
            Toast.makeText(this, url != null ? R.string.screenshot_saved : R.string.error_load, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_SHORT).show();
        }
    }

    private void printPage() {
        Tab t = cur();
        if (t == null) return;
        try {
            PrintManager pm = (PrintManager) getSystemService(PRINT_SERVICE);
            String job = (t.title == null || t.title.isEmpty()) ? "Nova" : t.title;
            pm.print(job, t.wv.createPrintDocumentAdapter(job), null);
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_SHORT).show();
        }
    }

    private void enterPip() {
        if (Build.VERSION.SDK_INT < 26) {
            Toast.makeText(this, "PiP can Android 8.0+", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            // 1.0.2 (bug #104): ti le PiP theo kich thuoc WebView hien tai thay vi
            // cung 16:9 — video doc khong bi cat/be (kep trong gioi han PiP).
            float r = 16f / 9f;
            Tab t = cur();
            if (t != null && t.wv.getWidth() > 0 && t.wv.getHeight() > 0) {
                r = (float) t.wv.getWidth() / (float) t.wv.getHeight();
                if (r < 0.42f) r = 0.42f;
                if (r > 2.39f) r = 2.39f;
            }
            Rational ratio = new Rational(Math.round(r * 100), 100);
            PictureInPictureParams params = new PictureInPictureParams.Builder()
                    .setAspectRatio(ratio).build();
            // Bug #8: truoc day khong kiem tra ket qua tra ve — PiP that bai im lang.
            boolean ok = enterPictureInPictureMode(params);
            if (!ok) Toast.makeText(this, R.string.pip_fail, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_SHORT).show();
        }
    }

    // Bug #53 (v1.0.0): vao PiP ma thanh cong cu van hien trong cua so PiP nho.
    // An thanh cong cu khi vao PiP, hien lai khi ra.
    @Override
    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode, Configuration newConfig) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig);
        int vis = isInPictureInPictureMode ? View.GONE : View.VISIBLE;
        toolbarTop.setVisibility(vis);
        toolbarBottom.setVisibility(vis);
        if (isInPictureInPictureMode) progressBar.setVisibility(View.GONE);
    }

    // ================= OTA =================
    // 1.0.3: viet lai luong cap nhat theo dung yeu cau VXNQR — truoc day chi
    // kiem tra roi bao "Co ban moi" (khong tai, khong cai), lai so sanh bang
    // equals chuoi tag nen "1.0.10" < "1.0.3" theo thu tu chuoi. Gio: lay
    // release moi nhat cua dung repo LongBuSa/NovaBrowser, so sanh version
    // theo tung so, neu co ban moi thi tai file APK asset bang DownloadManager
    // roi mo trinh cai dat Android (ACTION_INSTALL_PACKAGE, can quyen
    // REQUEST_INSTALL_PACKAGES + nguoi dung bat "cai app khong ro nguon").
    private void checkUpdate() {
        // 1.0.3: an danh khong kiem tra cap nhat (tai APK ve may la luu file
        // vinh vien, khong hop voi phien an danh).
        if (isIncognito()) {
            Toast.makeText(this, R.string.incognito_no_update, Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(new Runnable() {
            @Override public void run() {
                String tag = null;
                String apkName = null;
                String apkUrl = null;
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(UPDATE_URL).openConnection();
                    c.setConnectTimeout(6000);
                    c.setReadTimeout(6000);
                    c.setRequestProperty("Accept", "application/vnd.github+json");
                    InputStream in = c.getInputStream();
                    StringBuilder sb = new StringBuilder();
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) sb.append(new String(buf, 0, n, "UTF-8"));
                    in.close();
                    String body = sb.toString();
                    tag = jsonStringValue(body, "\"tag_name\"");
                    String[] asset = findApkAsset(body);
                    if (asset != null) { apkName = asset[0]; apkUrl = asset[1]; }
                } catch (Exception ignored) {}
                final String found = tag;
                final String fName = apkName;
                final String fUrl = apkUrl;
                ui.post(new Runnable() {
                    @Override public void run() {
                        if (found == null) {
                            Toast.makeText(MainActivity.this, R.string.update_fail, Toast.LENGTH_SHORT).show();
                        } else if (!isNewerVersion(stripV(found), VERSION)) {
                            Toast.makeText(MainActivity.this, R.string.update_none, Toast.LENGTH_SHORT).show();
                        } else if (fUrl == null) {
                            // Co ban moi nhung release khong kem file APK.
                            new AlertDialog.Builder(MainActivity.this)
                                    .setMessage(getString(R.string.update_found, found))
                                    .setPositiveButton(R.string.ok, null).show();
                        } else {
                            new AlertDialog.Builder(MainActivity.this)
                                    .setMessage(getString(R.string.update_found, found))
                                    .setPositiveButton(R.string.update_download, new DialogInterface.OnClickListener() {
                                        @Override public void onClick(DialogInterface d, int w) {
                                            startOtaDownload(fUrl, fName);
                                        }
                                    })
                                    .setNegativeButton(R.string.cancel, null).show();
                        }
                    }
                });
            }
        }).start();
    }

    // Tai file APK cua release moi nhat bang DownloadManager, tai xong mo
    // trinh cai dat Android. Dung content URI cua DownloadManager
    // (getUriForDownloadedFile) + FLAG_GRANT_READ_URI_PERMISSION nen khong
    // can FileProvider hay thu vien ngoai.
    private void startOtaDownload(String apkUrl, String apkName) {
        try {
            if (otaReceiver != null) {
                try { unregisterReceiver(otaReceiver); } catch (Exception ignored) {}
                otaReceiver = null;
            }
            if (apkName == null || apkName.isEmpty()) apkName = "NovaBrowser-update.apk";
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(apkUrl));
            req.setTitle(apkName);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, apkName);
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setMimeType("application/vnd.android.package-archive");
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            otaDownloadId = dm.enqueue(req);
            otaReceiver = new BroadcastReceiver() {
                @Override public void onReceive(Context ctx, Intent intent) {
                    long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                    if (id != otaDownloadId) return;
                    try { unregisterReceiver(otaReceiver); } catch (Exception ignored) {}
                    otaReceiver = null;
                    try {
                        DownloadManager dm2 = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                        Uri uri = dm2.getUriForDownloadedFile(id);
                        if (uri == null) {
                            Toast.makeText(MainActivity.this, R.string.update_download_fail, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Intent install = new Intent(Intent.ACTION_INSTALL_PACKAGE);
                        install.setDataAndType(uri, "application/vnd.android.package-archive");
                        install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(install);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, R.string.update_download_fail, Toast.LENGTH_SHORT).show();
                    }
                }
            };
            registerReceiver(otaReceiver, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE));
            Toast.makeText(this, R.string.update_downloading, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.update_download_fail, Toast.LENGTH_SHORT).show();
        }
    }

    // Trich gia tri chuoi cua 1 key JSON dang "key":"value" (khong dung
    // thu vien JSON — app 0 dependency).
    private static String jsonStringValue(String body, String key) {
        if (body == null) return null;
        int i = body.indexOf(key);
        if (i < 0) return null;
        int q1 = body.indexOf('"', i + key.length());
        if (q1 < 0) return null;
        int q2 = body.indexOf('"', q1 + 1);
        if (q2 <= q1) return null;
        return body.substring(q1 + 1, q2);
    }

    // Tim asset .apk dau tien trong mang assets cua release: tra {ten file,
    // browser_download_url} hoac null. Release cua Nova chi co 1 file APK.
    private static String[] findApkAsset(String body) {
        if (body == null) return null;
        int idx = 0;
        while (true) {
            int ni = body.indexOf("\"name\"", idx);
            if (ni < 0) return null;
            int q1 = body.indexOf('"', ni + 6);
            if (q1 < 0) return null;
            int q2 = body.indexOf('"', q1 + 1);
            if (q2 <= q1) return null;
            String name = body.substring(q1 + 1, q2);
            if (name.endsWith(".apk")) {
                int ui = body.indexOf("\"browser_download_url\"", q2);
                if (ui < 0) return null;
                String url = jsonStringValue(body.substring(ui), "\"browser_download_url\"");
                if (url == null) return null;
                return new String[]{name, url};
            }
            idx = q2 + 1;
        }
    }

    // So sanh version theo tung so ("1.0.10" > "1.0.3", "1.0.3" == "1.0.3").
    private static boolean isNewerVersion(String found, String current) {
        String[] f = found == null ? new String[0] : found.split("\\.");
        String[] c = current == null ? new String[0] : current.split("\\.");
        int n = Math.max(f.length, c.length);
        for (int i = 0; i < n; i++) {
            int fv = i < f.length ? numPart(f[i]) : 0;
            int cv = i < c.length ? numPart(c[i]) : 0;
            if (fv != cv) return fv > cv;
        }
        return false;
    }

    private static int numPart(String s) {
        int v = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch < '0' || ch > '9') break;
            v = v * 10 + (ch - '0');
        }
        return v;
    }

    // Bug #25 (v1.0.0): replace("v","") xoa MOI chu 'v' trong tag. Chi bo prefix "v".
    private static String stripV(String tag) {
        return tag != null && tag.startsWith("v") ? tag.substring(1) : tag;
    }

    // ================= Lifecycle =================
    // 1.0.2: chuyen List<Boolean> thanh boolean[] cho Bundle.
    private static boolean[] toBoolArray(List<Boolean> in) {
        boolean[] out = new boolean[in.size()];
        for (int i = 0; i < in.size(); i++) out[i] = in.get(i);
        return out;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        // Bug #74: luu URL cac tab de khoi phuc khi recreate (doi theme/accent)
        // hoac he thong kill app.
        super.onSaveInstanceState(outState);
        // 1.0.2 (bug #89): an danh KHONG luu URL tab — tranh ro ri lich su
        // duyet an danh qua saved state cua he thong.
        if (isIncognito()) {
            outState.putStringArrayList("tab_urls", new ArrayList<String>());
            outState.putInt("current_tab", 0);
            return;
        }
        ArrayList<String> urls = new ArrayList<>();
        ArrayList<Boolean> desktops = new ArrayList<>(); // 1.0.2 (bug #101)
        for (Tab t : tabs) {
            urls.add(t.url == null ? "" : t.url);
            desktops.add(t.desktop);
        }
        outState.putStringArrayList("tab_urls", urls);
        outState.putBooleanArray("tab_desktop", toBoolArray(desktops));
        outState.putInt("current_tab", currentTab);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Tab t = cur();
        if (t != null && !prefBgAudio()) t.wv.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Tab t = cur();
        if (t != null) t.wv.onResume();
        // 1.0.2 (bug #86): file .user.js moi them/xoa khi app dang chay (qua SAF
        // import hoac file manager) duoc nap lai khi quay lai app.
        try {
            java.io.File dir = new java.io.File(getExternalFilesDir(null), "Userscripts");
            long m = dir.exists() ? dir.lastModified() : -1;
            if (m != scriptsDirMtime) {
                loadScripts();
            }
        } catch (Exception ignored) {}
    }

    @Override
    protected void onDestroy() {
        // 1.0.3 (bug #123): truoc khi huy WebView, xoa cache + du lieu form
        // cua tung tab TRONG phien an danh — cache tren dia (anh/CSS/JS cua
        // trang an danh) va du lieu form neu khong xoa se nam lai trong thu
        // muc du lieu WebView sau khi thoat.
        for (Tab t : tabs) {
            if (isIncognito() && t.wv != null) {
                try { t.wv.clearCache(true); } catch (Exception ignored) {}
                try { t.wv.clearFormData(); } catch (Exception ignored) {}
            }
            try { t.wv.destroy(); } catch (Exception ignored) {}
        }
        // 1.0.2 (bug #92): thoat phien an danh thi xoa sach cookie / bo nho web /
        // cache cua process an danh (da tach thu muc du lieu bang
        // setDataDirectorySuffix, day la lop don dep them).
        // 1.0.3: them removeSessionCookies (cookie phien khong bi removeAllCookies
        // dong bo xoa ngay) — ca 2 deu bat dong bo, flush sau cung de day xuong dia.
        if (isIncognito()) {
            try { CookieManager.getInstance().removeAllCookies(null); } catch (Exception ignored) {}
            try { CookieManager.getInstance().removeSessionCookies(null); } catch (Exception ignored) {}
            try { CookieManager.getInstance().flush(); } catch (Exception ignored) {}
            try { android.webkit.WebStorage.getInstance().deleteAllData(); } catch (Exception ignored) {}
        }
        if (otaReceiver != null) {
            try { unregisterReceiver(otaReceiver); } catch (Exception ignored) {}
            otaReceiver = null;
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        // Bug #13 (v1.0.0): bam Back khi dropdown goi y dang mo thi WebView goBack
        // thay vi dong dropdown. Dong dropdown truoc.
        if (suggestList.getVisibility() == View.VISIBLE) {
            suggestList.setVisibility(View.GONE);
            return;
        }
        Tab t = cur();
        if (t != null && t.wv.canGoBack()) {
            t.wv.goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && Intent.ACTION_VIEW.equals(intent.getAction()) && intent.getData() != null) {
            // Bug #20 (v1.0.0): truoc day mo link ngoai vao tab hien tai, mat trang
            // dang xem. Gio mo tab moi.
            newTab(intent.getData().toString(), true);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_IMPORT_SCRIPT && resultCode == RESULT_OK && data != null && data.getData() != null) {
            importScriptFromUri(data.getData());
            return;
        }
        if (requestCode == REQ_SCAN_QR && resultCode == RESULT_OK && data != null) {
            String res = data.getStringExtra("SCAN_RESULT");
            if (res != null && !res.isEmpty()) {
                String url = Util.normalizeUrl(res);
                if (url != null) navigate(url);
                else Toast.makeText(this, getString(R.string.scan_qr_result) + ": " + res, Toast.LENGTH_LONG).show();
            }
        }
    }
}
