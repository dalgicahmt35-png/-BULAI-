# İşBul AI

Türkiye genelinde iş arama ve başvuru sürecini kolaylaştırmak için geliştirilen Android uygulaması.

## Android MVP 0.4.0
- Adayın ad, e-posta ve telefon bilgilerini girebilmesi
- Meslek, şehir, deneyim, yetkinlik ve çalışma tercihi profili
- Android dosya seçiciyle PDF/DOC/DOCX CV seçimi
- Şirket ve insan kaynakları iletişim kişisi bilgileri için alanlar
- Düzenlenebilir başvuru mesajı taslağı
- E-posta öncesi açık onay ekranı; e-posta uygulamasında son gönderim kullanıcı tarafından yapılır
- Telefon için yalnızca Android arama ekranını açma (ACTION_DIAL); uygulama kendi başına arama başlatmaz
- GitHub Actions ile APK derleme iş akışı

## Henüz bağlanmamış servisler
Bu sürüm profil bilgilerini ve CV dosyasını seçme arayüzünü sağlar. CV metnini otomatik okuma/analiz, canlı iş ilanı kaynakları, yapay zekâ eşleştirmesi, şirket ve yetkili araştırması, doğrulanmış telefon/e-posta bulma, WhatsApp entegrasyonu, bulut tabanlı 7/24 takip ve bildirimler henüz entegre değildir. Bu servisler kurulmadan gerçek ilan veya iletişim bilgisi varmış gibi gösterilmez.

## Gizlilik ve onay
CV ve kişisel bilgiler hassastır. Bu başlangıç sürümünde CV dosyası yalnızca Android dosya seçici üzerinden seçilir; bir sunucuya yüklenmez. E-posta ve arama ekranı her seferinde kullanıcının açık onayıyla açılır. Mesajın son gönderimi ve aramanın başlatılması kullanıcı kontrolündedir.

## APK
GitHub Actions sekmesindeki **Android APK Build** iş akışı başarılı olduğunda `IsBulAI-debug-apk` artifact dosyasından APK indirilebilir.
