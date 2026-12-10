package vn.vxnqr.nova;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Tien ich URL, cong cu tim kiem, don link sach. Khong phu thuoc thu vien ngoai. */
public final class Util {
    private Util() {}

    public static final String[] ENGINES = {"Google", "DuckDuckGo", "Bing", "Coc Coc"};
    public static final String[] ENGINE_URLS = {
        "https://www.google.com/search?q=",
        "https://duckduckgo.com/?q=",
        "https://www.bing.com/search?q=",
        "https://coccoc.com/search?q="
    };

    private static final Set<String> TRACKING = new HashSet<>(Arrays.asList(
        "utm_source","utm_medium","utm_campaign","utm_term","utm_content","utm_id",
        "fbclid","fb_action_ids","fb_action_types","fb_source","fbclid",
        "gclid","gclsrc","dclid","wbraid","gbraid","msclkid","mc_cid","mc_eid",
        "yclid","_ga","_gac","igshid","si","spm","scm","vero_id","vero_conv",
        "ref","referrer","ref_src","ref_url","__twitter_impression","srsltid"
    ));

    public static String encode(String s) {
        try { return URLEncoder.encode(s, "UTF-8"); } catch (UnsupportedEncodingException e) { return s; }
    }

    public static String decode(String s) {
        try { return URLDecoder.decode(s, "UTF-8"); } catch (Exception e) { return s; }
    }

    /** Chuan hoa input cua thanh dia chi: URL thi giu, khong phai URL thi tra null de goi tim kiem. */
    public static String normalizeUrl(String input) {
        if (input == null) return null;
        String s = input.trim();
        if (s.isEmpty()) return null;
        if (s.startsWith("http://") || s.startsWith("https://") || s.startsWith("view-source:")
                || s.startsWith("file://") || s.startsWith("data:") || s.startsWith("about:")) {
            return s;
        }
        if (s.contains(" ") || !s.contains(".")) return null;
        if (s.matches("^[A-Za-z0-9.-]+\\.[A-Za-z]{2,}(:[0-9]+)?(/.*)?$")) {
            return "https://" + s;
        }
        return null;
    }

    public static String searchUrl(String query, int engine) {
        if (engine < 0 || engine >= ENGINE_URLS.length) engine = 0;
        return ENGINE_URLS[engine] + encode(query);
    }

    /** Xoa tham so theo doi khoi URL (utm_*, fbclid, gclid, ...). */
    public static String cleanUrl(String url) {
        if (url == null) return null;
        try {
            int q = url.indexOf('?');
            if (q < 0) return url;
            String base = url.substring(0, q);
            String query = url.substring(q + 1);
            int hash = query.indexOf('#');
            String frag = "";
            if (hash >= 0) { frag = query.substring(hash); query = query.substring(0, hash); }
            StringBuilder out = new StringBuilder();
            for (String pair : query.split("&")) {
                if (pair.isEmpty()) continue;
                String key = pair.split("=", 2)[0].toLowerCase(Locale.US);
                if (TRACKING.contains(key)) continue;
                if (out.length() > 0) out.append('&');
                out.append(pair);
            }
            return out.length() == 0 ? base + frag : base + "?" + out + frag;
        } catch (Exception e) {
            return url;
        }
    }

    public static String hostOf(String url) {
        if (url == null) return "";
        try {
            int s = url.indexOf("://");
            String rest = s >= 0 ? url.substring(s + 3) : url;
            int end = rest.indexOf('/');
            if (end >= 0) rest = rest.substring(0, end);
            int port = rest.indexOf(':');
            if (port >= 0) rest = rest.substring(0, port);
            return rest.toLowerCase(Locale.US);
        } catch (Exception e) {
            return "";
        }
    }

    public static boolean isMediaUrl(String url) {
        if (url == null) return false;
        String u = url.toLowerCase(Locale.US).split("\\?")[0].split("#")[0];
        return u.endsWith(".mp4") || u.endsWith(".m3u8") || u.endsWith(".mp3")
                || u.endsWith(".webm") || u.endsWith(".m4a") || u.endsWith(".mov")
                || u.endsWith(".mkv") || u.endsWith(".aac") || u.endsWith(".flac");
    }

    public static String fileNameOf(String url) {
        try {
            String u = url.split("\\?")[0].split("#")[0];
            int s = u.lastIndexOf('/');
            String name = s >= 0 ? u.substring(s + 1) : u;
            return name.isEmpty() ? "download" : name;
        } catch (Exception e) {
            return "download";
        }
    }
}
