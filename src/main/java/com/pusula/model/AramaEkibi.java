
package com.pusula.model;

public class AramaEkibi {

    private int id;
    private String ekipAdi;
    private String ekipLideri;
    private int personelSayisi;
    private String ekipTuru;
    private String telefon;
    private String durum = "HAZIR";
    private Double enlem;
    private Double boylam;
    private String aciklama;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEkipAdi() {
        return ekipAdi;
    }

    public void setEkipAdi(String ekipAdi) {
        this.ekipAdi = ekipAdi;
    }

    public String getEkipLideri() {
        return ekipLideri;
    }

    public void setEkipLideri(String ekipLideri) {
        this.ekipLideri = ekipLideri;
    }

    public int getPersonelSayisi() {
        return personelSayisi;
    }

    public void setPersonelSayisi(int personelSayisi) {
        this.personelSayisi = personelSayisi;
    }

    public String getEkipTuru() {
        return ekipTuru;
    }

    public void setEkipTuru(String ekipTuru) {
        this.ekipTuru = ekipTuru;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public Double getEnlem() {
        return enlem;
    }

    public void setEnlem(Double enlem) {
        this.enlem = enlem;
    }

    public Double getBoylam() {
        return boylam;
    }

    public void setBoylam(Double boylam) {
        this.boylam = boylam;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public boolean goreveHazirMi() {
        return "HAZIR".equals(durum);
    }

    public boolean konumuVarMi() {
        return enlem != null && boylam != null;
    }

    @Override
    public String toString() {
        return ekipAdi;
    }
}
