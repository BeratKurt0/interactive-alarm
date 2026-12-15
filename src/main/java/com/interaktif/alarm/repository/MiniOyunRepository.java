package com.interaktif.alarm.repository;

import com.interaktif.alarm.model.MiniOyun;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MiniOyunRepository extends JpaRepository<MiniOyun, Integer> {

    // Pasif yapilan oyunlar alarm formunda listelenmez.
    List<MiniOyun> findByAktifTrueOrderByAdAsc();

    MiniOyun findByKod(String kod);
}
