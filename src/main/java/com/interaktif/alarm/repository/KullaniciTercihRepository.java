package com.interaktif.alarm.repository;

import com.interaktif.alarm.model.Kullanici;
import com.interaktif.alarm.model.KullaniciTercih;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KullaniciTercihRepository extends JpaRepository<KullaniciTercih, Integer> {

    // Her kullanicinin tek bir tercih kaydi oldugu icin (1-1) tek nesne doner; yoksa null.
    KullaniciTercih findByKullanici(Kullanici kullanici);
}
