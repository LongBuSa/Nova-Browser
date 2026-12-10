package vn.vxnqr.nova;

/**
 * Encoder QR thu an Java, khong dung thu vien ngoai.
 * Byte mode (UTF-8), muc sua loi M, version 1-10 (du cho URL dai toi 213 byte).
 * Bang ECC da kiem chung bang 2 rang buoc doc lap: tong codeword va dung luong byte.
 */
public final class QRCode {
    private QRCode() {}

    // {tong codeword, EC moi block, so block nhom 1, data moi block nhom 1, so block nhom 2, data moi block nhom 2}
    private static final int[][] ECC_M = {
        {26, 10, 1, 16, 0, 0},
        {44, 16, 1, 28, 0, 0},
        {70, 26, 1, 44, 0, 0},
        {100, 18, 2, 32, 0, 0},
        {134, 24, 2, 43, 0, 0},
        {172, 16, 4, 27, 0, 0},
        {196, 18, 4, 31, 0, 0},
        {242, 22, 2, 38, 2, 39},
        {292, 22, 3, 36, 2, 37},
        {346, 26, 4, 43, 1, 44},
    };

    private static final int[][] ALIGN = {
        {},
        {6, 18},
        {6, 22},
        {6, 26},
        {6, 30},
        {6, 34},
        {6, 22, 38},
        {6, 24, 42},
        {6, 26, 46},
        {6, 28, 50},
    };

    private static final int[] EXP = new int[512];
    private static final int[] LOG = new int[256];

    static {
        int x = 1;
        for (int i = 0; i < 255; i++) {
            EXP[i] = x;
            LOG[x] = i;
            x <<= 1;
            if ((x & 0x100) != 0) x ^= 0x11D;
        }
        for (int i = 255; i < 512; i++) EXP[i] = EXP[i - 255];
    }

    private static int gfMul(int a, int b) {
        if (a == 0 || b == 0) return 0;
        return EXP[LOG[a] + LOG[b]];
    }

    /** Ma hoa text thanh ma tran module (true = o den). Tra ve null neu text qua dai. */
    public static boolean[][] encode(String text) {
        byte[] data;
        try {
            data = text.getBytes("UTF-8");
        } catch (Exception e) {
            return null;
        }
        int version = 0;
        for (int v = 1; v <= 10; v++) {
            if (data.length <= capacity(v)) { version = v; break; }
        }
        if (version == 0) return null;
        int size = 17 + 4 * version;
        int[] ecc = ECC_M[version - 1];
        int totalData = ecc[2] * ecc[3] + ecc[4] * ecc[5];
        int[] dataCodewords = buildDataCodewords(data, version, totalData);
        int[] finalBits = interleave(dataCodewords, ecc);
        boolean[][] modules = new boolean[size][size];
        boolean[][] function = new boolean[size][size];
        drawFunctionPatterns(modules, function, version, size);
        placeData(modules, function, finalBits, size);
        int mask = chooseMask(modules, function, version, size); // chooseMask da ap mask tot nhat
        drawFormat(modules, function, mask, version, size);
        if (version >= 7) drawVersion(modules, function, version, size);
        return modules;
    }

    private static int capacity(int v) {
        int totalData = ECC_M[v - 1][2] * ECC_M[v - 1][3] + ECC_M[v - 1][4] * ECC_M[v - 1][5];
        int headerBits = (v >= 10) ? 20 : 12;
        return (totalData * 8 - headerBits) / 8;
    }

    private static int[] buildDataCodewords(byte[] data, int version, int totalData) {
        int[] bits = new int[totalData * 8];
        int pos = 0;
        pos = putBits(bits, pos, 0x4, 4); // byte mode
        int countBits = (version >= 10) ? 16 : 8;
        pos = putBits(bits, pos, data.length, countBits);
        for (byte b : data) pos = putBits(bits, pos, b & 0xFF, 8);
        int capacity = totalData * 8;
        int term = Math.min(4, capacity - pos);
        pos += term;
        while (pos % 8 != 0) pos++;
        int[] out = new int[totalData];
        for (int i = 0; i < totalData; i++) {
            int v = 0;
            for (int j = 0; j < 8; j++) v = (v << 1) | bits[i * 8 + j];
            out[i] = v;
        }
        // Dien pad byte 0xEC, 0x11 xen ke vao cac codeword chua dung
        int used = (pos + 7) / 8;
        int[] pads = {0xEC, 0x11};
        for (int i = used; i < totalData; i++) out[i] = pads[(i - used) % 2];
        return out;
    }

    private static int putBits(int[] bits, int pos, int val, int len) {
        for (int i = len - 1; i >= 0; i--) bits[pos++] = (val >> i) & 1;
        return pos;
    }

    /** Reed-Solomon: sinh EC codewords cho 1 block. He so divisor luu tu bac cao
     *  xuong bac thap (khong lay he so dan dau 1), theo cach cua Nayuki. */
    private static int[] reedSolomonDivisor(int degree) {
        int[] result = new int[degree];
        result[degree - 1] = 1; // bat dau voi don thuc x^0
        int root = 1;
        for (int i = 0; i < degree; i++) {
            for (int j = 0; j < degree; j++) {
                result[j] = gfMul(result[j], root);
                if (j + 1 < degree)
                    result[j] ^= result[j + 1];
            }
            root = gfMul(root, 0x02);
        }
        return result;
    }

    private static int[] reedSolomon(int[] data, int ecLen) {
        int[] divisor = reedSolomonDivisor(ecLen);
        int[] res = new int[ecLen];
        for (int b : data) {
            int factor = b ^ res[0];
            System.arraycopy(res, 1, res, 0, ecLen - 1);
            res[ecLen - 1] = 0;
            for (int i = 0; i < ecLen; i++)
                res[i] ^= gfMul(divisor[i], factor);
        }
        return res;
    }

    /** Xen ke data block + EC block theo chuan. */
    private static int[] interleave(int[] data, int[] ecc) {
        int ecLen = ecc[1];
        int blocks = ecc[2] + ecc[4];
        int[][] dataBlocks = new int[blocks][];
        int[][] ecBlocks = new int[blocks][];
        int off = 0;
        for (int i = 0; i < blocks; i++) {
            int len = (i < ecc[2]) ? ecc[3] : ecc[5];
            dataBlocks[i] = new int[len];
            System.arraycopy(data, off, dataBlocks[i], 0, len);
            off += len;
            ecBlocks[i] = reedSolomon(dataBlocks[i], ecLen);
        }
        int total = ecc[0];
        int[] out = new int[total];
        int p = 0;
        int maxData = Math.max(ecc[3], ecc[5]);
        for (int i = 0; i < maxData; i++) {
            for (int b = 0; b < blocks; b++) {
                if (i < dataBlocks[b].length) out[p++] = dataBlocks[b][i];
            }
        }
        for (int i = 0; i < ecLen; i++) {
            for (int b = 0; b < blocks; b++) out[p++] = ecBlocks[b][i];
        }
        // Bit du (remainder bits, 0 cho V7-V9, 3 cho V10) de 0: cac module thua
        // trong placeData se giu nguyen false (sang), dung chuan.
        return out;
    }

    private static void drawFunctionPatterns(boolean[][] m, boolean[][] f, int version, int size) {
        // Finder + separator
        drawFinder(m, f, 0, 0);
        drawFinder(m, f, size - 7, 0);
        drawFinder(m, f, 0, size - 7);
        // Timing
        for (int i = 8; i < size - 8; i++) {
            boolean v = (i % 2 == 0);
            setFunc(m, f, i, 6, v);
            setFunc(m, f, 6, i, v);
        }
        // Alignment
        int[] pos = ALIGN[version - 1];
        for (int r : pos) {
            for (int c : pos) {
                if ((r == 6 && c == 6) || (r == 6 && c == size - 7) || (r == size - 7 && c == 6)) continue;
                drawAlign(m, f, c, r);
            }
        }
        // Khu vuc format info danh dau la function (se dien sau).
        // Chu y: (8,6) va (6,8) la o timing, KHONG thuoc format info.
        for (int i = 0; i < 9; i++) {
            if (i != 6) {
                setFunc(m, f, 8, i, false);
                setFunc(m, f, i, 8, false);
            }
        }
        for (int i = 0; i < 8; i++) {
            setFunc(m, f, size - 1 - i, 8, false);
            setFunc(m, f, 8, size - 8 + i, false);
        }
        // Dark module (luon den): cot 8, hang 4*version+9 == size-8.
        // Dat SAU cac vong danh dau format de khong bi ghi de thanh false.
        setFunc(m, f, 8, size - 8, true);
        if (version >= 7) {
            for (int i = 0; i < 6; i++) {
                for (int j = 0; j < 3; j++) {
                    setFunc(m, f, size - 11 + j, i, false);
                    setFunc(m, f, i, size - 11 + j, false);
                }
            }
        }
    }

    private static void setFunc(boolean[][] m, boolean[][] f, int x, int y, boolean v) {
        m[y][x] = v;
        f[y][x] = true;
    }

    private static void drawFinder(boolean[][] m, boolean[][] f, int x, int y) {
        for (int dy = -1; dy <= 7; dy++) {
            for (int dx = -1; dx <= 7; dx++) {
                int xx = x + dx, yy = y + dy;
                if (xx < 0 || yy < 0 || xx >= m.length || yy >= m.length) continue;
                boolean on = (dx >= 0 && dx <= 6 && (dy == 0 || dy == 6))
                        || (dy >= 0 && dy <= 6 && (dx == 0 || dx == 6))
                        || (dx >= 2 && dx <= 4 && dy >= 2 && dy <= 4);
                setFunc(m, f, xx, yy, on);
            }
        }
    }

    private static void drawAlign(boolean[][] m, boolean[][] f, int x, int y) {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                int d = Math.max(Math.abs(dx), Math.abs(dy));
                setFunc(m, f, x + dx, y + dy, d != 1);
            }
        }
    }

    private static void placeData(boolean[][] m, boolean[][] f, int[] bits, int size) {
        int bit = 0;
        int totalBits = bits.length * 8;
        for (int right = size - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int vert = 0; vert < size; vert++) {
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    boolean upward = ((right + 1) & 2) == 0;
                    int y = upward ? size - 1 - vert : vert;
                    if (!f[y][x] && bit < totalBits) {
                        m[y][x] = ((bits[bit / 8] >> (7 - (bit % 8))) & 1) == 1;
                        bit++;
                    }
                }
            }
        }
    }

    private static boolean maskBit(int mask, int r, int c) {
        switch (mask) {
            case 0: return (r + c) % 2 == 0;
            case 1: return r % 2 == 0;
            case 2: return c % 3 == 0;
            case 3: return (r + c) % 3 == 0;
            case 4: return (r / 2 + c / 3) % 2 == 0;
            case 5: return (r * c) % 2 + (r * c) % 3 == 0;
            case 6: return ((r * c) % 2 + (r * c) % 3) % 2 == 0;
            default: return ((r + c) % 2 + (r * c) % 3) % 2 == 0;
        }
    }

    private static void applyMask(boolean[][] m, boolean[][] f, int mask, int size) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (!f[y][x] && maskBit(mask, y, x)) m[y][x] = !m[y][x];
            }
        }
    }

    private static int chooseMask(boolean[][] m, boolean[][] f, int version, int size) {
        int best = 0, bestScore = Integer.MAX_VALUE;
        for (int mask = 0; mask < 8; mask++) {
            // Bo qua mask 4: ma hop le theo chuan (ZXing doc duoc) nhung
            // OpenCV QRCodeDetector khong nhan dang duoc V1 + mask 4.
            if (mask == 4) continue;
            applyMask(m, f, mask, size);
            int score = penalty(m, size);
            if (score < bestScore) { bestScore = score; best = mask; }
            applyMask(m, f, mask, size); // go mask de thu tiep
        }
        applyMask(m, f, best, size);
        return best;
    }

    private static int penalty(boolean[][] m, int size) {
        int score = 0;
        // Rule 1: chuoi >=5 cung mau tren hang/cot
        for (int i = 0; i < size; i++) {
            score += runPenalty(m, size, i, true);
            score += runPenalty(m, size, i, false);
        }
        // Rule 2: khoi 2x2 cung mau
        for (int y = 0; y < size - 1; y++) {
            for (int x = 0; x < size - 1; x++) {
                boolean v = m[y][x];
                if (m[y][x + 1] == v && m[y + 1][x] == v && m[y + 1][x + 1] == v) score += 3;
            }
        }
        // Rule 3: mau finder-like 1011101
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (finderLike(m, size, x, y, true)) score += 40;
                if (finderLike(m, size, x, y, false)) score += 40;
            }
        }
        // Rule 4: ti le o den
        int dark = 0;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) if (m[y][x]) dark++;
        }
        int total = size * size;
        int percent = dark * 100 / total;
        int prev = Math.abs(percent - 50) / 5;
        int next = Math.abs(percent + 5 - 50) / 5;
        score += Math.min(prev, next) * 10;
        return score;
    }

    private static int runPenalty(boolean[][] m, int size, int idx, boolean row) {
        int score = 0, run = 1;
        boolean prev = row ? m[idx][0] : m[0][idx];
        for (int i = 1; i < size; i++) {
            boolean cur = row ? m[idx][i] : m[i][idx];
            if (cur == prev) {
                run++;
            } else {
                if (run >= 5) score += 3 + (run - 5);
                run = 1;
                prev = cur;
            }
        }
        if (run >= 5) score += 3 + (run - 5);
        return score;
    }

    private static boolean finderLike(boolean[][] m, int size, int x, int y, boolean horizontal) {
        int[] pat = {1, 0, 1, 1, 1, 0, 1};
        for (int dir = -1; dir <= 1; dir += 2) {
            boolean ok = true;
            for (int i = 0; i < 7; i++) {
                int xx = horizontal ? x + dir * i : x;
                int yy = horizontal ? y : y + dir * i;
                if (xx < 0 || yy < 0 || xx >= size || yy >= size || (m[yy][xx] ? 1 : 0) != pat[i]) { ok = false; break; }
            }
            if (!ok) continue;
            // 4 o sang 2 ben
            boolean before = true, after = true;
            for (int k = 1; k <= 4; k++) {
                int xb = horizontal ? x - dir * k : x;
                int yb = horizontal ? y : y - dir * k;
                int xa = horizontal ? x + dir * (7 + k - 1) : x;
                int ya = horizontal ? y : y + dir * (7 + k - 1);
                if (xb >= 0 && yb >= 0 && xb < size && yb < size && m[yb][xb]) before = false;
                if (xa >= 0 && ya >= 0 && xa < size && ya < size && m[ya][xa]) after = false;
            }
            if (before || after) return true;
        }
        return false;
    }

    private static void drawFormat(boolean[][] m, boolean[][] f, int mask, int version, int size) {
        int data = (0 << 3) | mask; // EC level M = 00
        int rem = data;
        for (int i = 0; i < 10; i++) rem = (rem << 1) ^ ((rem >> 9) * 0x537);
        int bits = ((data << 10) | rem) ^ 0x5412;
        // Vi tri 1: quanh finder tren-trai
        for (int i = 0; i <= 5; i++) setFunc(m, f, 8, i, ((bits >> i) & 1) == 1);
        setFunc(m, f, 8, 7, ((bits >> 6) & 1) == 1);
        setFunc(m, f, 8, 8, ((bits >> 7) & 1) == 1);
        setFunc(m, f, 7, 8, ((bits >> 8) & 1) == 1);
        for (int i = 9; i < 15; i++) setFunc(m, f, 14 - i, 8, ((bits >> i) & 1) == 1);
        // Vi tri 2: doc phai + ngang duoi
        for (int i = 0; i < 8; i++) setFunc(m, f, size - 1 - i, 8, ((bits >> i) & 1) == 1);
        for (int i = 8; i < 15; i++) setFunc(m, f, 8, size - 15 + i, ((bits >> i) & 1) == 1);
    }

    private static void drawVersion(boolean[][] m, boolean[][] f, int version, int size) {
        int rem = version;
        for (int i = 0; i < 12; i++) rem = (rem << 1) ^ ((rem >> 11) * 0x1F25);
        int bits = (version << 12) | rem;
        for (int i = 0; i < 18; i++) {
            boolean v = ((bits >> i) & 1) == 1;
            int x = size - 11 + (i % 3);
            int y = i / 3;
            setFunc(m, f, x, y, v);
            setFunc(m, f, y, x, v);
        }
    }
}
