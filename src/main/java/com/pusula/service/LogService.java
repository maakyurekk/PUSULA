
package com.pusula.service;

import com.pusula.dao.OperasyonLogDAO;
import com.pusula.model.OperasyonLog;
import com.pusula.util.Oturum;

import java.sql.SQLException;
import java.util.logging.Logger;
import java.util.logging.Level;

public final class LogService {

    private static final OperasyonLogDAO dao =
        new OperasyonLogDAO();

    private static final Logger LOGGER =
        Logger.getLogger(
            LogService.class.getName()
        );

    private LogService() {
    }

    public static boolean kaydet(

            String modul,

            String islem,

            Integer hedefId,

            String aciklama
    ) {

        OperasyonLog log =
            new OperasyonLog();

        log.setKullaniciId(
            Oturum.getKullaniciId()
        );

        log.setKullaniciAdi(
            Oturum.getKullaniciAdi()
        );

        log.setModul(modul);

        log.setIslem(islem);

        log.setHedefId(hedefId);

        log.setAciklama(aciklama);

        try {

            return dao.ekle(log);

        } catch (SQLException e) {

            LOGGER.log(

                Level.SEVERE,

                "Operasyon kaydı oluşturulamadı.",

                e
            );

            return false;
        }
    }

    public static boolean giris() {

        return kaydet(

            "OTURUM",

            "GIRIS",

            Oturum.getKullaniciId(),

            "Operatör sisteme giriş yaptı."
        );
    }

    public static boolean cikis() {

        return kaydet(

            "OTURUM",

            "CIKIS",

            Oturum.getKullaniciId(),

            "Operatör oturumu kapattı."
        );
    }

    public static boolean olustur(

            String modul,

            int hedefId,

            String aciklama
    ) {

        return kaydet(

            modul,

            "OLUSTURMA",

            hedefId,

            aciklama
        );
    }

    public static boolean guncelle(

            String modul,

            int hedefId,

            String aciklama
    ) {

        return kaydet(

            modul,

            "GUNCELLEME",

            hedefId,

            aciklama
        );
    }

    public static boolean sil(

            String modul,

            int hedefId,

            String aciklama
    ) {

        return kaydet(

            modul,

            "SILME",

            hedefId,

            aciklama
        );
    }

    public static boolean durumDegistir(

            String modul,

            int hedefId,

            String aciklama
    ) {

        return kaydet(

            modul,

            "DURUM_DEGISIKLIGI",

            hedefId,

            aciklama
        );
    }

    public static boolean gorevlendir(

            int bolgeId,

            String aciklama
    ) {

        return kaydet(

            "ARAMA_BOLGESI",

            "GOREVLENDIRME",

            bolgeId,

            aciklama
        );
    }
}
