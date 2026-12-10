package com.example.war_kitkat

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.war_kitkat.databinding.ItemRiwayatPanenBinding

class PanenAdapter(
    private var list: List<PanenModel>,
    private val onEdit: (PanenModel) -> Unit,
    private val onDelete: (PanenModel) -> Unit
) : RecyclerView.Adapter<PanenAdapter.VH>() {

    inner class VH(val b: ItemRiwayatPanenBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemRiwayatPanenBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        with(holder.b) {
            tvItemTanggal.text = Fmt.tanggal(item.tanggal)
            tvItemNetto.text = "Netto: ${Fmt.kg(item.netto)}"
            tvItemBersih.text = "Terima Bersih: ${Fmt.rupiah(item.pendapatanBersih)}"
            tvItemKasbon.text = "Potongan Kasbon: ${Fmt.rupiah(item.potonganKasbon)}"
            tvItemStatus.text = item.statusKasbon
            if (item.potonganKasbon > 0) {
                tvItemStatus.setBackgroundResource(R.drawable.bg_badge_warn)
                tvItemStatus.setTextColor(Color.parseColor("#E65100"))
            } else {
                tvItemStatus.setBackgroundResource(R.drawable.bg_badge_lunas)
                tvItemStatus.setTextColor(Color.parseColor("#2E7D32"))
            }
            btnEditPanen.setOnClickListener { onEdit(item) }
            btnDeletePanen.setOnClickListener { onDelete(item) }
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<PanenModel>) { list = newList; notifyDataSetChanged() }
}