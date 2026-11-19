package com.example.war_kitkat

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.war_kitkat.databinding.FragmentTabRiwayatBinding
import com.google.android.material.chip.Chip

class TabRiwayatFragment : Fragment() {

    private var _binding: FragmentTabRiwayatBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: RiwayatPanenAdapter
    private var semuaData = mutableListOf<RiwayatPanenModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        muatDaftarRiwayat()

        adapter = RiwayatPanenAdapter(semuaData) { item ->
            Toast.makeText(
                requireContext(),
                "Transaksi ${item.tanggal} (${item.statusKasbon})",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.rvRiwayatPanen.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRiwayatPanen.adapter = adapter

        // Listener Filter ChipGroup (Materi Pertemuan 10)
        binding.chipGroupFilterPanen.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedId = checkedIds.firstOrNull()
            if (selectedId != null) {
                val chip = group.findViewById<Chip>(selectedId)
                val filterText = chip.text.toString()

                val hasilFilter = when (filterText) {
                    "Lunas" -> semuaData.filter { it.statusKasbon == "Lunas" }
                    "Potong Kasbon" -> semuaData.filter { it.statusKasbon == "Potong Kasbon" }
                    else -> semuaData
                }
                adapter.updateData(hasilFilter)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        muatDaftarRiwayat()
        if (::adapter.isInitialized) {
            adapter.updateData(semuaData)
        }
    }

    private fun muatDaftarRiwayat() {
        semuaData.clear()

        // Ambil transaksi terakhir yang baru saja dihitung petani dari SharedPreferences
        val pref = requireContext().getSharedPreferences("riwayat_petani", Context.MODE_PRIVATE)
        val lastNetto = pref.getFloat("last_netto", 0f).toDouble()
        val lastKotor = pref.getFloat("last_kotor", 0f).toDouble()
        val lastKasbon = pref.getFloat("last_kasbon", 0f).toDouble()
        val lastBersih = pref.getFloat("last_bersih", 0f).toDouble()

        if (lastNetto > 0) {
            val status = if (lastKasbon > 0) "Potong Kasbon" else "Lunas"
            semuaData.add(
                RiwayatPanenModel(
                    "Hari Ini (Terbaru)",
                    lastNetto,
                    lastKotor,
                    lastKasbon,
                    lastBersih,
                    status
                )
            )
        }

        // Contoh riwayat transaksi historis petani (F06 SKPL)
        semuaData.add(RiwayatPanenModel("12 Nov 2026", 1180.0, 3363000.0, 363000.0, 3000000.0, "Potong Kasbon"))
        semuaData.add(RiwayatPanenModel("02 Nov 2026", 950.0, 2707500.0, 0.0, 2707500.0, "Lunas"))
        semuaData.add(RiwayatPanenModel("21 Okt 2026", 1420.0, 4047000.0, 500000.0, 3547000.0, "Potong Kasbon"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}