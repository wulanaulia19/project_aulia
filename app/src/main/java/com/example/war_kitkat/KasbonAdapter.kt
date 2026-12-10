package com.example.war_kitkat

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.war_kitkat.databinding.ItemKasbonBinding

class KasbonAdapter(
    private var list: List<KasbonModel>,
    private val onEdit: (KasbonModel) -> Unit,
    private val onDelete: (KasbonModel) -> Unit
) : RecyclerView.Adapter<KasbonAdapter.VH>() {

    inner class VH(val b: ItemKasbonBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemKasbonBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        with(holder.b) {
            tvKasTanggal.text = Fmt.tanggal(item.tanggal)
            tvKasJumlah.text = Fmt.rupiah(item.jumlah)
            tvKasKeterangan.text = item.keterangan.ifBlank { "-" }
            tvKasStatus.text = item.status
            if (item.status == "Lunas") {
                tvKasStatus.setBackgroundResource(R.drawable.bg_badge_lunas)
                tvKasStatus.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                tvKasStatus.setBackgroundResource(R.drawable.bg_badge_warn)
                tvKasStatus.setTextColor(Color.parseColor("#E65100"))
            }
            btnEditKasbon.setOnClickListener { onEdit(item) }
            btnDeleteKasbon.setOnClickListener { onDelete(item) }
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<KasbonModel>) { list = newList; notifyDataSetChanged() }
}