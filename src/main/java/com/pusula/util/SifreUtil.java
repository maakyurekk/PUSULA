
package com.pusula.util;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SifreUtil {

    private static final int ITERASYON = 600000;

    public static String hashle(String sifre) {

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        byte[] hash = hesapla(sifre, salt);

        return Base64.getEncoder().encodeToString(salt)
            + ":"
            + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean dogrula(
            String sifre, String kayitliHash) {

        String[] parcalar = kayitliHash.split(":");

        if (parcalar.length != 2) {
            return false;
        }

        byte[] salt = Base64.getDecoder()
            .decode(parcalar[0]);

        byte[] eskiHash = Base64.getDecoder()
            .decode(parcalar[1]);

        byte[] yeniHash = hesapla(sifre, salt);

        return MessageDigest.isEqual(eskiHash, yeniHash);
    }

    private static byte[] hesapla(
            String sifre, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
            sifre.toCharArray(),
            salt,
            ITERASYON,
            256
        );

        try {

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                );

            return factory.generateSecret(spec)
                .getEncoded();

        } catch (Exception e) {

            throw new IllegalStateException(
                "Sifre isleme hatasi", e
            );

        } finally {

            spec.clearPassword();
        }
    }
}
