
package com.pusula.model;

import java.time.LocalDateTime;

public class KayipKisi {

    private int id;
    private String ad;
    private String soyad;
    private int yas;
    private String cinsiyet;
    private int boy;
    private int kilo;
    private String fizikselOzellikler;
    private String kiyafet;
    private LocalDateTime kaybolmaTarihi;
    private String sonGorulenYer;
    private double enlem;
    private double boylam;
    private String durum = "ARANIYOR";
    private String aciklama;

    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public int getYas() { return yas; }
    public String getCinsiyet() { return cinsiyet; }
    public int getBoy() { return boy; }
    public int getKilo() { return kilo; }

    public String getFizikselOzellikler() {
        return fizikselOzellikler;
    }

    public String getKiyafet() { return kiyafet; }

    public LocalDateTime getKaybolmaTarihi() {
        return kaybolmaTarihi;
    }

    public String getSonGorulenYer() {
        return sonGorulenYer;
    }

    public double getEnlem() { return enlem; }
    public double getBoylam() { return boylam; }
    public String getDurum() { return durum; }
    public String getAciklama() { return aciklama; }

    public String getTamAd() {
        return ad + " " + soyad;
    }

    public void setId(int id) { this.id = id; }
    public void setAd(String ad) { this.ad = ad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }
    public void setYas(int yas) { this.yas = yas; }

    public void setCinsiyet(String cinsiyet) {
        this.cinsiyet = cinsiyet;
    }

    public void setBoy(int boy) { this.boy = boy; }
    public void setKilo(int kilo) { this.kilo = kilo; }

    public void setFizikselOzellikler(String ozellikler) {
        this.fizikselOzellikler = ozellikler;
    }

    public void setKiyafet(String kiyafet) {
        this.kiyafet = kiyafet;
    }

    public void setKaybolmaTarihi(LocalDateTime tarih) {
        this.kaybolmaTarihi = tarih;
    }

    public void setSonGorulenYer(String yer) {
        this.sonGorulenYer = yer;
    }

    public void setEnlem(double enlem) {
        this.enlem = enlem;
    }

    public void setBoylam(double boylam) {
        this.boylam = boylam;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
