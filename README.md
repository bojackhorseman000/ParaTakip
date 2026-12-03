# ParaTakip 1.0
Türkçe, TL bazlı, çevrimdışı kişisel harcama takibi. Aylık gelir/gider, kategori dağılımı, altı aylık trend, kategori bütçeleri, arama, düzenleme, JSON yedekleme, CSV, AMOLED/aydınlık tema. Banka bağlantısı yok. Gelir-gider farkı banka bakiyesi değildir.

## APK
GitHub Actions > Android APK > Run workflow. İlk derlemeden önce repository secret olarak PARATAKIP_SIGNING_BUNDLE eklenmelidir. Değeri, özel olarak oluşturulan imzalama dosyasının tam içeriğidir. Dosyayı güvenli biçimde yedekle; GitHub deposuna yükleme veya paylaşma. WearTracker ile farklı imzalama anahtarı kullanılır. CI nihai APK sertifikasını kontrol eder. Anahtar kaybedilirse doğrudan güncelleme mümkün olmayabilir.

Yerel derleme: JDK 17, SDK 35, Gradle 8.9. gradle :app:assembleDebug. Yerel debug imzası CI imzasından farklı olabilir.

## Test
node tests/core.cjs. Veriler cihazda tutulur; gerçek finansal kayıtları ve yedekleri GitHub'a yükleme. Fiziksel Android cihazında henüz test edilmedi.
