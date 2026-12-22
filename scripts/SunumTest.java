import com.pusula.dao.*;
import com.pusula.model.*;
import com.pusula.util.Database;
import java.nio.file.*;
import java.sql.*;

public class SunumTest {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("pusula-test-");
        System.setProperty("pusula.mode","demo");
        System.setProperty("pusula.dataDir",dir.toString());
        try {
            check(new KullaniciDAO().girisYap("demo","PusulaDemo2026!") != null,"Giriş");
            check(new KullaniciDAO().girisYap("demo","yanlis") == null,"Yanlış parola");
            check(new KullaniciDAO().kayitOl("Test","Kullanıcı","test","test@example.invalid","DemoTest2026!"),"Kullanıcı oluşturma");
            check(new KullaniciDAO().girisYap("test","DemoTest2026!") != null,"Yeni kullanıcı girişi");
            var kisiler=new KayipKisiDAO().listele();
            var ekipler=new AramaEkibiDAO().listele();
            var bolgeler=new AramaBolgesiDAO().listele();
            var bulgular=new BulguDAO().listele();
            check(kisiler.size()==1 && ekipler.size()==1 && bolgeler.size()==1 && bulgular.size()==1,"Örnek kayıtlar");
            check(com.pusula.map.PolygonGeometry.valid(com.pusula.map.PolygonGeometry.decode(bolgeler.get(0).getPolygon())),"Çokgen");
            check(new OperasyonLogDAO().bugunkuKayitSayisi()>=1,"Günlük operasyon kayıtları");
            var kisi=kisiler.get(0); kisi.setAciklama("Güncellenen kurgusal kayıt");
            check(new KayipKisiDAO().guncelle(kisi),"Kayıp kişi güncelleme");
            check(new KayipKisiDAO().listele().get(0).getAciklama().equals("Güncellenen kurgusal kayıt"),"Kalıcı kayıt");
            try(Connection c=Database.getConnection();Statement st=c.createStatement();ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM sunum_kurulumu")) {
                check(rs.next() && rs.getInt(1)==1,"Tek seferlik kurulum");
            }
            System.out.println("SUNUM TESTI BASARILI");
        } finally {
            try(var files = Files.walk(dir)) {
                for(Path p:files.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(p);
            }
        }
    }
    private static void check(boolean ok,String label) { if(!ok)throw new AssertionError(label); System.out.println("OK: "+label); }
}
