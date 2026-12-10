package vn.vxnqr.nova;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

/**
 * Keo xuong lam moi trang, tu viet (khong dung SwipeRefreshLayout).
 * Chi kich hoat khi WebView dang o dinh trang (scrollY == 0) va keo xuong du xa.
 */
public class PullRefreshLayout extends FrameLayout {
    private ProgressBar spinner;
    private float startY = -1;
    private boolean dragging = false;
    private boolean enabled = true;
    private OnRefreshListener listener;
    private WebView webView;

    public interface OnRefreshListener {
        void onRefresh();
    }

    public PullRefreshLayout(Context ctx) {
        super(ctx);
        init(ctx);
    }

    public PullRefreshLayout(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
        init(ctx);
    }

    private void init(Context ctx) {
        spinner = new ProgressBar(ctx, null, android.R.attr.progressBarStyleSmall);
        spinner.setVisibility(GONE);
        LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        lp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        lp.topMargin = 24;
        addView(spinner, lp);
    }

    public void setOnRefreshListener(OnRefreshListener l) {
        listener = l;
    }

    public void setRefreshEnabled(boolean e) {
        enabled = e;
    }

    public void setRefreshing(boolean r) {
        spinner.setVisibility(r ? VISIBLE : GONE);
    }

    public void setWebView(WebView wv) {
        webView = wv;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (!enabled || webView == null) return super.onInterceptTouchEvent(ev);
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                startY = ev.getY();
                dragging = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (startY >= 0 && webView.getScrollY() == 0 && ev.getY() - startY > 120) {
                    dragging = true;
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                startY = -1;
                dragging = false;
                break;
        }
        return super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (dragging && ev.getActionMasked() == MotionEvent.ACTION_UP) {
            dragging = false;
            startY = -1;
            if (listener != null) {
                setRefreshing(true);
                listener.onRefresh();
            }
            return true;
        }
        // Bug #17 (v1.0.0): khi nguoi dung keo xuong qua 120px roi keo len lai,
        // touch stream da bi cuop khoi WebView, trang co the ket. Huy dragging
        // va tra touch ve cho WebView khi keo nguoc len qua diem bat dau.
        if (dragging && ev.getActionMasked() == MotionEvent.ACTION_MOVE) {
            if (startY >= 0 && ev.getY() < startY) {
                dragging = false;
                startY = -1;
                return false;
            }
        }
        return super.onTouchEvent(ev);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        // Giu spinner o tren cung, cac view con khac full size
        for (int i = 0; i < getChildCount(); i++) {
            View ch = getChildAt(i);
            if (ch == spinner) {
                int w = ch.getMeasuredWidth(), h = ch.getMeasuredHeight();
                ch.layout((r - l - w) / 2, 24, (r - l + w) / 2, 24 + h);
            } else {
                ch.layout(0, 0, r - l, b - t);
            }
        }
    }
}
