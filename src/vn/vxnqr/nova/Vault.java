package vn.vxnqr.nova;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Kho mat khau don gian bang AndroidKeyStore AES-256-GCM.
 * Luu file text: moi dong "host \t base64(iv+cipher(user\0pass))".
 */
public class Vault {
    private static final String ALIAS = "nova_vault";
    private static final String FILE = "vault.txt";
    private final File file;

    public Vault(Context ctx) {
        file = new File(ctx.getFilesDir(), FILE);
    }

    private SecretKey key() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(ALIAS)) {
            return (SecretKey) ks.getKey(ALIAS, null);
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder(ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build());
        return kg.generateKey();
    }

    public void save(String host, String user, String pass) {
        try {
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key());
            byte[] iv = c.getIV();
            byte[] ct = c.doFinal((user + "\0" + pass).getBytes("UTF-8"));
            byte[] all = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, all, 0, iv.length);
            System.arraycopy(ct, 0, all, iv.length, ct.length);
            String line = host + "\t" + Base64.encodeToString(all, Base64.NO_WRAP);
            // Xoa ban ghi cu cua host roi ghi moi
            List<String> lines = readLines();
            List<String> kept = new ArrayList<>();
            for (String l : lines) {
                if (!l.startsWith(host + "\t")) kept.add(l);
            }
            kept.add(line);
            FileWriter w = new FileWriter(file);
            for (String l : kept) w.write(l + "\n");
            w.close();
        } catch (Exception e) {
            // KeyStore khong kha dung tren mot so may ao: bo qua im lang
        }
    }

    /** Tra ve {user, pass} hoac null. */
    public String[] load(String host) {
        try {
            for (String l : readLines()) {
                if (!l.startsWith(host + "\t")) continue;
                String b64 = l.substring(host.length() + 1);
                byte[] all = Base64.decode(b64, Base64.DEFAULT);
                byte[] iv = new byte[12];
                System.arraycopy(all, 0, iv, 0, 12);
                Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
                c.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, iv));
                byte[] pt = c.doFinal(all, 12, all.length - 12);
                String s = new String(pt, "UTF-8");
                int z = s.indexOf('\0');
                if (z < 0) return null;
                return new String[]{s.substring(0, z), s.substring(z + 1)};
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public List<String> hosts() {
        List<String> out = new ArrayList<>();
        for (String l : readLines()) {
            int t = l.indexOf('\t');
            if (t > 0) out.add(l.substring(0, t));
        }
        return out;
    }

    public void delete(String host) {
        List<String> kept = new ArrayList<>();
        for (String l : readLines()) {
            if (!l.startsWith(host + "\t")) kept.add(l);
        }
        try {
            FileWriter w = new FileWriter(file);
            for (String l : kept) w.write(l + "\n");
            w.close();
        } catch (Exception ignored) {}
    }

    private List<String> readLines() {
        List<String> out = new ArrayList<>();
        if (!file.exists()) return out;
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String l;
            while ((l = br.readLine()) != null) {
                if (!l.isEmpty()) out.add(l);
            }
            br.close();
        } catch (Exception ignored) {}
        return out;
    }
}
