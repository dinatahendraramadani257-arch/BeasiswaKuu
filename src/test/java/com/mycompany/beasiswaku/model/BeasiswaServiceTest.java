package com.mycompany.beasiswaku.model;

import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit test untuk {@link BeasiswaService} yang mencakup pencarian beasiswa Ormawa/UKM Unila,
 * autentikasi akun mahasiswa (daftar & login), serta pendaftaran beasiswa.
 */
public class BeasiswaServiceTest {

    private BeasiswaService service;
    private Beasiswa beasiswaOrmawa;

    @BeforeEach
    void setUp() {
        beasiswaOrmawa = new Beasiswa(
                "UNILA-TEST",
                "Beasiswa Riset UKM-P Unila",
                "UKM Penelitian (UKM-P) Universitas Lampung",
                "Dukungan dana penelitian mahasiswa Unila.",
                "Mahasiswa aktif minimal semester 3 dengan IPK >= 3.20.",
                "Dana riset Rp2.000.000",
                "5 - 30 Desember 2026",
                LocalDate.of(2026, 12, 30),
                "Sekretariat UKM-P PKM Unila",
                3.20,
                3,
                2
        );
        service = new BeasiswaService(List.of(beasiswaOrmawa));
    }

    @Test
    void testDataAwalBerisiBeasiswaOrmawaDanUkmUnila() {
        // Arrange
        BeasiswaService defaultService = new BeasiswaService();

        // Act
        List<Beasiswa> daftar = defaultService.getDaftarBeasiswa();

        // Assert
        assertFalse(daftar.isEmpty());
        assertTrue(daftar.stream().anyMatch(b -> b.getPenyelenggara().contains("Unila")
                || b.getPenyelenggara().contains("Universitas Lampung")));
    }

    @Test
    void testCariBeasiswaBerdasarkanKataKunci() {
        // Arrange
        String kataKunci = "ukm-p";

        // Act
        List<Beasiswa> hasil = service.cariBeasiswa(kataKunci);

        // Assert
        assertEquals(1, hasil.size());
        assertEquals("UNILA-TEST", hasil.get(0).getId());
    }

    @Test
    void testCariBeasiswaTidakDitemukan() {
        // Arrange & Act
        List<Beasiswa> hasil = service.cariBeasiswa("Beasiswa Luar Kampus");

        // Assert
        assertTrue(hasil.isEmpty());
    }

    @Test
    void testDaftarAkunDanLoginBerhasil() {
        // Arrange
        service.daftarAkun("Aulia Rahma", "2417051004", "S1 Ilmu Komputer", "rahasia123");

        // Act
        AkunMahasiswa aktif = service.login("2417051004", "rahasia123");

        // Assert
        assertNotNull(aktif);
        assertEquals("Aulia Rahma", aktif.getNamaLengkap());
        assertEquals(aktif, service.getMahasiswaAktif());

        service.logout();
        assertNull(service.getMahasiswaAktif());
    }

    @Test
    void testLoginPasswordSalahMelemparException() {
        // Arrange
        service.daftarAkun("Aulia Rahma", "2417051004", "S1 Ilmu Komputer", "rahasia123");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.login("2417051004", "salah123"));
    }

    @Test
    void testDaftarAkunNpmBukan10DigitAtauBukanAngkaMelemparException() {
        // Arrange, Act & Assert (9 digit)
        assertThrows(IllegalArgumentException.class, () ->
                service.daftarAkun("Aulia Rahma", "241705100", "S1 Ilmu Komputer", "rahasia123"));

        // 11 digit
        assertThrows(IllegalArgumentException.class, () ->
                service.daftarAkun("Aulia Rahma", "24170510041", "S1 Ilmu Komputer", "rahasia123"));

        // Mengandung huruf
        assertThrows(IllegalArgumentException.class, () ->
                service.daftarAkun("Aulia Rahma", "241705100A", "S1 Ilmu Komputer", "rahasia123"));
    }

    @Test
    void testDaftarAkunNpmDuplikatMelemparException() {
        // Arrange
        service.daftarAkun("Aulia Rahma", "2417051004", "S1 Ilmu Komputer", "rahasia123");

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                service.daftarAkun("Mahasiswa Lain", "2417051004", "S1 Sistem Informasi", "pass1234"));
    }

    @Test
    void testDaftarBeasiswaNormalDanBatasMinimal() {
        // Arrange
        int kuotaAwal = service.hitungSisaKuota(beasiswaOrmawa);

        // Act (batas persis minSemester=3 dan minIpk=3.20)
        PendaftaranBeasiswa pendaftaran = service.daftarBeasiswa(
                beasiswaOrmawa,
                "Aulia Rahma",
                "2417051004",
                "S1 Ilmu Komputer",
                3,
                3.20,
                "081234567890",
                "Ingin mengikuti pembinaan riset UKM-P Unila."
        );

        // Assert
        assertEquals("REG-001", pendaftaran.getIdPendaftaran());
        assertEquals(PendaftaranBeasiswa.STATUS_TERDAFTAR, pendaftaran.getStatus());
        assertEquals(kuotaAwal - 1, service.hitungSisaKuota(beasiswaOrmawa));
        assertTrue(service.isSudahTerdaftar(beasiswaOrmawa, "2417051004"));
    }

    @Test
    void testDaftarBeasiswaIpkDiBawahSyaratMelemparException() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.daftarBeasiswa(
                beasiswaOrmawa,
                "Budi Santoso",
                "2417051010",
                "S1 Sistem Informasi",
                4,
                3.19,
                "081298765432",
                "Ingin mendaftar."
        ));
    }

    @Test
    void testDaftarBeasiswaDuplikatNpmMelemparException() {
        // Arrange
        service.daftarBeasiswa(
                beasiswaOrmawa,
                "Aulia Rahma",
                "2417051004",
                "S1 Ilmu Komputer",
                4,
                3.60,
                "081234567890",
                "Motivasi pertama."
        );

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> service.daftarBeasiswa(
                beasiswaOrmawa,
                "Aulia Rahma",
                "2417051004",
                "S1 Ilmu Komputer",
                4,
                3.60,
                "081234567890",
                "Mendaftar ulang."
        ));
    }

    @Test
    void testDaftarBeasiswaKuotaPenuhMelemparException() {
        // Arrange (kuota = 2)
        service.daftarBeasiswa(
                beasiswaOrmawa,
                "Mahasiswa Satu",
                "2417051001",
                "S1 Ilmu Komputer",
                4,
                3.80,
                "081111111111",
                "Motivasi satu."
        );
        service.daftarBeasiswa(
                beasiswaOrmawa,
                "Mahasiswa Dua",
                "2417051002",
                "S1 Sistem Informasi",
                5,
                3.75,
                "082222222222",
                "Motivasi dua."
        );

        // Act & Assert
        assertEquals(0, service.hitungSisaKuota(beasiswaOrmawa));
        assertThrows(IllegalStateException.class, () -> service.daftarBeasiswa(
                beasiswaOrmawa,
                "Mahasiswa Tiga",
                "2417051003",
                "S1 Matematika",
                4,
                3.90,
                "083333333333",
                "Motivasi tiga."
        ));
    }

    @Test
    void testPengingatDeadlineUrutTerdekatDanStatus() {
        // Arrange
        Beasiswa jauh = new Beasiswa(
                "B-JAUH", "Beasiswa Jauh", "UKM A", "Desc", "Syarat", "Manfaat",
                "Januari 2027", LocalDate.of(2027, 1, 20), "Kontak", 2.5, 1, 5);
        Beasiswa dekat = new Beasiswa(
                "B-DEKAT", "Beasiswa Dekat", "UKM B", "Desc", "Syarat", "Manfaat",
                "Desember 2026", LocalDate.of(2026, 12, 10), "Kontak", 2.5, 1, 5);
        BeasiswaService customService = new BeasiswaService(List.of(jauh, dekat));
        LocalDate referensi = LocalDate.of(2026, 12, 7);

        // Act
        List<Beasiswa> terurut = customService.getPengingatDeadline(referensi);

        // Assert
        assertEquals("B-DEKAT", terurut.get(0).getId());
        assertEquals("B-JAUH", terurut.get(1).getId());
        assertEquals("Sisa 3 hari lagi", customService.formatStatusDeadline(dekat, referensi));
        assertEquals("Hari Terakhir Pendaftaran!",
                customService.formatStatusDeadline(dekat, LocalDate.of(2026, 12, 10)));
        assertEquals("Sudah Ditutup",
                customService.formatStatusDeadline(dekat, LocalDate.of(2026, 12, 11)));
    }

    @Test
    void testDaftarBeasiswaMelewatiDeadlineMelemparException() {
        // Arrange
        Beasiswa lewat = new Beasiswa(
                "B-LEWAT", "Beasiswa Tutup", "UKM C", "Desc", "Syarat", "Manfaat",
                "November 2026", LocalDate.of(2026, 11, 30), "Kontak", 2.5, 1, 5);
        BeasiswaService customService = new BeasiswaService(List.of(lewat));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> customService.daftarBeasiswa(
                lewat,
                "Aulia Rahma",
                "2417051004",
                "S1 Ilmu Komputer",
                4,
                3.50,
                "081234567890",
                "Motivasi."
        ));
    }

    @Test
    void testTidakBisaDaftarBeasiswaLainSelamaBeasiswaSebelumnyaBelumKadaluarsa() {
        // Arrange
        Beasiswa beasiswaPertama = new Beasiswa(
                "B-1", "Beasiswa Pertama", "UKM A", "Desc", "Syarat", "Manfaat",
                "Desember 2026", LocalDate.of(2026, 12, 20), "Kontak", 2.5, 1, 5);
        Beasiswa beasiswaKedua = new Beasiswa(
                "B-2", "Beasiswa Kedua", "UKM B", "Desc", "Syarat", "Manfaat",
                "Januari 2027", LocalDate.of(2027, 1, 20), "Kontak", 2.5, 1, 5);
        BeasiswaService customService = new BeasiswaService(List.of(beasiswaPertama, beasiswaKedua));

        LocalDate hariDaftar = LocalDate.of(2026, 12, 10);
        customService.daftarBeasiswa(
                beasiswaPertama,
                "Aulia Rahma",
                "2417051004",
                "S1 Ilmu Komputer",
                4,
                3.50,
                "081234567890",
                "Motivasi pertama.",
                hariDaftar
        );

        // Act & Assert (masih di masa pendaftaran beasiswaPertama: 2026-12-15 <= 2026-12-20)
        assertThrows(IllegalStateException.class, () -> customService.daftarBeasiswa(
                beasiswaKedua,
                "Aulia Rahma",
                "2417051004",
                "S1 Ilmu Komputer",
                4,
                3.50,
                "081234567890",
                "Coba daftar kedua.",
                LocalDate.of(2026, 12, 15)
        ));
    }

    @Test
    void testBolehDaftarBeasiswaLainSetelahBeasiswaSebelumnyaHabisMasaPendaftaran() {
        // Arrange
        Beasiswa beasiswaPertama = new Beasiswa(
                "B-1", "Beasiswa Pertama", "UKM A", "Desc", "Syarat", "Manfaat",
                "Desember 2026", LocalDate.of(2026, 12, 20), "Kontak", 2.5, 1, 5);
        Beasiswa beasiswaKedua = new Beasiswa(
                "B-2", "Beasiswa Kedua", "UKM B", "Desc", "Syarat", "Manfaat",
                "Januari 2027", LocalDate.of(2027, 1, 20), "Kontak", 2.5, 1, 5);
        BeasiswaService customService = new BeasiswaService(List.of(beasiswaPertama, beasiswaKedua));

        customService.daftarBeasiswa(
                beasiswaPertama,
                "Aulia Rahma",
                "2417051004",
                "S1 Ilmu Komputer",
                4,
                3.50,
                "081234567890",
                "Motivasi pertama.",
                LocalDate.of(2026, 12, 10)
        );

        // Act (setelah 2026-12-20 berakhir, misal 2026-12-21)
        PendaftaranBeasiswa pendaftaranKedua = customService.daftarBeasiswa(
                beasiswaKedua,
                "Aulia Rahma",
                "2417051004",
                "S1 Ilmu Komputer",
                4,
                3.50,
                "081234567890",
                "Daftar beasiswa kedua.",
                LocalDate.of(2026, 12, 21)
        );

        // Assert
        assertEquals("REG-002", pendaftaranKedua.getIdPendaftaran());
        assertEquals(beasiswaKedua, pendaftaranKedua.getBeasiswa());
    }
}
