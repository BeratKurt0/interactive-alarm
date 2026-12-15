package com.interaktif.alarm.repository;

import com.interaktif.alarm.model.AlarmSesi;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlarmSesiRepository extends JpaRepository<AlarmSesi, Integer> {

    // Alarm formundaki ses listesi alfabetik sirada gosterilir.
    List<AlarmSesi> findAllByOrderByAdAsc();

    AlarmSesi findByAd(String ad);
}
