package com.example.war_kitkat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.war_kitkat.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        muatRingkasanDashboard()

        // Klik kartu layanan -> Pindah otomatis ke Tab Bawah "Panen & Kasbon"
        binding.cardMenuTimbangan.setOnClickListener {
            pindahKeTabPanen()
        }

        binding.cardMenuKasbon.setOnClickListener {
            pindahKeTabPanen()
        }

        binding.btnWeb.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }
        binding.cardMenuKasbon.setOnClickListener {
            PanenFragment.initialTab = 2
            pindahKeTabPanen()
        }
        binding.btnQrNota.setOnClickListener {
            startActivity(Intent(requireContext(), QrNotaActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        muatRingkasanDashboard()
    }

    private fun muatRingkasanDashboard() {
        val ctx = requireContext()
        val profilPref = ctx.getSharedPreferences("profil_petani", Context.MODE_PRIVATE)
        val riwayatPref = ctx.getSharedPreferences("riwayat_petani", Context.MODE_PRIVATE)

        val nama = Session.nama(ctx)
        val netto = riwayatPref.getFloat("last_netto", 0f).toDouble()
        val kasbon = riwayatPref.getFloat("last_kasbon", 0f).toDouble()
        val formatRp = NumberFormat.getCurrencyInstance(Locale("in", "ID"))

        binding.tvSapaanPetani.text = "Halo, $nama"
        binding.tvDashNetto.text = String.format(Locale.US, "%.1f Kg", netto)
        binding.tvDashKasbon.text = formatRp.format(kasbon)

        val uid = Session.userId(ctx)
        PanenRepository.getAll(uid) { r ->
            r.onSuccess { list ->
                val b = _binding ?: return@onSuccess
                b.tvDashNetto.text = Fmt.kg(list.firstOrNull()?.netto ?: 0.0)
            }
        }
        KasbonRepository.getAll(uid) { r ->
            r.onSuccess { list ->
                val b = _binding ?: return@onSuccess
                b.tvDashKasbon.text = Fmt.rupiah(list.filter { it.status != "Lunas" }.sumOf { it.jumlah })
            }
        }
    }

    private fun pindahKeTabPanen() {
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav_view)
        bottomNav?.selectedItemId = R.id.nav_product
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}