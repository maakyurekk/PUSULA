
package com.pusula.util;

import com.pusula.model.Kullanici;

public final class Oturum {

    private static Kullanici aktifKullanici;

    private Oturum() {
    }

    public static void baslat(Kullanici kullanici) {

        if (kullanici == null) {

            throw new IllegalArgumentException(
                "Kullanıcı boş olamaz."
            );
        }

        aktifKullanici = kullanici;
    }

    public static Kullanici getAktifKullanici() {

        return aktifKullanici;
    }

    public static boolean aktifMi() {

        return aktifKullanici != null;
    }

    public static Integer getKullaniciId() {

        return aktifKullanici == null

            ? null

            : aktifKullanici.getId();
    }

    public static String getKullaniciAdi() {

        return aktifKullanici == null

            ? "SISTEM"

            : aktifKullanici.getKullaniciAdi();
    }

    public static String getTamAd() {

        return aktifKullanici == null

            ? "Sistem"

            : aktifKullanici.getTamAd();
    }

    public static void kapat() {

        aktifKullanici = null;
    }
}
