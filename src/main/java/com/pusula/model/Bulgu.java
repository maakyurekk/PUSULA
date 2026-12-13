
package com.pusula.model;

import java.time.LocalDateTime;

public class Bulgu {

    private int id;

    private String baslik;
    private String bulguTuru;

    private int kayipKisiId;
    private Integer ekipId;
    private Integer bolgeId;

    private String kayipKisiAdi;
    private String ekipAdi;
    private String bolgeAdi;

    private double enlem;
    private double boylam;

    private String onem = "NORMAL";
    private String durum = "INCELENMEDI";

    private LocalDateTime tespitTarihi =
        LocalDateTime.now();

    private String aciklama;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBaslik() {
        return baslik;
    }

    public void setBaslik(String baslik) {
        this.baslik = baslik;
    }

    public String getBulguTuru() {
        return bulguTuru;
    }

    public void setBulguTuru(String bulguTuru) {
        this.bulguTuru = bulguTuru;
    }

    public int getKayipKisiId() {
        return kayipKisiId;
    }

    public void setKayipKisiId(int kayipKisiId) {
        this.kayipKisiId = kayipKisiId;
    }

    public Integer getEkipId() {
        return ekipId;
    }

    public void setEkipId(Integer ekipId) {
        this.ekipId = ekipId;
    }

    public Integer getBolgeId() {
        return bolgeId;
    }

    public void setBolgeId(Integer bolgeId) {
        this.bolgeId = bolgeId;
    }

    public String getKayipKisiAdi() {
        return kayipKisiAdi;
    }

    public void setKayipKisiAdi(String kayipKisiAdi) {
        this.kayipKisiAdi = kayipKisiAdi;
    }

    public String getEkipAdi() {
        return ekipAdi;
    }

    public void setEkipAdi(String ekipAdi) {
        this.ekipAdi = ekipAdi;
    }

    public String getBolgeAdi() {
        return bolgeAdi;
    }

    public void setBolgeAdi(String bolgeAdi) {
        this.bolgeAdi = bolgeAdi;
    }

    public double getEnlem() {
        return enlem;
    }

    public void setEnlem(double enlem) {
        this.enlem = enlem;
    }

    public double getBoylam() {
        return boylam;
    }

    public void setBoylam(double boylam) {
        this.boylam = boylam;
    }

    public String getOnem() {
        return onem;
    }

    public void setOnem(String onem) {
        this.onem = onem;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public LocalDateTime getTespitTarihi() {
        return tespitTarihi;
    }

    public void setTespitTarihi(
            LocalDateTime tespitTarihi) {

        this.tespitTarihi = tespitTarihi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public boolean kritikMi() {

        return "KRITIK".equals(onem);
    }

    public boolean incelendiMi() {

        return !"INCELENMEDI".equals(durum);
    }

    public boolean koordinatlarGecerliMi() {

        return Double.isFinite(enlem)
            && Double.isFinite(boylam)
            && enlem >= -85.05112878
            && enlem <= 85.05112878
            && boylam >= -180
            && boylam <= 180;
    }

    public double mesafeHesapla(
            double hedefEnlem,
            double hedefBoylam) {

        double yaricap = 6371.0088;

        double dEnlem = Math.toRadians(
            hedefEnlem - enlem
        );

        double dBoylam = Math.toRadians(
            hedefBoylam - boylam
        );

        double a =
            Math.pow(Math.sin(dEnlem / 2), 2)
            + Math.cos(Math.toRadians(enlem))
            * Math.cos(Math.toRadians(hedefEnlem))
            * Math.pow(Math.sin(dBoylam / 2), 2);

        a = Math.max(0, Math.min(1, a));

        double c = 2 * Math.atan2(
            Math.sqrt(a),
            Math.sqrt(1 - a)
        );

        return yaricap * c;
    }

    @Override
    public String toString() {

        return baslik;
    }
}
