# İşBul AI

Türkiye genelinde iş arama sürecini kolaylaştırmak için geliştirilen Android uygulaması.

## Android MVP 0.3.0
- Kotlin + Jetpack Compose arayüzü
- Meslek, şehir ve çalışma tercihi alanları
- Arama ölçütlerini gösterme
- Kullanıcı onayıyla e-posta taslağı oluşturma
- Otomatik telefon araması veya izinsiz mesaj gönderimi yok
- GitHub Actions ile APK derleme iş akışı

## Önemli kapsam notu
Bu sürümde canlı ilan sağlayıcısı, AI servisi, Gmail/WhatsApp/LinkedIn OAuth bağlantıları ve Firebase bildirimleri henüz entegre değildir. Canlı ilanlar bağlanmadan sahte ilan veya sahte şirket iletişim bilgisi gösterilmez. İlan sağlayıcıları ve servis kimlik bilgileri ayrıca yapılandırılmalıdır.

## APK
GitHub Actions sekmesinde **Android APK Build** iş akışı her `main` güncellemesinde çalışır. Başarılı derlemenin `IsBulAI-debug-apk` adlı artifact dosyasından APK indirilebilir.
