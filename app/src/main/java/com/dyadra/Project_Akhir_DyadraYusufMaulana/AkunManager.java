package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Akun dan sesi login di perangkat ini. Password hanya disimpan sebagai hash dengan salt acak. */
public class AkunManager {
    public static final int PANJANG_PASSWORD_MIN = 6;
    private static final long LAMA_SESI = 60 * 60 * 1000; // 1 jam
    private static final int ITERASI = 60000;

    private final SharedPreferences pref;

    public AkunManager(Context context) {
        pref = context.getSharedPreferences("akun", Context.MODE_PRIVATE);
    }

    public boolean sudahAdaAkun() {
        return pref.contains("hash");
    }

    public void buatAkun(String username, String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        pref.edit()
                .putString("username", username)
                .putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                .putString("hash", Base64.encodeToString(hash(password, salt), Base64.NO_WRAP))
                .apply();
    }

    /** Mulai sesi kalau username dan password cocok. */
    public boolean masuk(String username, String password) {
        if (!sudahAdaAkun()) return false;
        byte[] salt = Base64.decode(pref.getString("salt", ""), Base64.NO_WRAP);
        byte[] tersimpan = Base64.decode(pref.getString("hash", ""), Base64.NO_WRAP);
        boolean cocok = MessageDigest.isEqual(tersimpan, hash(password, salt))
                && username.equals(pref.getString("username", null));
        if (cocok) {
            pref.edit().putLong("waktu_masuk", System.currentTimeMillis()).apply();
        }
        return cocok;
    }

    public boolean sesiAktif() {
        long lama = System.currentTimeMillis() - pref.getLong("waktu_masuk", 0);
        return lama >= 0 && lama < LAMA_SESI;
    }

    public void keluar() {
        pref.edit().remove("waktu_masuk").apply();
    }

    private static byte[] hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERASI, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
