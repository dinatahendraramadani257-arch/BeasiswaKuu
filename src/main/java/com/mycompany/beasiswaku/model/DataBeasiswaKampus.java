package com.mycompany.beasiswaku.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyediakan data awal daftar beasiswa dari Ormawa dan UKM di Universitas Lampung.
 */
public final class DataBeasiswaKampus {

    private DataBeasiswaKampus() {
        // Kelas utilitas penyedia data awal, tidak untuk diinstansiasi.
    }

    /**
     * Mengembalikan daftar program beasiswa Ormawa dan UKM Universitas Lampung.
     *
     * @return daftar objek {@link Beasiswa}
     */
    public static List<Beasiswa> getDaftarAwal() {
        List<Beasiswa> data = new ArrayList<>();

        data.add(new Beasiswa(
                "UNILA-01",
                "Beasiswa Kaderisasi BEM KBM Unila",
                "BEM U KBM Universitas Lampung",
                "Beasiswa pembinaan dan bantuan biaya pendidikan bagi mahasiswa aktif "
                        + "yang berkontribusi dalam program pengabdian dan advokasi mahasiswa Unila.",
                "1. Mahasiswa aktif S1/D3 Universitas Lampung\n"
                        + "2. Minimal semester 3\n"
                        + "3. IPK minimal 3.00\n"
                        + "4. Aktif mengikuti kepanitiaan atau organisasi kemahasiswaan Unila",
                "Bantuan UKT Rp1.500.000/semester dan sertifikat kaderisasi BEM KBM",
                "1 - 25 Desember 2026",
                LocalDate.of(2026, 12, 25),
                "Sekretariat BEM U KBM, PKM Universitas Lampung",
                3.00,
                3,
                20
        ));

        data.add(new Beasiswa(
                "UNILA-02",
                "Beasiswa Riset UKM-P (Penelitian) Unila",
                "UKM Penelitian (UKM-P) Universitas Lampung",
                "Dukungan dana penelitian dan kompetisi karya tulis ilmiah bagi anggota "
                        + "dan mahasiswa Unila yang aktif di bidang riset dan PKM.",
                "1. Mahasiswa aktif Universitas Lampung minimal semester 2\n"
                        + "2. IPK minimal 3.15\n"
                        + "3. Memiliki draf proposal PKM atau karya tulis ilmiah",
                "Dana pembinaan riset Rp2.000.000 dan pendampingan lolos PIMNAS",
                "5 - 30 Desember 2026",
                LocalDate.of(2026, 12, 30),
                "Sekretariat UKM-P, Gedung PKM Unila Lt. 2",
                3.15,
                2,
                15
        ));

        data.add(new Beasiswa(
                "UNILA-03",
                "Beasiswa Wirausaha KOPMA Unila",
                "UKM Koperasi Mahasiswa (KOPMA) Unila",
                "Program beasiswa internal UKM KOPMA Universitas Lampung untuk anggota aktif "
                        + "yang berprestasi dalam manajemen usaha koperasi dan kewirausahaan.",
                "1. Anggota aktif UKM KOPMA Unila minimal 1 tahun\n"
                        + "2. Minimal semester 3\n"
                        + "3. IPK minimal 2.85",
                "Sisa Hasil Usaha (SHU) beasiswa Rp1.250.000 dan modal usaha rintisan",
                "1 - 12 Desember 2026",
                LocalDate.of(2026, 12, 12),
                "Kantor KOPMA Unila, Kompleks PKM Universitas Lampung",
                2.85,
                3,
                25
        ));

        data.add(new Beasiswa(
                "UNILA-04",
                "Beasiswa Prestasi UKM Bidang Seni (UKMBS) Unila",
                "UKMBS Universitas Lampung",
                "Apresiasi bagi mahasiswa penggiat seni tari, musik, teater, dan sastra "
                        + "yang membawa nama baik Universitas Lampung pada ajang seni mahasiswa.",
                "1. Mahasiswa aktif Universitas Lampung minimal semester 2\n"
                        + "2. IPK minimal 2.75\n"
                        + "3. Aktif dalam divisi seni UKMBS Unila",
                "Bantuan biaya kuliah Rp1.500.000/semester dan fasilitas produksi karya",
                "15 Desember 2026 - 15 Januari 2027",
                LocalDate.of(2027, 1, 15),
                "Sanggar UKMBS, PKM Universitas Lampung",
                2.75,
                2,
                12
        ));

        data.add(new Beasiswa(
                "UNILA-05",
                "Beasiswa Pengabdian UKM Pramuka Racana Raden Intan",
                "UKM Pramuka Racana Raden Intan Unila",
                "Beasiswa bantuan pendidikan bagi anggota Pramuka Perguruan Tinggi Unila "
                        + "yang aktif dalam kegiatan sosial, kebencanaan, dan pembinaan masyarakat.",
                "1. Mahasiswa aktif Universitas Lampung minimal semester 2\n"
                        + "2. IPK minimal 2.80\n"
                        + "3. Anggota aktif Racana Raden Intan - Putri Silamaya Unila",
                "Bantuan UKT Rp1.500.000 dan pelatihan kepemimpinan kepramukaan",
                "1 - 20 Januari 2027",
                LocalDate.of(2027, 1, 20),
                "Sanggar Bhakti Pramuka Unila, PKM Lt. 1",
                2.80,
                2,
                15
        ));

        data.add(new Beasiswa(
                "UNILA-06",
                "Beasiswa Prestasi HMJ Ilmu Komputer (Himakom) Unila",
                "Himpunan Mahasiswa Jurusan Ilmu Komputer (Himakom) Unila",
                "Beasiswa khusus mahasiswa aktif jurusan Ilmu Komputer Unila yang aktif "
                        + "dalam kegiatan himpunan, asisten praktikum, atau kompetisi IT.",
                "1. Mahasiswa aktif Ilmu Komputer FMIPA Unila\n"
                        + "2. Minimal semester 3\n"
                        + "3. IPK minimal 3.20",
                "Bantuan pendidikan Rp1.750.000/semester dan akses sertifikasi teknologi",
                "5 - 25 Januari 2027",
                LocalDate.of(2027, 1, 25),
                "Sekretariat Himakom, Gedung Ilmu Komputer FMIPA Unila",
                3.20,
                3,
                10
        ));

        return data;
    }
}
