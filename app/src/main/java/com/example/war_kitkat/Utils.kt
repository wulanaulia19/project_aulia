package com.example.war_kitkat

import android.app.DatePickerDialog
import android.content.Context
import android.widget.EditText
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object Fmt {
    private val idLocale = Locale("in", "ID")
    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val tampil = SimpleDateFormat("dd MMM yyyy", idLocale)

    fun rupiah(v: Double): String = NumberFormat.getCurrencyInstance(idLocale).format(v)
    fun kg(v: Double): String = String.format(Locale.US, "%.1f Kg", v)
    fun today(): String = iso.format(Calendar.getInstance().time)

    fun tanggal(isoDate: String): String = try {
        tampil.format(iso.parse(isoDate)!!)
    } catch (e: Exception) { isoDate }

    fun bindDatePicker(ctx: Context, et: EditText, initialIso: String) {
        fun set(v: String) { et.tag = v; et.setText(tanggal(v)) }
        set(initialIso)
        et.setOnClickListener {
            val cal = Calendar.getInstance()
            try { cal.time = iso.parse(et.tag as String)!! } catch (e: Exception) {}
            DatePickerDialog(ctx, { _, y, m, d ->
                set(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }
    }
}