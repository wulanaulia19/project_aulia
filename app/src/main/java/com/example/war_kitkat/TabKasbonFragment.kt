package com.example.war_kitkat

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.war_kitkat.databinding.DialogKasbonFormBinding
import com.example.war_kitkat.databinding.FragmentTabKasbonBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TabKasbonFragment : Fragment() {

    private var _binding: FragmentTabKasbonBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: KasbonAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTabKasbonBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = KasbonAdapter(emptyList(), { tampilkanForm(it) }, ::konfirmasiHapus)
        binding.rvKasbon.layoutManager = LinearLayoutManager(requireContext())
        binding.rvKasbon.adapter = adapter
        binding.btnTambahKasbon.setOnClickListener { tampilkanForm(null) }
    }

    override fun onResume() { super.onResume(); muatData() }

    // READ
    private fun muatData() {
        KasbonRepository.getAll(Session.userId(requireContext())) { r ->
            if (_binding == null) return@getAll
            r.onSuccess { list ->
                adapter.updateData(list)
                binding.tvKosongKasbon.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                binding.tvTotalKasbon.text = Fmt.rupiah(list.filter { it.status != "Lunas" }.sumOf { it.jumlah })
            }.onFailure { toast("Gagal memuat: ${it.message}") }
        }
    }

    // CREATE (item == null) / UPDATE
    private fun tampilkanForm(item: KasbonModel?) {
        val f = DialogKasbonFormBinding.inflate(layoutInflater)
        Fmt.bindDatePicker(requireContext(), f.etKasTanggal, item?.tanggal ?: Fmt.today())
        if (item != null) {
            f.etKasJumlah.setText(item.jumlah.toLong().toString())
            f.etKasKeterangan.setText(item.keterangan)
            f.swKasLunas.isChecked = item.status == "Lunas"
        }
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (item == null) "Tambah Kasbon" else "Edit Kasbon")
            .setView(f.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val jumlah = f.etKasJumlah.text.toString().toDoubleOrNull() ?: 0.0
                if (jumlah <= 0) { f.tilKasJumlah.error = "Jumlah wajib diisi (> 0)"; return@setOnClickListener }
                val tgl = f.etKasTanggal.tag as String
                val ket = f.etKasKeterangan.text.toString().trim()
                val status = if (f.swKasLunas.isChecked) "Lunas" else "Belum Lunas"
                val done: (Result<KasbonModel>) -> Unit = { r ->
                    r.onSuccess { dialog.dismiss(); toast("Kasbon tersimpan"); if (_binding != null) muatData() }
                        .onFailure { toast("Gagal menyimpan: ${it.message}") }
                }
                if (item == null) KasbonRepository.insert(Session.userId(requireContext()), tgl, jumlah, ket, status, done)
                else KasbonRepository.update(item.id, tgl, jumlah, ket, status, done)
            }
        }
        dialog.show()
    }

    // DELETE
    private fun konfirmasiHapus(item: KasbonModel) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Kasbon")
            .setMessage("Hapus kasbon ${Fmt.rupiah(item.jumlah)} tanggal ${Fmt.tanggal(item.tanggal)}?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                KasbonRepository.delete(item.id) { r ->
                    r.onSuccess { toast("Kasbon dihapus"); if (_binding != null) muatData() }
                        .onFailure { toast("Gagal hapus: ${it.message}") }
                }
            }.show()
    }

    private fun toast(msg: String) { context?.let { Toast.makeText(it, msg, Toast.LENGTH_SHORT).show() } }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}