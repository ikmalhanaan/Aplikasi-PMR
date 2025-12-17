package com.ikmal.xirplb_12_ikmalhanaanzikri_pmr;

import java.io.Serializable;
import java.util.Objects;

public class Task implements Serializable {
    private int id;
    private String nama;
    private String kelas;
    private String sakit;
    private String obat;
    private String tindakan;
    private String status;

    // Konstruktor default
    public Task() {
    }

    // Konstruktor dengan parameter
    public Task(String nama, String kelas, String sakit, String obat, String tindakan, String status) {
        this.nama = nama;
        this.kelas = kelas;
        this.sakit = sakit;
        this.obat = obat;
        this.tindakan = tindakan;
        this.status = status;
    }

    // Konstruktor dengan ID
    public Task(int id, String nama, String kelas, String sakit, String obat, String tindakan, String status) {
        this.id = id;
        this.nama = nama;
        this.kelas = kelas;
        this.sakit = sakit;
        this.obat = obat;
        this.tindakan = tindakan;
        this.status = status;
    }

    // Getter dan Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama;
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public String getSakit() {
        return sakit;
    }

    public void setSakit(String sakit) {
        this.sakit = sakit;
    }

    public String getObat() {
        return obat;
    }

    public void setObat(String obat) {
        this.obat = obat;
    }

    public String getTindakan() {
        return tindakan;
    }

    public void setTindakan(String tindakan) {
        this.tindakan = tindakan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    // Override toString() untuk debugging
    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", nama='" + nama + '\'' +
                ", kelas='" + kelas + '\'' +
                ", sakit='" + sakit + '\'' +
                ", obat='" + obat + '\'' +
                ", tindakan='" + tindakan + '\'' +
                ", status='" + status + '\'' +
                '}';
    }

    // Override equals() dan hashCode() untuk perbandingan objek
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return id == task.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}