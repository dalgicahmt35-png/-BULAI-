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

## Sesli ilan analiz ve yönlendirme asistanı (planlanan)
İlan arama ve CV eşleştirme servisleri bağlandığında uygulama, bulunan gerçek ilanları adayın CV'si, deneyimi, yetkinlikleri, konumu ve çalışma tercihleriyle karşılaştıracak. En uygun ilanları sıralayıp Türkçe sesli olarak özetleyecek; her ilan için neden uygun olduğunu ve varsa eksik kriterleri açıklayacak.

Örnek sesli anlatım:
> “Ahmet, arama sonuçlarına göre profilinle en uyumlu ilanları buldum. İlk ilan deneyimine ve yetkinliklerine uygun görünüyor. İstersen ilanın başvuru sayfasını açabiliriz. Dilersen şirketin insan kaynakları uzmanı, proje müdürü veya fabrika sahibi gibi ilgili yetkiliye göndermek üzere sana özel bir başvuru mesajı hazırlayabiliriz.”

### Sesli asistanın davranışı
- İlanları uygunluk puanı ve gerekçeleriyle sıralar; ilan başlığı, şirket, konum, çalışma şekli ve başvuru bağlantısını sesli ve ekranda sunar.
- İlanın resmi başvuru sayfasını kullanıcı isterse açar.
- Şirketle ilgili yetkili kişileri yalnızca herkese açık ve doğrulanabilir kaynaklardan araştırır; kişinin görevi ve iletişim bilgisinin kaynağını gösterir.
- İK uzmanı, proje müdürü veya fabrika/şirket yöneticisi gibi uygun kişiye özel başvuru mesajı taslağı hazırlar.
- E-posta, WhatsApp veya telefon üzerinden iletişim başlatılmadan önce kullanıcıdan açık onay alır. Telefon araması doğrudan başlatılmaz; cihazın arama ekranı açılır.
- Uygun ilan bulunamazsa bunu açıkça söyler; eşleşme veya iletişim bilgisi uydurmaz.

**Durum:** Bu bölüm ürün gereksinimi ve geliştirme hedefidir; canlı ilan arama, CV analizi, eşleştirme, kişi araştırması ve sonuçlara bağlı sesli anlatım henüz uygulanmış değildir. Mevcut sürümde yalnızca açılış karşılama konuşması bulunur.
