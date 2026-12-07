package com.mycompany.beasiswaku.model;

/**
 * Merepresentasikan akun mahasiswa Universitas Lampung untuk fitur login dan daftar akun.
 */
public class AkunMahasiswa {

    private final String namaLengkap;
    private final String npm;
    private final String programStudi;
    private final String password;

    /**
     * Membuat akun mahasiswa baru.
     *
     * @param namaLengkap  nama lengkap mahasiswa
     * @param npm          nomor pokok mahasiswa
     * @param programStudi program studi atau fakultas
     * @param password     kata sandi akun
     */
    public AkunMahasiswa(String namaLengkap, String npm, String programStudi, String password) {
        this.namaLengkap = namaLengkap;
        this.npm = npm;
        this.programStudi = programStudi;
        this.password = password;
    }

    /**
     * Mengembalikan nama lengkap mahasiswa.
     *
     * @return nama lengkap
     */
    public String getNamaLengkap() {
        return namaLengkap;
    }

    /**
     * Mengembalikan NPM mahasiswa.
     *
     * @return NPM
     */
    public String getNpm() {
        return npm;
    }

    /**
     * Mengembalikan program studi mahasiswa.
     *
     * @return program studi
     */
    public String getProgramStudi() {
        return programStudi;
    }

    /**
     * Memeriksa kesesuaian kata sandi dengan akun ini.
     *
     * @param inputPassword kata sandi yang dimasukkan
     * @return {@code true} jika kata sandi cocok
     */
    public boolean cocokPassword(String inputPassword) {
        return password.equals(inputPassword);
    }
}
