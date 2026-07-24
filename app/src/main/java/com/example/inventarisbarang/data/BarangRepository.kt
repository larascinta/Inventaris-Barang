package com.example.inventarisbarang.data

import android.content.Context
import android.content.SharedPreferences
import com.example.inventarisbarang.model.Barang
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * BarangRepository mengelola operasi CRUD data barang menggunakan SharedPreferences.
 *
 * Analogi: SharedPreferences itu seperti buku catatan kecil yang selalu
 * dibawa di saku — ringan, cepat diakses, dan datanya tetap ada
 * meskipun aplikasi ditutup. Cocok untuk data kecil-menengah.
 *
 * Cara kerja penyimpanan:
 * ┌──────────────┐    Gson     ┌──────────────┐    putString    ┌───────────────────┐
 * │ List<Barang> │ ─────────► │ JSON String  │ ──────────────► │ SharedPreferences │
 * └──────────────┘            └──────────────┘                 └───────────────────┘
 *
 * Cara kerja pembacaan:
 * ┌───────────────────┐   getString   ┌──────────────┐    Gson     ┌──────────────┐
 * │ SharedPreferences │ ────────────► │ JSON String  │ ─────────► │ List<Barang> │
 * └───────────────────┘               └──────────────┘            └──────────────┘
 *
 * Catatan penting:
 * - SharedPreferences menyimpan data dalam format XML di internal storage
 * - Untuk data besar atau relasional, gunakan Room Database
 * - Semua operasi tulis menggunakan apply() (asinkron, tidak memblokir UI)
 *
 * @param context Context Android diperlukan untuk mengakses SharedPreferences
 */
class BarangRepository(context: Context) {

    // === INISIALISASI ===

    /**
     * SharedPreferences dengan nama file "inventaris_prefs".
     * MODE_PRIVATE = hanya aplikasi ini yang bisa mengakses file ini.
     *
     * File fisik tersimpan di: /data/data/com.example.inventarisbarang/shared_prefs/inventaris_prefs.xml
     */
    private val prefs: SharedPreferences =
        context.getSharedPreferences("inventaris_prefs", Context.MODE_PRIVATE)

    /**
     * Gson digunakan untuk serialisasi (objek → JSON) dan
     * deserialisasi (JSON → objek).
     *
     * Contoh serialisasi:
     * Barang(nama="Tas", harga=245000) → {"nama":"Tas","harga":245000.0,...}
     */
    private val gson = Gson()

    /** Key yang digunakan untuk menyimpan daftar barang */
    companion object {
        private const val KEY_DAFTAR = "daftar_barang"
    }

    // === OPERASI READ ===

    /**
     * Mengambil semua data barang dari SharedPreferences.
     *
     * Proses:
     * 1. Baca string JSON dari SharedPreferences menggunakan key "daftar_barang"
     * 2. Jika null (belum ada data), kembalikan data dummy fashion agar tidak kosong
     * 3. Jika ada data, konversi JSON string ke List<Barang> menggunakan Gson
     *
     * @return List<Barang> daftar semua barang
     */
    fun getSemuaBarang(): List<Barang> {
        val json = prefs.getString(KEY_DAFTAR, null)

        // Jika belum ada data tersimpan (pertama kali buka), berikan data dummy fashion
        if (json == null) {
            val dummy = getDummyData()
            simpanSemuaBarang(dummy) // Langsung simpan agar bisa di-edit/hapus
            return dummy
        }

        // TypeToken memberitahu Gson: "Saya ingin List yang isinya objek Barang"
        val type = object : TypeToken<List<Barang>>() {}.type
        return gson.fromJson(json, type)
    }

    /**
     * Menghasilkan data contoh (dummy) bertema Fashion.
     */
    private fun getDummyData(): List<Barang> {
        return listOf(
            Barang(
                id = 1,
                nama = "Jaket Bomber Denim",
                kategori = "Fashion Pria",
                harga = 350000.0,
                stok = 10,
                sku = "JKT-001",
                berat = 0.6,
                deskripsi = "Jaket bomber berbahan denim berkualitas tinggi, cocok untuk gaya kasual sehari-hari."
            ),
            Barang(
                id = 2,
                nama = "Dress Floral Summer",
                kategori = "Fashion Wanita",
                harga = 275000.0,
                stok = 15,
                sku = "DRS-002",
                berat = 0.3,
                deskripsi = "Dress motif bunga yang ringan dan sejuk, sangat nyaman digunakan untuk acara santai di luar ruangan."
            ),
            Barang(
                id = 3,
                nama = "Sneakers Putih Classic",
                kategori = "Sepatu",
                harga = 550000.0,
                stok = 8,
                sku = "SNK-003",
                berat = 0.8,
                deskripsi = "Sepatu sneakers putih dengan desain minimalis dan bahan yang tahan lama."
            ),
            Barang(
                id = 4,
                nama = "Tas Selempang Kulit",
                kategori = "Aksesoris",
                harga = 420000.0,
                stok = 5,
                sku = "BAG-004",
                berat = 0.4,
                deskripsi = "Tas selempang elegan berbahan kulit sintetis premium dengan banyak kompartemen."
            ),
            Barang(
                id = 5,
                nama = "Kemeja Flanel Kotak",
                kategori = "Fashion Pria",
                harga = 195000.0,
                stok = 20,
                sku = "KEM-005",
                berat = 0.4,
                deskripsi = "Kemeja flanel motif kotak-kotak dengan bahan yang lembut dan hangat."
            )
        )
    }

    /**
     * Mengambil satu barang berdasarkan ID.
     */
    fun getBarangById(id: Long): Barang? {
        return getSemuaBarang().find { it.id == id }
    }

    // === OPERASI WRITE ===

    /**
     * Menyimpan seluruh daftar barang ke SharedPreferences.
     */
    private fun simpanSemuaBarang(daftar: List<Barang>) {
        val json = gson.toJson(daftar)
        prefs.edit().putString(KEY_DAFTAR, json).apply()
    }

    /**
     * Menambahkan satu barang baru ke daftar.
     */
    fun tambahBarang(barang: Barang) {
        val daftar = getSemuaBarang().toMutableList()
        daftar.add(barang)
        simpanSemuaBarang(daftar)
    }

    /**
     * Mengupdate data barang yang sudah ada berdasarkan ID.
     */
    fun updateBarang(barang: Barang) {
        val daftar = getSemuaBarang().map {
            if (it.id == barang.id) barang else it
        }
        simpanSemuaBarang(daftar)
    }

    /**
     * Menghapus satu barang berdasarkan ID.
     */
    fun hapusBarang(id: Long) {
        val daftar = getSemuaBarang().filter { it.id != id }
        simpanSemuaBarang(daftar)
    }
}
