
package com.pusula.model;

public class AramaBolgesi {

    private int id;
    private String polygon;
    public String getPolygon(){return polygon;}
    public void setPolygon(String value){polygon=value;}


    private String bolgeAdi;

    private int kayipKisiId;
    private Integer ekipId;

    private String kayipKisiAdi;
    private String ekipAdi;

    private double kuzey;
    private double guney;
    private double dogu;
    private double bati;

    private String oncelik = "NORMAL";
    private String durum = "BEKLIYOR";

    private String aciklama;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBolgeAdi() {
        return bolgeAdi;
    }

    public void setBolgeAdi(String bolgeAdi) {
        this.bolgeAdi = bolgeAdi;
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

    public double getKuzey() {
        return kuzey;
    }

    public void setKuzey(double kuzey) {
        this.kuzey = kuzey;
    }

    public double getGuney() {
        return guney;
    }

    public void setGuney(double guney) {
        this.guney = guney;
    }

    public double getDogu() {
        return dogu;
    }

    public void setDogu(double dogu) {
        this.dogu = dogu;
    }

    public double getBati() {
        return bati;
    }

    public void setBati(double bati) {
        this.bati = bati;
    }

    public String getOncelik() {
        return oncelik;
    }

    public void setOncelik(String oncelik) {
        this.oncelik = oncelik;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public void koordinatlariAyarla(
            double enlem1,
            double boylam1,
            double enlem2,
            double boylam2) {

        kuzey = Math.max(enlem1, enlem2);
        guney = Math.min(enlem1, enlem2);

        dogu = Math.max(boylam1, boylam2);
        bati = Math.min(boylam1, boylam2);
    }

    public double getMerkezEnlem() {
        return (kuzey + guney) / 2.0;
    }

    public double getMerkezBoylam() {
        return (dogu + bati) / 2.0;
    }

    public double getAlanKm2() {

        if(polygon!=null&&!polygon.isBlank()) return com.pusula.map.PolygonGeometry.area(com.pusula.map.PolygonGeometry.decode(polygon));
        double yaricap = 6371.0088;

        double kuzeyRad = Math.toRadians(kuzey);
        double guneyRad = Math.toRadians(guney);

        double boylamFarki =
            Math.toRadians(dogu - bati);

        return yaricap * yaricap
            * Math.abs(boylamFarki)
            * Math.abs(
                Math.sin(kuzeyRad)
                - Math.sin(guneyRad)
            );
    }

    public boolean arandiMi() {
        return "TAMAMLANDI".equals(durum);
    }

    public boolean ekipAtandiMi() {
        return ekipId != null;
    }

    public boolean koordinatlarGecerliMi() {

        return (polygon==null||polygon.isBlank()||com.pusula.map.PolygonGeometry.valid(com.pusula.map.PolygonGeometry.decode(polygon))) && Double.isFinite(kuzey)
            && Double.isFinite(guney)
            && Double.isFinite(dogu)
            && Double.isFinite(bati)
            && kuzey > guney
            && dogu > bati
            && kuzey <= 85.05112878
            && guney >= -85.05112878
            && dogu <= 180
            && bati >= -180
            && dogu - bati < 180;
    }

    @Override
    public String toString() {
        return bolgeAdi;
    }
}
