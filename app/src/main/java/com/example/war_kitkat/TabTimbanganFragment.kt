package com.example.war_kitkat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.war_kitkat.databinding.FragmentTabTimbanganBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class TabTimbanganFragment : Fragment() {

    private var _binding: FragmentTabTimbanganBinding? = null
    private val binding get() = _binding!!
    private val hargaSawitPerKg = 2850.0
    private var notaTerakhir = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabTimbanganBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        muatDataTerakhir()

        binding.btnHitungPanen.setOnClickListener {
            hitungDanSimpan()
        }

        binding.btnShareNotaSawit.setOnClickListener {
            if (notaTerakhir.isEmpty()) {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Nota Kosong")
                    .setMessage("Hitung timbangan terlebih dahulu sebelum membagikan nota.")
                    .setPositiveButton("OK", null)
                    .show()
            } else {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, notaTerakhir)
                }
                startActivity(Intent.createChooser(intent, "Bagikan Nota Timbangan via:"))
            }
        }
    }

    private fun hitungDanSimpan() {
        val brutoStr = binding.etBruto.text.toString().trim()
        val taraStr = binding.etTara.text.toString().trim()
        val kasbonStr = binding.etKasbon.text.toString().trim()

        if (brutoStr.isEmpty()) {
            binding.tilBruto.error = "Berat kotor wajib diisi"
            return
        } else {
            binding.tilBruto.error = null
        }

        val bruto = brutoStr.toDoubleOrNull() ?: 0.0
        val tara = taraStr.toDoubleOrNull() ?: 0.0
        val kasbon = kasbonStr.toDoubleOrNull() ?: 0.0
        val netto = bruto - tara

        if (bruto <= 0 || netto < 0) {
            binding.tilBruto.error = "Berat bersih (Netto) tidak boleh negatif"
            return
        }

        binding.btnHitungPanen.isEnabled = false
        PanenRepository.insert(Session.userId(requireContext()), Fmt.today(), bruto, tara, kasbon) { r ->
            if (_binding == null) return@insert
            binding.btnHitungPanen.isEnabled = true
            r.onSuccess { p ->
                requireContext().getSharedPreferences("riwayat_petani", Context.MODE_PRIVATE).edit().apply {
                    putFloat("last_netto", p.netto.toFloat())
                    putFloat("last_kotor", p.totalKotor.toFloat())
                    putFloat("last_bersih", p.pendapatanBersih.toFloat())
                    putFloat("last_kasbon", p.potonganKasbon.toFloat())
                    apply()
                }
                tampilkanKeUI(p.netto, p.totalKotor, p.potonganKasbon, p.pendapatanBersih)
                binding.etBruto.text?.clear(); binding.etTara.text?.clear(); binding.etKasbon.text?.clear()
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Tersimpan ke Database")
                    .setMessage("Timbangan netto ${String.format(Locale.US, "%.1f", p.netto)} Kg berhasil disimpan.")
                    .setPositiveButton("OK", null).show()
            }.onFailure {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Gagal Menyimpan").setMessage(it.message)
                    .setPositiveButton("OK", null).show()
            }
        }
    }
    private fun muatDataTerakhir() {
        val pref = requireContext().getSharedPreferences("riwayat_petani", Context.MODE_PRIVATE)
        val netto = pref.getFloat("last_netto", 0f).toDouble()
        val kotor = pref.getFloat("last_kotor", 0f).toDouble()
        val bersih = pref.getFloat("last_bersih", 0f).toDouble()
        val kasbon = pref.getFloat("last_kasbon", 0f).toDouble()

        if (netto > 0) tampilkanKeUI(netto, kotor, kasbon, bersih)
    }

    private fun tampilkanKeUI(netto: Double, kotor: Double, kasbon: Double, bersih: Double) {
        val formatRp = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        val profilPref = requireContext().getSharedPreferences("profil_petani", Context.MODE_PRIVATE)
        val namaPetani = profilPref.getString("petani_nama", "Wulan Aulia Rahma")

        binding.tvHasilNetto.text = String.format(Locale.US, "%.1f Kg", netto)
        binding.tvPendapatanBersih.text = formatRp.format(bersih)

        notaTerakhir = """
            🌴 *NOTA TIMBANGAN SAWIT - WAR KITKAT*
            • Mitra Petani: $namaPetani
            • Harga Sawit: ${formatRp.format(hargaSawitPerKg)} / Kg
            • Berat Netto: ${String.format(Locale.US, "%.1f", netto)} Kg
            • Total Bruto: ${formatRp.format(kotor)}
            • Potongan Kasbon: ${formatRp.format(kasbon)}
            ----------------------------------------
            *Pendapatan Bersih: ${formatRp.format(bersih)}*
        """.trimIndent()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}