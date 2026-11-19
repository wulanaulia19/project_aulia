package com.example.war_kitkat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.war_kitkat.databinding.ActivityPetaniSawitBinding
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class PetaniSawitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPetaniSawitBinding
    private val hargaSawitPerKg = 2850.0
    private var ringkasanNotaTerakhir = ""

    private lateinit var panenAdapter: RiwayatPanenAdapter
    private val semuaDataPanen = mutableListOf<RiwayatPanenModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPetaniSawitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarPetani.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // 1. Setup RecyclerView Riwayat Panen (Materi Pertemuan 11)
        setupRecyclerView()

        // 2. Muat data timbangan terakhir dari SharedPreferences (F06 SKPL)
        loadRiwayatTerakhir()

        // 3. Setup Filter ChipGroup (Materi Pertemuan 10)
        setupChipFilter()

        // 4. Tombol Hitung & Simpan
        binding.btnHitungPanen.setOnClickListener {
            prosesPerhitunganTimbangan()
        }

        // 5. Tombol Bagikan Nota via Android Sharesheet
        binding.btnShareNotaSawit.setOnClickListener {
            if (ringkasanNotaTerakhir.isEmpty()) {
                showAlert("Nota Kosong", "Silakan lakukan perhitungan timbangan terlebih dahulu sebelum membagikan nota.")
            } else {
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, ringkasanNotaTerakhir)
                    type = "text/plain"
                }
                startActivity(Intent.createChooser(shareIntent, "Bagikan Nota Timbangan Sawit via:"))
            }
        }
    }

    private fun setupRecyclerView() {
        isiDataRiwayat()
        panenAdapter = RiwayatPanenAdapter(semuaDataPanen) { item ->
            Toast.makeText(
                this,
                "Riwayat ${item.tanggal} • Netto: ${item.nettoKg} Kg (${item.statusKasbon})",
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.rvRiwayatPanen.layoutManager = LinearLayoutManager(this)
        binding.rvRiwayatPanen.adapter = panenAdapter
    }

    private fun isiDataRiwayat() {
        semuaDataPanen.clear()
        val pref = getSharedPreferences("riwayat_petani", Context.MODE_PRIVATE)
        val netto = pref.getFloat("last_netto", 0f).toDouble()
        val kotor = pref.getFloat("last_kotor", 0f).toDouble()
        val bersih = pref.getFloat("last_bersih", 0f).toDouble()
        val kasbon = pref.getFloat("last_kasbon", 0f).toDouble()

        if (netto > 0) {
            val status = if (kasbon > 0) "Potong Kasbon" else "Lunas"
            semuaDataPanen.add(
                RiwayatPanenModel("Hari Ini (Terbaru)", netto, kotor, kasbon, bersih, status)
            )
        }

        // Data riwayat historis petani (F06 SKPL)
        semuaDataPanen.add(RiwayatPanenModel("12 Nov 2026", 1180.0, 3363000.0, 363000.0, 3000000.0, "Potong Kasbon"))
        semuaDataPanen.add(RiwayatPanenModel("02 Nov 2026", 950.0, 2707500.0, 0.0, 2707500.0, "Lunas"))
        semuaDataPanen.add(RiwayatPanenModel("21 Okt 2026", 1420.0, 4047000.0, 500000.0, 3547000.0, "Potong Kasbon"))
    }

    private fun setupChipFilter() {
        binding.chipGroupFilterPanen.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedId = checkedIds.firstOrNull()
            if (selectedId != null) {
                val chip = group.findViewById<Chip>(selectedId)
                val filterLabel = chip.text.toString()

                val hasilFilter = when (filterLabel) {
                    "Lunas" -> semuaDataPanen.filter { it.statusKasbon == "Lunas" }
                    "Potong Kasbon" -> semuaDataPanen.filter { it.statusKasbon == "Potong Kasbon" }
                    else -> semuaDataPanen
                }
                panenAdapter.updateData(hasilFilter)
            }
        }
    }

    private fun prosesPerhitunganTimbangan() {
        val brutoStr = binding.etBruto.text.toString().trim()
        val taraStr = binding.etTara.text.toString().trim()
        val kasbonStr = binding.etKasbon.text.toString().trim()

        // Validasi 1: Error langsung di TextInputLayout
        if (brutoStr.isEmpty()) {
            binding.tilBruto.error = "Berat Kotor (Bruto) wajib diisi!"
            return
        } else {
            binding.tilBruto.error = null
        }

        val bruto = brutoStr.toDoubleOrNull() ?: 0.0
        val tara = if (taraStr.isEmpty()) 0.0 else (taraStr.toDoubleOrNull() ?: 0.0)
        val kasbon = if (kasbonStr.isEmpty()) 0.0 else (kasbonStr.toDoubleOrNull() ?: 0.0)

        // Validasi 2: Sesuai UC07 SKPL (Menolak jika hasil bersih bernilai negatif)
        val netto = bruto - tara
        if (bruto <= 0 || netto < 0) {
            binding.tilBruto.error = "Berat bersih (Netto) tidak boleh negatif atau nol!"
            return
        }

        val totalKotor = netto * hargaSawitPerKg
        val pendapatanBersih = totalKotor - kasbon

        val pref = getSharedPreferences("riwayat_petani", Context.MODE_PRIVATE)
        pref.edit().apply {
            putFloat("last_netto", netto.toFloat())
            putFloat("last_kotor", totalKotor.toFloat())
            putFloat("last_bersih", pendapatanBersih.toFloat())
            putFloat("last_kasbon", kasbon.toFloat())
            apply()
        }

        tampilkanHasilKeUI(netto, totalKotor, kasbon, pendapatanBersih)

        // Segarkan list RecyclerView agar transaksi terbaru langsung muncul di urutan atas
        isiDataRiwayat()
        binding.chipSemua.isChecked = true
        panenAdapter.updateData(semuaDataPanen)

        MaterialAlertDialogBuilder(this)
            .setTitle("Perhitungan Berhasil")
            .setMessage("Data timbangan berhasil dikalkulasi dan ditambahkan ke riwayat petani.")
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun loadRiwayatTerakhir() {
        val pref = getSharedPreferences("riwayat_petani", Context.MODE_PRIVATE)
        val netto = pref.getFloat("last_netto", 0f).toDouble()
        val kotor = pref.getFloat("last_kotor", 0f).toDouble()
        val bersih = pref.getFloat("last_bersih", 0f).toDouble()
        val kasbon = pref.getFloat("last_kasbon", 0f).toDouble()

        if (netto > 0) {
            tampilkanHasilKeUI(netto, kotor, kasbon, bersih)
        }
    }

    private fun tampilkanHasilKeUI(netto: Double, totalKotor: Double, kasbon: Double, pendapatanBersih: Double) {
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        val profilPref = getSharedPreferences("profil_petani", Context.MODE_PRIVATE)
        val namaPetani = profilPref.getString("petani_nama", "Wulan Aulia Rahma") ?: "Wulan Aulia Rahma"
        val wilayahPetani = profilPref.getString("petani_wilayah", "Blok A Rumbai, Pekanbaru") ?: "Blok A Rumbai, Pekanbaru"

        binding.tvHasilNetto.text = String.format(Locale.US, "%.1f Kg", netto)
        binding.tvHasilKotor.text = formatRupiah.format(totalKotor)
        binding.tvPendapatanBersih.text = formatRupiah.format(pendapatanBersih)

        ringkasanNotaTerakhir = """
            🌴 *NOTA TIMBANGAN SAWIT - WAR KITKAT PETANI*
            • Mitra Petani: $namaPetani
            • Wilayah Kebun: $wilayahPetani
            ----------------------------------------
            • Harga Sawit Harian: ${formatRupiah.format(hargaSawitPerKg)} / Kg
            • Berat Bersih (Netto): ${String.format(Locale.US, "%.1f", netto)} Kg
            • Total Bruto Sawit: ${formatRupiah.format(totalKotor)}
            • Potongan Kasbon: ${formatRupiah.format(kasbon)}
            ----------------------------------------
            *Pendapatan Bersih Diterima: ${formatRupiah.format(pendapatanBersih)}*
        """.trimIndent()
    }

    private fun showAlert(title: String, message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Perbaiki") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}