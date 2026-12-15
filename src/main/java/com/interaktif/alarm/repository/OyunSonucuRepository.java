package com.interaktif.alarm.repository;

import com.interaktif.alarm.model.Kullanici;
import com.interaktif.alarm.model.MiniOyun;
import com.interaktif.alarm.model.OyunSonucu;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OyunSonucuRepository extends JpaRepository<OyunSonucu, Integer> {

    List<OyunSonucu> findByKullaniciOrderByOynanmaZamaniDesc(Kullanici kullanici);

    long countByKullanici(Kullanici kullanici);

    long countByKullaniciAndBasariliTrue(Kullanici kullanici);

    // Bir oyunun en yuksek puanli 10 sonucu (liderlik tablosu).
    List<OyunSonucu> findTop10ByMiniOyunAndBasariliTrueOrderByPuanDescSureSaniyeAsc(MiniOyun miniOyun);

    // Metod adindan turetilemeyen hesaplamalar icin @Query ile JPQL yazilir.
    // Kullanicinin bir oyundaki basarili denemelerinin ortalama suresi; hic kayit yoksa null doner.
    @Query("select avg(o.sureSaniye) from OyunSonucu o "
            + "where o.kullanici = :kullanici and o.miniOyun = :miniOyun and o.basarili = true")
    Double ortalamaSure(@Param("kullanici") Kullanici kullanici, @Param("miniOyun") MiniOyun miniOyun);
}
