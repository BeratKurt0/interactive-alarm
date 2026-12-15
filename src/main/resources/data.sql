-- Katalog tablolari icin baslangic verileri.
-- Uygulama her acildiginda calisir. ad / kod alanlari UNIQUE oldugu icin kayit zaten varsa
-- yeni satir eklenmez, ON DUPLICATE KEY UPDATE ile mevcut kayit guncellenir
-- (boylece buradaki bir yazim duzeltmesi veritabanina da yansir).

INSERT INTO alarm_sesi (ad, dosya_yolu, sure_saniye) VALUES
('Klasik Zil',      '/sesler/klasik-zil.mp3',      8),
('Kuş Sesleri',     '/sesler/kus-sesleri.mp3',     20),
('Sabah Melodisi',  '/sesler/sabah-melodisi.mp3',  30),
('Dijital Bip',     '/sesler/dijital-bip.mp3',     5),
('Yağmur',          '/sesler/yagmur.mp3',          25),
('Horoz',           '/sesler/horoz.mp3',           6)
AS yeni
ON DUPLICATE KEY UPDATE ad = yeni.ad, dosya_yolu = yeni.dosya_yolu, sure_saniye = yeni.sure_saniye;

INSERT INTO mini_oyun (kod, ad, aciklama, aktif) VALUES
('MATEMATIK',       'Matematik',       'Ekrandaki işlemleri doğru çözerek alarmı sustur.',                   b'1'),
('HAFIZA_KARTLARI', 'Hafıza Kartları', 'Kapalı kartları çevir, eşleşen bütün çiftleri bul.',                 b'1'),
('RENK_TUZAGI',     'Renk Tuzağı',     'Kelimenin anlamını değil, yazıldığı rengi seç.',                     b'1'),
('SAYI_SIRALAMA',   'Sayı Sıralama',   'Karışık sayılara küçükten büyüğe doğru dokun.',                      b'1'),
('YAZMA_TESTI',     'Yazma Testi',     'Ekranda görünen cümleyi hatasız yaz.',                               b'1'),
('TEPKI_HIZI',      'Tepki Hızı',      'Ekran yeşile döndüğü anda dokun; erken dokunursan yeniden başlar.',  b'1')
AS yeni
ON DUPLICATE KEY UPDATE ad = yeni.ad, aciklama = yeni.aciklama;
