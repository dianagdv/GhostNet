package de.ghostnet.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswortHasher {

    private static final String ALGORITHMUS = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONEN = 210_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;
    private static final SecureRandom ZUFALL = new SecureRandom();

    private PasswortHasher() {
    }

    public static String hash(String passwort) {
        byte[] salt = new byte[SALT_BYTES];
        ZUFALL.nextBytes(salt);
        byte[] hash = pbkdf2(passwort, salt, ITERATIONEN);
        Base64.Encoder b64 = Base64.getEncoder();
        return "pbkdf2$" + ITERATIONEN + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(hash);
    }

    public static boolean pruefen(String passwort, String gespeichert) {
        if (passwort == null || gespeichert == null) {
            return false;
        }
        String[] teile = gespeichert.split("\\$");
        if (teile.length != 4 || !"pbkdf2".equals(teile[0])) {
            return false;
        }
        int iterationen = Integer.parseInt(teile[1]);
        byte[] salt = Base64.getDecoder().decode(teile[2]);
        byte[] erwartet = Base64.getDecoder().decode(teile[3]);
        byte[] berechnet = pbkdf2(passwort, salt, iterationen);
        return MessageDigest.isEqual(erwartet, berechnet);
    }

    private static byte[] pbkdf2(String passwort, byte[] salt, int iterationen) {
        PBEKeySpec spec = new PBEKeySpec(passwort.toCharArray(), salt, iterationen, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHMUS).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Passwort-Hashing nicht verfügbar", e);
        } finally {
            spec.clearPassword();
        }
    }
}
