package vn.vxnqr.nova;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Userscript .user.js: doc metadata @match/@include/@exclude/@run-at, chay document-start/end.
 * Nha phat trien: LongBuSa — Telegram: @longbusa
 */
public final class Userscript {
    private Userscript() {}

    public static class Script {
        public String name = "";
        public String fileName = "";
        public String runAt = "document-end"; // document-start | document-end
        public List<String> matches = new ArrayList<>();
        public List<String> excludes = new ArrayList<>(); // 1.0.2: ho tro @exclude
        public String code = "";
        public boolean enabled = true;
        // 1.0.2: cache pattern da bien dich — truoc day Pattern.compile chay moi
        // lan match (moi script x moi lan tai trang).
        public List<Pattern> matchPatterns = new ArrayList<>();
        public List<Pattern> excludePatterns = new ArrayList<>();
    }

    public static List<Script> loadAll(File dir) {
        List<Script> out = new ArrayList<>();
        if (dir == null || !dir.isDirectory()) return out;
        File[] files = dir.listFiles();
        if (files == null) return out;
        // 1.0.2: sap xep theo ten file — thu tu chay script on dinh, khong ngau nhien.
        Arrays.sort(files, new Comparator<File>() {
            @Override public int compare(File a, File b) { return a.getName().compareTo(b.getName()); }
        });
        for (File f : files) {
            if (!f.getName().endsWith(".user.js")) continue;
            Script s = parse(f);
            if (s != null) out.add(s);
        }
        return out;
    }

    public static Script parse(File f) {
        Script s = new Script();
        s.fileName = f.getName();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            StringBuilder code = new StringBuilder();
            String line;
            boolean inMeta = false;
            while ((line = br.readLine()) != null) {
                String t = line.trim();
                if (t.startsWith("// ==UserScript==")) { inMeta = true; continue; }
                if (t.startsWith("// ==/UserScript==")) { inMeta = false; continue; }
                if (inMeta && t.startsWith("// @")) {
                    String meta = t.substring(4).trim();
                    if (meta.startsWith("name ")) s.name = meta.substring(5).trim();
                    else if (meta.startsWith("match ")) s.matches.add(meta.substring(6).trim());
                    else if (meta.startsWith("include ")) s.matches.add(meta.substring(8).trim());
                    else if (meta.startsWith("exclude ")) s.excludes.add(meta.substring(8).trim());
                    else if (meta.startsWith("run-at ")) s.runAt = meta.substring(7).trim();
                } else if (!inMeta) {
                    code.append(line).append('\n');
                }
            }
            s.code = code.toString();
            if (s.name.isEmpty()) s.name = f.getName();
            if (s.matches.isEmpty()) s.matches.add("*://*/*");
            s.matchPatterns = compileAll(s.matches);
            s.excludePatterns = compileAll(s.excludes);
            return s;
        } catch (Exception e) {
            return null;
        }
    }

    private static List<Pattern> compileAll(List<String> patterns) {
        List<Pattern> out = new ArrayList<>();
        for (String p : patterns) {
            try { out.add(Pattern.compile(toRegex(p))); }
            catch (Exception ignored) {}
        }
        return out;
    }

    /** @match kieu *://*.example.com/* -> regex. */
    public static boolean matches(Script s, String url) {
        if (url == null) return false;
        boolean hit = false;
        for (Pattern p : s.matchPatterns) {
            if (p.matcher(url).matches()) { hit = true; break; }
        }
        if (!hit) return false;
        // 1.0.2: @exclude thang @match.
        for (Pattern p : s.excludePatterns) {
            if (p.matcher(url).matches()) return false;
        }
        return true;
    }

    private static String toRegex(String pattern) {
        StringBuilder re = new StringBuilder("^");
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (c == '*') re.append(".*");
            else if (c == '?') re.append('.');
            else if ("\\.[]{}()+-^$|".indexOf(c) >= 0) re.append('\\').append(c);
            else re.append(c);
        }
        re.append('$');
        return re.toString();
    }
}
