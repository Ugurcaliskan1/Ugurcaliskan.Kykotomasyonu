# KYK Kampüs

Öğrencilerin yurt hizmetlerine ulaşması ve idarenin talepleri takip etmesi için Java Swing ile geliştirilmiş Windows masaüstü uygulaması.

[Tek sayfalık proje tanıtımı](Proje-Tanitimi.pdf)

![Öğrencinin kantin kataloğu](docs/kantin.png)

## Çalıştırma

1. ZIP dosyasını bir klasöre çıkartın. Uygulamayı arşivin içinden çalıştırmayın.
2. JDK 25 ve MySQL Community Server 8.0 kurulu olmalıdır. Başlatıcı JDK 25 için önce `C:\Program Files\Java\jdk-25` klasörüne, ardından `JAVA_HOME` değişkenine bakar. MySQL için varsayılan konum `C:\Program Files\MySQL\MySQL Server 8.0` dizinidir.
3. **KYK-Baslat.cmd** dosyasını çift tıklayın. İlk açılışta MySQL veri dizini oluşturulur. SQL dosyasını elle içe aktarmayın. İlk kurulum birkaç saniye sürebilir.
4. Hesap türünü seçin ve aşağıdaki deneme bilgilerini girin.

| Hesap türü | T.C. alanı | Şifre |
| --- | --- | --- |
| Öğrenci | `11111111111` | `1234` |
| İdare | `22222222222` | `1234` |

Bu kimlikler, ortak şifre ve fiyatlar yalnızca yerel eğitim demosu içindir. Gerçek kişisel veri girmeyin. Bu hesaplarla uygulamayı internete açmayın.

## Özellikler

- **Kantin** • Dört kategoride 12 örnek ürün, fotoğraflar, porsiyonlar, favoriler, arama ve fiyata göre sıralama. Ürünün fotoğrafına tıklayarak ayrıntıları görebilirsiniz. İdare ürünleri ekleyebilir, düzenleyebilir ve silebilir.
- **Çamaşırhane** • 30 makinenin durumunu gösterir. Aynı makineyi aynı anda iki kişinin başlatmasını engeller. Yıkama süresi 90 dakikadır.
- **Teknik destek** • Öğrenci talep oluşturur ve kendi başvurularını görür. İdare talepleri beklemede, işlemde veya çözüldü olarak günceller.
- **Yemek** • İdare günün menüsünü yayımlar. Öğrenci menüyü ana sayfada görür.

![İdarenin ürün yönetimi](docs/idare.png)

## Geliştirme ve veri

- `src` altında model, arayüz ve veritabanı sınıfları bulunur. Ana sınıf `AnaGiris`. Eclipse'te **File → Import → Existing Projects into Workspace** ile proje klasörünü seçin. Çalışma dizini proje kökü olmalıdır.
- `db/kampus.sql` ilk açılış şeması ve örnek verileri içerir. `db/local.ini` yalnızca bu sürüm için ayrılan MySQL yapılandırmasıdır. MySQL farklı bir dizindeyse hem bu dosyadaki `basedir` değerini hem de `src/AnaGiris.java` içindeki `BIN` yolunu kurulumdan önce uyarlayın ve yeniden derleyin.
- MySQL, sadece `127.0.0.1:33872` adresinde çalışır. `kyk_kampus` veritabanı ve otomatik üretilen yerel bağlantı dosyaları `%LOCALAPPDATA%\KYK-Kampus\veri` altında tutulur. Bu dizini paylaşmayın. Uygulamanın sonraki açılışları aynı verileri kullanır. Eski sürümün veritabanı ayrıdır.
- `lib` altındaki MySQL Connector/J 9.5.0 ve beraberindeki lisans ve bilgilendirme dosyaları sürücüye aittir. Ürün görselleri bu demo için yapay zekâ ile üretilmiştir.
- `Derle-Test.cmd` kaynakları derler ve veritabanı gerektirmeyen model testlerini çalıştırır. ZIP'teki `bin` klasörü derlenmiş sürümü içerir. Git'te bu klasör yoksa başlatıcı otomatik derleme yapar.

GitHub'a aktarırken ZIP'i açın ve README, kaynaklar, görseller, kurulum dosyaları ile bağımlılıkları içeren **KYK-Kampus klasörünün içeriğini** depo köküne ekleyin.
