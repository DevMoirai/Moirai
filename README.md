# Moirai OBS

Veri yapıları dersi dönem sonu projesi. Öğrenci, ders, şube, ders kaydı ve not işlemlerini veritabanı kullanmadan, ekip tarafından yazılan veri yapılarıyla yöneten bir masaüstü uygulaması.

## Kısa tanım

Moirai OBS, bir bölümün öğrenci işleri personeli için geliştirilmiş basit bir öğrenci bilgi sistemidir. Uygulama:

- öğrenci, ders ve şube kayıtlarını tutar,
- dersler arasındaki ön koşul ilişkilerini yönetir ve ön koşulu sağlanmayan ders kaydını engeller,
- ön koşullara uygun dönem dönem ders planı çıkarır,
- not ve GNO hesaplar, son not işlemini geri alabilir,
- en yüksek GNO'lu öğrenciler ve riskli öğrenciler gibi raporlar üretir.

Tüm veriler projeye özel `.obl` uzantılı tek bir metin dosyasında (`veriler/veriler.obl`) saklanır. Program açılırken bu dosya okunup veri yapılarına yüklenir. Değişiklikler veri yapısında yapılır; dosya Ctrl+S ile, değişiklik varsa 60 saniyede bir otomatik olarak ve çıkışta sorularak baştan yazılır.

## Ekip

| Üye | Ad Soyad | GitHub kullanıcı adı | Öğrenci no |
|---|---|---|---|
| 1 | İsmet Kerem Eren | [IsmetKerem](https://github.com/IsmetKerem) | 02250201047 |
| 2 | Fatih Özaydın | [Fatih4434](https://github.com/Fatih4434) | 02250201087 |
| 3 | Yusuf Korkmaz | [1korkmazyusuf1-sys](https://github.com/1korkmazyusuf1-sys) | 02250201090 |
| 4 | Zelal İrem Akgül | [zelallirem-hash](https://github.com/zelallirem-hash) | 02250201030 |

## Teknoloji

- Dil: Java 17
- Arayüz: JavaFX (FXML, Scene Builder)
- Derleme: Maven
- Veri saklama: `.obl` uzantılı metin dosyası (veritabanı kullanılmaz)

## Temel işlevler

Projenin zorunlu beş işlemi tüm modüllerde bulunur: kaydetme, silme, güncelleme, sıralama, sorgulama.

| Modül | İşlevler |
|---|---|
| Öğrenci | Öğrenci ekle, sil, güncelle; numaraya göre bul; ada, numaraya veya GNO'ya göre sırala |
| Ders ve ön koşul | Ders ekle, sil, güncelle; ön koşul ekle veya kaldır; döngü oluşturan ön koşulu reddet; ders adı yazarken öneri göster |
| Dönem planı | Ön koşullara uygun dönem dönem plan oluştur; dönem başına kredi sınırı uygula |
| Şube ve kontenjan | Şube aç, sil, güncelle; gün, saat ve kontenjan belirle |
| Ders kaydı | Ön koşul, kredi sınırı ve saat çakışması kontrolü; kontenjan doluysa bekleme listesine al |
| Not ve GNO | Not gir, düzelt, sil; harf notu ve GNO hesapla; son işlemi geri al |
| Raporlar | En yüksek GNO'lu ilk N öğrenci; riskli öğrenciler; bekleme listesindekiler |

Kapsam dışı: giriş sistemi ve yetkilendirme, harç ve ücret, yoklama, transkript çıktısı.

## Hangi işlevde hangi veri yapısı, neden

| İşlev | Veri yapısı | Neden |
|---|---|---|
| Öğrenciyi numarasından bulma, aynı numarayla ikinci kaydı engelleme | Hash tablosu (zincirleme) | Numara doğrudan anahtar olur. Ekleme, arama ve silme ortalama O(1) sürer, her seferinde listeyi taramaya gerek kalmaz. |
| Öğrencileri sıralı listeleme | AVL ağacı | Öğrenci numaraları genellikle artan sırada eklenir. Dengesiz bir ikili arama ağacı bu durumda bağlı listeye dönüşüp O(n) olur. AVL kendini dengelediği için ekleme, silme ve arama O(log n) kalır, ağacı sıralı gezerek (in-order) sıralı çıktı alırız. |
| Ders ön koşul ilişkileri | Yönlü graf (komşuluk listesi) | Ön koşul "A dersi B dersinden önce alınmalı" şeklinde yönlü bir ilişkidir. Her dersin ön koşulu az olduğu için komşuluk listesi, komşuluk matrisine göre daha az bellek kullanır. DFS ile bir dersin tüm ön koşul zincirine bakılır ve yeni ön koşul eklenirken döngü kontrol edilir. |
| Dönem planı | Topolojik sıralama (Kahn algoritması) | Dersleri ön koşul sırasına dizmek, yönlü çevrimsiz grafın topolojik sıralamasıdır. O(V + E) sürer, çevrim varsa algoritma bunu yakalar ve plan oluşturulmaz. |
| Dolu şubeler için bekleme listesi | Kuyruk (bağlı liste) | İlk bekleyen ilk yerleşmelidir (FIFO). Bağlı listeyle uçlara ekleme ve çıkarma O(1) olur. |
| Not girişini geri alma | Yığın (stack) | Son yapılan işlem ilk geri alınır (LIFO). Yığının tepesi tam olarak "en son işlem"dir. |
| En yüksek GNO'lu ilk N öğrenci, riskli öğrenciler | Öncelik kuyruğu (heap) | Tüm öğrenciyi sıralamak yerine heap'ten sadece N öğeyi çekeriz. Heap kurmak O(n), her çıkarma O(log n) sürer. |
| Ders adı yazarken öneri | Trie | Önek arama süresi, ders sayısına değil yazılan önekin uzunluğuna bağlıdır (O(m)). Tüm ders listesini her tuşta taramaktan hızlıdır. |
| Listeleri ada, GNO'ya, krediye göre sıralama | Merge sort (kendi yazdığımız) | O(n log n) çalışır ve kararlıdır (eşit elemanların sırası bozulmaz), bu da çok ölçütlü sıralamada işe yarar. |
| Saat çakışma kontrolü | Zaman aralığı karşılaştırması | Aynı günde A aralığı B aralığıyla çakışır, yani `baslangicA < bitisB` ve `baslangicB < bitisA` ise. Ayrı bir veri yapısı gerektirmez. |

## Temel sınıf ve düğüm yapısı

```mermaid
classDiagram
    class Ogrenci {
        -String no
        -String ad
        -String soyad
        -String bolum
        -int sinif
        -double gno
    }
    class Ders {
        -String kod
        -String ad
        -int kredi
        -int yariyil
    }
    class Sube {
        -String subeKod
        -String dersKod
        -int kontenjan
        -String gun
        -String baslangic
        -String bitis
    }
    class Kayit {
        -String ogrNo
        -String subeKod
        -String donem
        -String durum
    }
    class NotKaydi {
        -String ogrNo
        -String dersKod
        -int puan
        -String donem
    }

    class HashDugumu {
        -String anahtar
        -Object deger
        -HashDugumu sonraki
    }
    class HashTablosu {
        -HashDugumu[] tablo
        -int boyut
        +ekle(anahtar, deger)
        +bul(anahtar)
        +sil(anahtar)
        +varMi(anahtar)
    }
    class AVLDugumu {
        -Ogrenci veri
        -AVLDugumu sol
        -AVLDugumu sag
        -int yukseklik
    }
    class AVLAgaci {
        -AVLDugumu kok
        +ekle(ogrenci)
        +sil(no)
        +bul(no)
        +siraliListe()
    }
    class Graf {
        -KomsuDugumu[] komsulukListesi
        +dersEkle(kod)
        +kenarEkle(onKosul, ders)
        +kenarSil(onKosul, ders)
        +donguOlusturur(onKosul, ders)
        +topolojikSirala()
    }
    class KuyrukDugumu {
        -Object veri
        -KuyrukDugumu sonraki
    }
    class Kuyruk {
        -KuyrukDugumu bas
        -KuyrukDugumu son
        +enqueue(veri)
        +dequeue()
        +peek()
        +sil(veri)
        +listele()
    }
    class Yigin {
        -KuyrukDugumu tepe
        +it(veri)
        +cek()
        +bak()
        +bosMu()
    }
    class OncelikKuyrugu {
        -Ogrenci[] dizi
        -int boyut
        +ekle(ogrenci)
        +enBuyuguCikar()
    }
    class Trie {
        -TrieDugumu kok
        +ekle(kelime)
        +oneriGetir(onek)
    }

    HashTablosu "1" *-- "*" HashDugumu
    AVLAgaci "1" *-- "*" AVLDugumu
    Kuyruk "1" *-- "*" KuyrukDugumu
    Yigin "1" *-- "*" KuyrukDugumu
    AVLDugumu --> Ogrenci
    OncelikKuyrugu --> Ogrenci
    Graf ..> Ders : ön koşul ilişkisi
    Kayit ..> Sube
    Kayit ..> Ogrenci
    NotKaydi ..> Ogrenci
    NotKaydi ..> Ders
```

Servis sınıfları (`OgrenciServisi`, `DersServisi`, `SubeServisi`, `KayitServisi`, `NotServisi`) arayüz ile veri yapıları arasındaki katmandır. Arayüz sadece servisleri çağırır, veri yapılarını doğrudan kullanmaz.

## Klasör yapısı

```
Moirai/
├── pom.xml
├── README.md
├── docs/                     ekran tasarımları ve UML
├── veriler/
│   └── veriler.obl           örnek veri dosyası
└── src/
    ├── main/
    │   ├── java/com/moirai/moirai/
    │   │   ├── model/        Ogrenci, Ders, Sube, Kayit, NotKaydi
    │   │   ├── veriyapilari/ kendi yazdığımız veri yapıları (kuyruk/ alt paketi dahil)
    │   │   ├── servis/       iş kuralları, Kurallar (giriş sınırları), VeriDeposu
    │   │   ├── dosya/        OblDosyasi: .obl okuma ve yazma
    │   │   ├── gui/          JavaFX controller sınıfları
    │   │   ├── web/          localhost:8080 web arayüzü
    │   │   └── MoiraiApp.java
    │   └── resources/com/moirai/moirai/   FXML dosyaları, moirai.css, sidebar.css
    └── test/java/com/moirai/moirai/       JUnit 5 testleri
```

## `.obl` dosya biçimi

Alanlar `;` ile ayrılır, bölümler köşeli parantezle başlar. Açılışta bölümler bu sırayla okunur: OGRENCI, DERS, ONKOSUL, SUBE, KAYIT, NOT.

```
[OGRENCI]
2026001;Ali;Yilmaz;Bilgisayar;3
[DERS]
BM201;Veri Yapilari;5;3
[ONKOSUL]
BM201;BM102
[SUBE]
BM201-1;BM201;40;SALI;10:00;12:00
[KAYIT]
2026001;BM201-1;2026-GUZ;KAYITLI
[NOT]
2026001;BM201;78;2026-GUZ
```

## İş bölümü

| Üye | Sorumluluk | Veri yapıları | Arayüz sayfaları |
|---|---|---|---|
| 1 | Öğrenci modülü, raporlar | Hash tablosu, AVL ağacı, merge sort, öncelik kuyruğu (heap) | Ana Sayfa, Öğrenci Yönetimi, Raporlar; web: `/ogrenci`, `/rapor` |
| 2 | Ders ve ön koşul modülü | Yönlü graf, topolojik sıralama (Kahn), Trie | Ders Yönetimi, Ön Koşul ve Dönem Planı; web: `/dersler`, `/plan` |
| 3 | Şube ve ders kaydı | Kuyruk, saat çakışma kontrolü | Şube ve Kontenjan, Ders Kayıtları; web: `/subeler`, `/kayit` |
| 4 | Not, dosya işlemleri, ana çatı | Bağlı liste, yığın, `.obl` okuma/yazma | Ana pencere ve menü, Not Yönetimi, stil dosyaları; web sunucusu ve `/not` |

Her özellik `main`'den açılan ayrı bir dalda geliştirildi ve pull request ile birleştirildi.

## Giriş kısıtlamaları

Mantıksız veri kaydedilmez. Sınırların hepsi `servis/Kurallar.java` içinde tek yerde durur; kural bozulursa servis `IslemHatasi` fırlatır, mesaj ekranda uyarı olarak, webde kırmızı kutuda gösterilir.

| Alan | Kural |
|---|---|
| Öğrenci numarası | 7 rakam, aynı numara ikinci kez eklenemez |
| Ad, soyad | 2-30 karakter, sadece harf (boşluk, kesme ve tire olabilir) |
| Bölüm | 2-50 karakter, sadece harf |
| Sınıf | 1-4 |
| Ders kodu | 2-4 harf + 3 rakam (BM201), büyük/küçük harf fark etmez |
| Ders adı | 3-60 karakter |
| Kredi / yarıyıl | Kredi 1-10, yarıyıl 1-8 |
| Ön koşul | Döngü oluşturan ön koşul eklenemez |
| Şube kodu | Ders kodu + tire + şube no (BM201-1), dersin koduyla başlamalı |
| Kontenjan | 1-200, kayıtlı öğrenci sayısının altına indirilemez |
| Ders saati | Pazartesi-Cuma, 08:00-22:00 arası, süre 30 dakika - 4 saat |
| Dönem | `2026-GUZ`, `2026-BAHAR` ya da `2026-YAZ`; yıl 2020-2030 |
| Ders kaydı | Ön koşul geçilmiş olmalı, dönem kredisi en çok 30, saat çakışmamalı, geçilen ders tekrar alınamaz, aynı derse ikinci kayıt yok |
| Şube değiştirme | Sadece aynı dersin başka şubesine |
| Not | Puan 0-100 tam sayı; aynı ders ve dönem için ikinci not girilemez |
| Silme | Şubesi olan ders, kaydı olan şube silinemez; öğrenci silinince ders kayıtları ve notları da silinir, boşalan yere bekleyen öğrenci yerleşir |
| Tüm metinler | `;` içeremez (dosyada alan ayırıcı) |

Sistemde kullanıcı girişi olmadığı için şifre kuralı yoktur (kapsam dışı).

## Web arayüzü

Uygulama açıkken `http://localhost:8080` adresinde küçük bir web arayüzü de çalışır.

| Adres | İçerik |
|---|---|
| `/` | Ana sayfa |
| `/ogrenci` | Numarayla öğrenci bilgisi, notları ve GNO'su |
| `/rapor` | GNO'su en yüksek 10 öğrenci |
| `/dersler` | Ders listesi, önekle arama (Trie) |
| `/plan` | Kredi sınırlı dönem planı |
| `/subeler` | Şube doluluk tablosu |
| `/kayit` | Ders kaydı formu ve bekleme sırası sorgusu |
| `/not` | Not girişi ve not listesi |
| `/belge` | Yazdırılabilir öğrenci belgesi (transkript) ve doğrulama QR'ı |

### QR'lı öğrenci belgesi

Öğrenci Yönetimi'nde bir öğrenci seçip **Belge (QR)** butonuna basınca (ya da webde `/belge`) öğrencinin bilgileri ve notlarından üretilen 12 karakterlik bir doğrulama kodu ve QR kod çıkar. QR, `http://<bilgisayarın ağ IP'si>:8081/dogrula?no=...&kod=...` adresini taşır. Aynı Wi-Fi'daki bir telefonla okutulunca kod o anki kayıtlarla yeniden hesaplanır: tutarsa "Belge geçerli" ve notlar, not ya da bilgi sonradan değiştiyse "Belge geçersiz" görünür.

- Kod `servis/BelgeServisi` içinde kendi yazdığımız polinom hash ile üretilir (hash tablosundaki fonksiyonun 64 bitlik hali, gizli bir ek ile).
- QR'ın kare matrisini ZXing kütüphanesi hesaplar, çizimi biz yaparız (webde SVG, uygulamada Canvas).
- Ağa sadece 8081'deki doğrulama sayfası açılır, o da yalnızca okur. Not ve kayıt formlarının olduğu 8080 yine sadece bu bilgisayardan açılır.
- Windows ilk açılışta güvenlik duvarı izni sorarsa "Özel ağlar" için izin verilmelidir.

## Kurulum ve çalıştırma

1. JDK 17 kurulu olmalıdır. Maven ayrıca gerekmez, depodaki `mvnw` onu indirir.
2. Depoyu klonlayın: `git clone https://github.com/DevMoirai/Moirai.git`
3. Uygulamayı başlatın: Windows'ta `mvnw.cmd javafx:run`, macOS/Linux'ta `./mvnw javafx:run`. IntelliJ IDEA ile `pom.xml` açılıp `Launcher` sınıfı da çalıştırılabilir.
4. Testleri çalıştırın: `mvnw.cmd test` (JUnit 5, 127 test).

## Testler

Her veri yapısının (hash tablosu, AVL, merge sort, heap, graf, Trie, kuyruk, yığın) kendi JUnit testi vardır; hazır Java koleksiyonları sadece testlerde "doğru cevap" olarak kullanılır. Servis testleri iş kurallarını, `KurallarTest` giriş sınırlarını, `OrnekVeriTest` örnek `veriler.obl` dosyasının kurallara uyduğunu kontrol eder.

## Yapay zekâ kullanımı

Ekip olarak yapay zekâ asistanlarını şu işlerde kullandık: görev planının ve ortak sözleşmenin hazırlanması, veri yapılarının ve algoritmaların açıklanması, kod yazımı ve gözden geçirme, hata ayıklama, JUnit testlerinin yazılması, giriş kısıtlamalarının belirlenmesi ve bu README'nin düzenlenmesi. Yapay zekâdan gelen kodu ekip üyeleri okuyup testlerle doğruladı; her üye kendi modülündeki veri yapısını ve karmaşıklığını anlatabilecek şekilde çalıştı.
