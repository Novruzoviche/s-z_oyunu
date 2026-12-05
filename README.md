# Söz Dünyası

**Versiya:** `1.0.2`  
**Platforma:** Android (minSdk 24, targetSdk 36)  
**Dil:** Azərbaycan dili (32 hərfli tam əlifba dəstəyi)

**Söz Dünyası** — Azərbaycan dilinin zəngin söz xəzinəsi, tarixi, ədəbiyyatı, deyimləri və bölgə ağızları əsasında hazırlanmış 50 bölümlük söz tapmaca oyunudur.

---

## Əsas Xüsusiyyətlər

### 1. Oyun Mexanikası
- **50 Bölüm / 250 Etap:** Sadədən mürəkkəbə doğru artan çətinlik dərəcəsi və qarışıq uzunluqlu (5–7 hərfli) sual mərhələləri.
- **4 İpucu Köməkçisi (Jeton ilə):**
  - **1 Hərf Aç** — `50 Jeton`
  - **Bütün Cavablara Təsadüfi Hərf** — `150 Jeton`
  - **Klaviatura Süzgəci (yalnız cavab hərfləri)** — `200 Jeton`
  - **Sözü Tam Aç** — `300 Jeton`
- **Zaman Rejimi:** İsteğe bağlı taymer; etabı sürətli bitirən oyunçular əlavə sürət bonusu qazanır (`≤60 san: +40 Jeton`, `≤120 san: +20 Jeton`).
- **Gündəlik Seriya (Streak):** Ardıcıl günlərdə oyuna daxil olduqda artan gündəlik Jeton mükafatları.
- **Qonaq Rejimi:** Hesab açmadan bütün əsas bölümləri oflayn/lokal yaddaşla oynamaq imkanı.

### 2. Azərbaycan Dilinə Xas Bölmələr
- **Gündəlik Söz (Wordle formatı):** Hər gün hamı üçün eyni 5 hərfli söz və nəticəni paylaşmaq imkanı.
- **Həftənin Hərfi Çağırışı:** `Ə, Ğ, Ş, Ç, Ü, Ö, İ` hərfləri üzrə həftəlik xüsusi tapşırıqlar.
- **Söz Haqqında Məlumat:** Doğru tapılan sözlərin qısa izahı, mənşəyi və ya işlənmə nümunəsi.
- **Müxtəlif Sual Tipləri:** Klassik bilik, deyimlər, sinonim və antonimlər, dialekt/bölgə sözləri (Bakı, Şəki, Gəncə, Naxçıvan, Qarabağ) və ictimai mülkiyyətdə olan klassik şairlərin (Nizami, Füzuli, Nəsimi, Vaqif) şeir tamamlama sualları.

### 3. Süjet və Kolleksiya
- **Kitabxana (Artefakt Kitabları):** Hər fəsildə 5 mərhələ tamamlandıqca kitabın parçaları ardıcıl açılır (`X/5`).
- **Rozetlər:** Nailiyyətlər, seriya və fəsil qələbələri üzrə 8 kolleksiya rozeti.
- **Mövsümi Fəsillər:** Novruz, 28 May, Qarabağ Zəfəri və Yeni il üçün xüsusi tapmaca dəstləri.
- **Azərbaycan Xəritəsi:** 50 bölümün Bakıdan Qarabağa və Naxçıvana qədər 9 bölgə üzrə interaktiv xəritə görüntüsü.

### 4. Sosial Bölmə (İsteğe Bağlı Google Girişi)
Ayarlar pəncərəsindən və ya Profil/Sosial bölməsindən Google hesabı ilə daxil olduqda açılır:
- **Dostla Canlı Yarış:** Eyni 5 sualı otaq kodu ilə real vaxt rejimində yarışaraq həll etmək.
- **Liderlər Cədvəli:** Həftəlik və ümumi xal sıralaması.
- **İcma Sualları:** Oyunçuların yeni sual təklif etməsi və moderator təsdiq paneli.

---

## Texnoloji Stack
- **Dil:** Kotlin (Coroutines & Flow)
- **UI:** Jetpack Compose, Material Design 3, Edge-to-Edge
- **Arxitektura:** MVVM (`ViewModel` + `StateFlow`)
- **Lokal Yaddaş:** `SharedPreferences` (JSON snapshot dəstəyi ilə)
- **Bulud & Autentifikasiya:** Firebase Firestore, Firebase Auth (Jetpack Credential Manager — Google Sign-In)
- **Testlər:** JUnit, Robolectric, Firestore Emulator Security Rules testləri

---

## Layihəni İşə Salmaq

1. Repozitoriyanı klonlayın və Android Studio-da açın.
2. JDK 11 və Android SDK 36 quraşdırıldığından əmin olun.
3. Bulud/sosial funksiyalar üçün Firebase layihənizin `app/google-services.json` faylını yerləşdirin və `firestore.rules` qaydalarını tətbiq edin.
4. Tətbiqi yığın və testləri işə salın:
   ```bash
   ./gradlew assembleDebug
   ./gradlew :app:testDebugUnitTest
   ```

---

## Lisenziya
Bütün hüquqlar qorunur.
