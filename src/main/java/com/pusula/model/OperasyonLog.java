
package com.pusula.model;

import java.time.LocalDateTime;

public class OperasyonLog {

    private long id;

    private Integer kullaniciId;

    private String kullaniciAdi;

    private String modul;

    private String islem;

    private Integer hedefId;

    private String aciklama;

    private LocalDateTime islemTarihi;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Integer getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(Integer kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getModul() {
        return modul;
    }

    public void setModul(String modul) {
        this.modul = modul;
    }

    public String getIslem() {
        return islem;
    }

    public void setIslem(String islem) {
        this.islem = islem;
    }

    public Integer getHedefId() {
        return hedefId;
    }

    public void setHedefId(Integer hedefId) {
        this.hedefId = hedefId;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public LocalDateTime getIslemTarihi() {
        return islemTarihi;
    }

    public void setIslemTarihi(
            LocalDateTime islemTarihi) {

        this.islemTarihi = islemTarihi;
    }

    @Override
    public String toString() {

        return modul + " | " + islem
            + " | " + kullaniciAdi;
    }
}
