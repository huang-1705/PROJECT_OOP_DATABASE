package vn.nhom.thuexe.service;

import java.security.*;
import java.util.*;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MatKhau {
    private static final int SO_VONG = 600000;

    private MatKhau() {}

    public static String bam(char[] password) {
        if (password == null || password.length < 8 || password.length > 128) {
            throw new IllegalArgumentException("Mật khẩu cần từ 8 đến 128 ký tự");
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        var b = Base64.getEncoder();
        return "pbkdf2-sha256$"
                + SO_VONG
                + "$"
                + b.encodeToString(salt)
                + "$"
                + b.encodeToString(tinh(password, salt));
    }

    public static boolean dung(char[] password, String hash) {
        if (password == null || password.length > 128 || hash == null) {
            return false;
        }
        try {
            var p = hash.split("\\$");
            if (p.length != 4 || !p[0].equals("pbkdf2-sha256") || !p[1].equals("600000")) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(p[2]),
                    expected = Base64.getDecoder().decode(p[3]);
            return salt.length == 16
                    && expected.length == 32
                    && MessageDigest.isEqual(expected, tinh(password, salt));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] tinh(char[] password, byte[] salt) {
        var spec = new PBEKeySpec(password, salt, SO_VONG, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("JDK không hỗ trợ băm mật khẩu", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
