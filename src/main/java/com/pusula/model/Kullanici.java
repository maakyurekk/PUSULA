
package com.pusula.model;

public class Kullanici {

    private int id;
    private String ad;
    private String soyad;
    private String kullaniciAdi;
    private String eposta;
    private String rol;

    public Kullanici(int id, String ad, String soyad,
                     String kullaniciAdi, String eposta,
                     String rol) {

        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.kullaniciAdi = kullaniciAdi;
        this.eposta = eposta;
        this.rol = rol;
    }

    public int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getEposta() {
        return eposta;
    }

    public String getRol() {
        return rol;
    }

    public String getTamAd() {
        return ad + " " + soyad;
    }
}
