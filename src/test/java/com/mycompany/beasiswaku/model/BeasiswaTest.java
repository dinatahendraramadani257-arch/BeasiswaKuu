package com.mycompany.beasiswaku.model;

import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit test untuk kelas {@link Beasiswa}.
 */
public class BeasiswaTest {

    @Test
    void testBuatBeasiswaNormalOrmawaUnilaDanHitungDeadline() {
        // Arrange
        LocalDate deadline = LocalDate.of(2026, 12, 25);
        LocalDate hariIni = LocalDate.of(2026, 12, 20);

        // Act
        Beasiswa beasiswa = new Beasiswa(
                "UNILA-01",
                "Beasiswa Kaderisasi BEM KBM Unila",
                "BEM U KBM Universitas Lampung",
                "Deskripsi program",
                "Mahasiswa aktif",
                "Bantuan UKT",
                "1 - 25 Desember 2026",
                deadline,
                "Sekretariat BEM U KBM",
                3.00,
                3,
                20
        );

        // Assert
        assertEquals("UNILA-01", beasiswa.getId());
        assertEquals(5, beasiswa.hitungSisaHari(hariIni));
        assertTrue(beasiswa.isMasihDibuka(hariIni));
        assertTrue(beasiswa.isMasihDibuka(deadline));
        assertFalse(beasiswa.isMasihDibuka(deadline.plusDays(1)));
    }

    @Test
    void testBuatBeasiswaBatasValid() {
        // Arrange & Act
        Beasiswa beasiswa = new Beasiswa(
                "UNILA-02",
                "Beasiswa UKM-P Unila",
                "UKM Penelitian Unila",
                "Deskripsi",
                "Syarat",
                "Manfaat",
                "Desember 2026",
                LocalDate.of(2026, 12, 30),
                "PKM Unila",
                0.0,
                1,
                1
        );

        // Assert
        assertEquals(0.0, beasiswa.getMinIpk(), 0.001);
        assertEquals(1, beasiswa.getMinSemester());
        assertEquals(1, beasiswa.getKuota());
    }

    @Test
    void testBuatBeasiswaIpkDiLuarRentangMelemparException() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new Beasiswa(
                "UNILA-03",
                "Beasiswa Test",
                "UKM Unila",
                "Deskripsi",
                "Syarat",
                "Manfaat",
                "Periode",
                LocalDate.of(2026, 12, 30),
                "Kontak",
                4.5,
                2,
                5
        ));
    }

    @Test
    void testBuatBeasiswaBatasPendaftaranNullMelemparException() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new Beasiswa(
                "UNILA-04",
                "Beasiswa Test",
                "UKM Unila",
                "Deskripsi",
                "Syarat",
                "Manfaat",
                "Periode",
                null,
                "Kontak",
                3.0,
                2,
                5
        ));
    }
}
