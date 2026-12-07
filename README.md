# BeasiswaKu - Beasiswa Ormawa & UKM Universitas Lampung

**BeasiswaKu** adalah aplikasi desktop sederhana berbasis **JavaFX** dengan arsitektur **MVC (Model-View-Controller)** untuk menelusuri informasi dan mendaftar program **beasiswa dari Ormawa dan UKM di Universitas Lampung (Unila)**.

## Fitur Utama

- **Beasiswa Ormawa & UKM Unila**: Menampilkan daftar beasiswa dari organisasi kemahasiswaan dan UKM Universitas Lampung (BEM U KBM Unila, UKM-P, KOPMA Unila, UKMBS, UKM Pramuka Racana Raden Intan, dan Himakom Unila).
- **Halaman Login & Daftar Akun**: Aplikasi dimulai dari halaman Login; mahasiswa dapat berpindah ke halaman Daftar Akun untuk mendaftar dengan **NPM wajib 10 digit angka**. Setelah login, data akun otomatis terisi pada formulir pendaftaran beasiswa.
- **Pencarian Sederhana**: Cari beasiswa berdasarkan nama beasiswa atau nama Ormawa/UKM penyelenggara (tanpa filter kategori).
- **Detail Beasiswa Sebelum Mendaftar**: Pengguna dapat melihat rincian persyaratan, minimal IPK, minimal semester, manfaat, sisa kuota, periode, dan kontak sebelum menekan tombol **Daftar Beasiswa**.
- **Pengingat & Batas Waktu (DL) Pendaftaran**: Menu **Pengingat DL** menampilkan daftar beasiswa yang diurutkan dari tenggat waktu terdekat beserta hitung mundur sisa hari dan penolakan otomatis jika sudah melewati deadline.
- **Formulir Pendaftaran & Riwayat**: Mahasiswa hanya dapat mendaftar **1 beasiswa aktif** dalam satu waktu (dapat mendaftar beasiswa lain setelah masa pendaftaran beasiswa sebelumnya berakhir), dengan validasi syarat otomatis dan riwayat pada menu **Pendaftaran Saya**.

## Struktur Arsitektur MVC

```text
src/
├── main/java/
│   ├── module-info.java
│   └── com/mycompany/beasiswaku/
│       ├── App.java                         # Entry point aplikasi JavaFX
│       ├── model/
│       │   ├── AkunMahasiswa.java           # Entitas akun mahasiswa (Login/Daftar)
│       │   ├── Beasiswa.java                # Entitas beasiswa Ormawa/UKM Unila
│       │   ├── PendaftaranBeasiswa.java     # Entitas data pendaftaran mahasiswa
│       │   ├── DataBeasiswaKampus.java      # Data awal beasiswa Ormawa & UKM Unila
│       │   └── BeasiswaService.java         # Logika bisnis autentikasi, pencarian & pendaftaran
│       ├── view/
│       │   ├── BeasiswaView.java            # Antarmuka halaman Login, Daftar Akun & Beranda
│       │   ├── DetailBeasiswaDialog.java    # Dialog detail beasiswa sebelum mendaftar
│       │   └── FormPendaftaranDialog.java   # Dialog formulir pendaftaran mahasiswa
│       └── controller/
│           └── BeasiswaController.java      # Penghubung event View dan logika Model
└── test/java/com/mycompany/beasiswaku/model/
    ├── BeasiswaTest.java                    # Unit test entitas Beasiswa (JUnit 5)
    └── BeasiswaServiceTest.java             # Unit test logika BeasiswaService (JUnit 5)
```

## Prasyarat

- **JDK 11** atau lebih baru
- **Apache Maven** (atau gunakan Maven bawaan Apache NetBeans)
- **JavaFX 21** (dikelola otomatis oleh `pom.xml`)

## Cara Menjalankan Aplikasi

```bash
mvn clean javafx:run
```

Atau di **Apache NetBeans**: klik kanan proyek **BeasiswaKu** lalu pilih **Run**.

## Cara Menjalankan Unit Test (JUnit 5)

```bash
mvn test
```

Atau di **Apache NetBeans**: klik kanan proyek **BeasiswaKu** lalu pilih **Test**.
