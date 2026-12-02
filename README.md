Bu proje, Java ve JavaFX kullanılarak geliştirilmiş bir Robot Süpürge Simülasyonudur. Kullanıcıların interaktif bir ızgara (grid) ortamında odanın düzenini tasarlayabildiği, robot süpürgenin otonom temizlik davranışlarını gözlemleyebildiği ve çeşitli temizlik algoritmalarını test edebildiği bir masaüstü uygulamasıdır. Proje, Nesne Yönelimli Programlama (OOP) prensiplerine ve Model-View-Controller (MVC) mimarisine sıkı sıkıya bağlı kalınarak geliştirilmiştir.

🌟 Temel Özellikler
İnteraktif Oda Tasarımı: Kullanıcılar arayüz üzerinden ızgara üzerine mobilya/engel ve farklı türde kirler (Toz, Sıvı, Leke) ekleyebilir.

Gerçekçi Robot Davranışları:

Duvarların ve mobilyaların içinden geçemez, engellere çarptığında yön değiştirir.

Üzerinden geçtiği kirli hücreleri temizler.

Hareket ettikçe bataryası azalır ve kirin türüne göre ekstra batarya harcar.

Toz, sıvı ve leke gibi kirleri farklı sürelerde temizler.

Akıllı Rota Planlama: Bataryası azaldığında veya kullanıcı komut verdiğinde, BFS (Genişlik Öncelikli Arama) algoritmasını kullanarak en kısa yoldan şarj istasyonuna döner.

Gerçek Zamanlı İstatistikler: Robotun x-y konumu, yönü, anlık batarya seviyesi, temizlenen/kalan alan yüzdeleri ve geçen süre arayüzde anlık olarak güncellenir.

Kullanıcı Kontrolleri: Simülasyonu başlatma, duraklatma, sıfırlama, hız ayarını değiştirme ve farklı temizlik algoritmaları seçme imkanı sunar.

🛠️ Kullanılan Teknolojiler
Programlama Dili: Java 21

Kullanıcı Arayüzü (GUI): JavaFX 21.0.6

Tasarım Deseni: Model-View-Controller (MVC)

Veri Yapıları: Java Collection Frameworks (List, Queue vb.)

🚀 Kurulum ve Çalıştırma
Projeyi bilgisayarınıza indirin ve zip dosyasından çıkarın.

Projeyi IntelliJ IDEA veya benzeri bir IDE ile açın.

Bilgisayarınızda Java JDK 21+ ve JavaFX SDK yüklü olduğundan emin olun.

JavaFX kütüphanelerini (lib klasörü) Project Structure -> Libraries bölümünden projeye manuel olarak dahil edin.

IDE üzerinden Run işlemine tıklayarak uygulamayı başlatın.

📖 Kullanım Kılavuzu
Uygulama açıldığında sol tarafta kontrol paneli, sağ tarafta ise temizlik alanı (grid) yer alır.

1. Ortamı Hazırlama (Araçlar Menüsü)
   Kir Ekle: Odaya kir eklemek için "Kir Ekle" butonunu seçin. Altındaki menüden kir türünü (Toz, Sıvı, Leke) belirleyin ve sağdaki alanda istediğiniz hücrelere tıklayarak kiri yerleştirin.

Mobilya Ekle: Odaya engel koymak için "Mobilya Ekle" butonuna tıklayın ve sağdaki alanda duvar veya eşya olmasını istediğiniz hücreleri seçin.

2. Algoritma ve Hız Ayarları
   Robot Hızı: Kaydırıcıyı (Slider) kullanarak robotun hareket hızını yavaşlatabilir veya hızlandırabilirsiniz.

Temizlik Algoritması: Robotun odayı temizlerken izleyeceği rotayı (Rastgele, Spiral, Duvar Takibi) bu kısımdan seçebilirsiniz.

3. Simülasyonu Yönetme
   Başlat / Duraklat: Simülasyonu başlatmak ve istediğiniz zaman durdurmak için kullanın.

Sıfırla: Tüm odayı temizler, robotu başlangıç noktasına (şarj istasyonu) alır ve süre/alan istatistiklerini sıfırlar.

İstasyona Dön: O an robot nerede olursa olsun temizliği bırakıp en kısa yoldan şarj istasyonuna dönmesi için bu butonu kullanın.

4. Bilgi Ekranları
   Ekranın alt kısmında ve sol panelde simülasyonla ilgili bilgileri takip edebilirsiniz:

Batarya Durumu: Robotun kalan şarjını gösterir. Batarya kritik seviyeye düştüğünde robot otomatik olarak istasyona yönelir. (İstenirse arayüzden manuel güncellenebilir).

Alan Bilgileri: Toplam alan, temizlenen alan (metrekare ve yüzde olarak) ve kalan kirli alan bilgileri eşzamanlı olarak değişir.

📝 Teşekkür ve Beyan
This project was developed as part of the BZ 214 Visual Programming course. Special thanks to the course instructor and contributors.