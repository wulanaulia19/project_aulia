package com.example.war_kitkat

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.war_kitkat.databinding.DialogPanenFormBinding
import com.example.war_kitkat.databinding.FragmentTabRiwayatBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TabRiwayatFragment : Fragment() {

    private var _binding: FragmentTabRiwayatBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: PanenAdapter
    private var semuaData = listOf<PanenModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTabRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = PanenAdapter(emptyList(), ::tampilkanFormEdit, ::konfirmasiHapus)
        binding.rvRiwayatPanen.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRiwayatPanen.adapter = adapter
        binding.chipGroupFilterPanen.setOnCheckedStateChangeListener { _, _ -> terapkanFilter() }
    }

    override fun onResume() { super.onResume(); muatData() }

    // READ
    private fun muatData() {
        PanenRepository.getAll(Session.userId(requireContext())) { r ->
            if (_binding == null) return@getAll
            r.onSuccess { semuaData = it; terapkanFilter() }
                .onFailure { toast("Gagal memuat: ${it.message}") }
        }
    }

    private fun terapkanFilter() {
        if (_binding == null) return
        val hasil = when (binding.chipGroupFilterPanen.checkedChipId) {
            R.id.chipLunas -> semuaData.filter { it.potonganKasbon <= 0 }
            R.id.chipPotongKasbon -> semuaData.filter { it.potonganKasbon > 0 }
            else -> semuaData
        }
        adapter.updateData(hasil)
        binding.tvKosongPanen.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    // UPDATE
    private fun tampilkanFormEdit(item: PanenModel) {
        val f = DialogPanenFormBinding.inflate(layoutInflater)
        Fmt.bindDatePicker(requireContext(), f.etFormTanggal, item.tanggal)
        f.etFormBruto.setText(item.bruto.toString())
        f.etFormTara.setText(item.tara.toString())
        f.etFormKasbon.setText(item.potonganKasbon.toLong().toString())

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Riwayat Panen")
            .setView(f.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val bruto = f.etFormBruto.text.toString().toDoubleOrNull() ?: 0.0
                val tara = f.etFormTara.text.toString().toDoubleOrNull() ?: 0.0
                val kasbon = f.etFormKasbon.text.toString().toDoubleOrNull() ?: 0.0
                if (bruto <= 0 || bruto - tara < 0) {
                    f.tilFormBruto.error = "Bruto wajib > 0 dan Netto tidak boleh negatif"
                    return@setOnClickListener
                }
                PanenRepository.update(item.id, f.etFormTanggal.tag as String, bruto, tara, kasbon) { r ->
                    r.onSuccess { dialog.dismiss(); toast("Data berhasil diperbarui"); if (_binding != null) muatData() }
                        .onFailure { toast("Gagal update: ${it.message}") }
                }
            }
        }
        dialog.show()
    }

    // DELETE
    private fun konfirmasiHapus(item: PanenModel) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Riwayat")
            .setMessage("Hapus data panen tanggal ${Fmt.tanggal(item.tanggal)} (${Fmt.kg(item.netto)})?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                PanenRepository.delete(item.id) { r ->
                    r.onSuccess { toast("Data dihapus"); if (_binding != null) muatData() }
                        .onFailure { toast("Gagal hapus: ${it.message}") }
                }
            }.show()
    }

    private fun toast(msg: String) { context?.let { Toast.makeText(it, msg, Toast.LENGTH_SHORT).show() } }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}