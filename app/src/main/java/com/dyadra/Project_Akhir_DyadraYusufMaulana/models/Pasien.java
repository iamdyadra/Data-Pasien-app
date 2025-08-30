// Lokasi file: com.dyadra.Project_Akhir_DyadraYusufMaulana.models.Pasien.java

package com.dyadra.Project_Akhir_DyadraYusufMaulana.models;

public class Pasien {
    private int idPasien;
    private String nama;
    private String alamat;
    private String jenisKelamin;
    private String tanggalLahir;
    private String keluhan;

    // Constructor
    public Pasien(int idPasien, String nama, String alamat, String jenisKelamin, String tanggalLahir, String keluhan) {
        this.idPasien = idPasien;
        this.nama = nama;
        this.alamat = alamat;
        this.jenisKelamin = jenisKelamin;
        this.tanggalLahir = tanggalLahir;
        this.keluhan = keluhan;
    }

    // Getter
    public int getIdPasien() {
        return idPasien;
    }

    public String getNama() {
        return nama;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getTanggalLahir() {
        return tanggalLahir;
    }

    public String getKeluhan() {
        return keluhan;
    }

    // Setter
    public void setIdPasien(int idPasien) {
        this.idPasien = idPasien;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public void setTanggalLahir(String tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan;
    }
}
