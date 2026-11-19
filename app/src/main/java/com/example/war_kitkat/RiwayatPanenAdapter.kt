package com.example.war_kitkat

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.war_kitkat.databinding.ItemRiwayatPanenBinding
import java.text.NumberFormat
import java.util.Locale

class RiwayatPanenAdapter(
    private var listPanen: List<RiwayatPanenModel>,
    private val onItemClick: (RiwayatPanenModel) -> Unit
) : RecyclerView.Adapter<RiwayatPanenAdapter.PanenViewHolder>() {

    inner class PanenViewHolder(val binding: ItemRiwayatPanenBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanenViewHolder {
        val binding = ItemRiwayatPanenBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PanenViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PanenViewHolder, position: Int) {
        val item = listPanen[position]
        val formatRp = NumberFormat.getCurrencyInstance(Locale("in", "ID"))

        with(holder.binding) {
            tvItemTanggal.text = item.tanggal
            tvItemNetto.text = String.format(Locale.US, "Netto: %.1f Kg", item.nettoKg)
            tvItemBersih.text = "Terima Bersih: ${formatRp.format(item.pendapatanBersih)}"
            tvItemKasbon.text = "Potongan Kasbon: ${formatRp.format(item.potonganKasbon)}"
            tvItemStatus.text = item.statusKasbon

            if (item.statusKasbon == "Potong Kasbon") {
                tvItemStatus.setBackgroundColor(Color.parseColor("#FFF3E0"))
                tvItemStatus.setTextColor(Color.parseColor("#E65100"))
            } else {
                tvItemStatus.setBackgroundColor(Color.parseColor("#E8F5E9"))
                tvItemStatus.setTextColor(Color.parseColor("#2E7D32"))
            }

            root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun getItemCount(): Int = listPanen.size

    fun updateData(newList: List<RiwayatPanenModel>) {
        listPanen = newList
        notifyDataSetChanged()
    }
}