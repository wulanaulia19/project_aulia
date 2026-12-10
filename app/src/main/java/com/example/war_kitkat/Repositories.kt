package com.example.war_kitkat

import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

data class PanenModel(
    val id: Long, val tanggal: String, val bruto: Double, val tara: Double, val netto: Double,
    val totalKotor: Double, val potonganKasbon: Double, val pendapatanBersih: Double
) {
    val statusKasbon: String get() = if (potonganKasbon > 0) "Potong Kasbon" else "Lunas"
    companion object {
        fun from(o: JSONObject) = PanenModel(
            o.getLong("id"), o.getString("tanggal"), o.getDouble("bruto"), o.getDouble("tara"),
            o.getDouble("netto"), o.getDouble("total_kotor"), o.getDouble("potongan_kasbon"),
            o.getDouble("pendapatan_bersih")
        )
    }
}

data class KasbonModel(
    val id: Long, val tanggal: String, val jumlah: Double, val keterangan: String, val status: String
) {
    companion object {
        fun from(o: JSONObject) = KasbonModel(
            o.getLong("id"), o.getString("tanggal"), o.getDouble("jumlah"),
            o.optString("keterangan", ""), o.optString("status", "Belum Lunas")
        )
    }
}

object UserRepository {
    fun register(nama: String, email: String, username: String, password: String, cb: (Result<Long>) -> Unit) {
        val body = JSONObject().put("nama", nama).put("email", email).put("username", username)
            .put("password_hash", SupabaseClient.sha256(password))
        SupabaseClient.request("POST", "users", body) { r ->
            cb(r.mapCatching { JSONArray(it).getJSONObject(0).getLong("id") })
        }
    }

    fun login(username: String, password: String, cb: (Result<JSONObject?>) -> Unit) {
        val hash = SupabaseClient.sha256(password)
        val path = "users?username=eq.${Uri.encode(username)}&password_hash=eq.$hash&select=id,nama,username&limit=1"
        SupabaseClient.request("GET", path) { r ->
            cb(r.mapCatching {
                val arr = JSONArray(it)
                if (arr.length() == 0) null else arr.getJSONObject(0)
            })
        }
    }
}

object PanenRepository {
    const val HARGA_PER_KG = 2850.0

    fun getAll(userId: Long, cb: (Result<List<PanenModel>>) -> Unit) {
        SupabaseClient.request("GET", "panen?user_id=eq.$userId&order=tanggal.desc,id.desc") { r ->
            cb(r.mapCatching { JSONArray(it).toObjects().map(PanenModel::from) })
        }
    }

    private fun body(tanggal: String, bruto: Double, tara: Double, kasbon: Double): JSONObject {
        val netto = bruto - tara
        val kotor = netto * HARGA_PER_KG
        return JSONObject().put("tanggal", tanggal).put("bruto", bruto).put("tara", tara)
            .put("netto", netto).put("harga_per_kg", HARGA_PER_KG).put("total_kotor", kotor)
            .put("potongan_kasbon", kasbon).put("pendapatan_bersih", kotor - kasbon)
    }

    fun insert(userId: Long, tanggal: String, bruto: Double, tara: Double, kasbon: Double, cb: (Result<PanenModel>) -> Unit) {
        val b = body(tanggal, bruto, tara, kasbon).put("user_id", userId)
        SupabaseClient.request("POST", "panen", b) { r ->
            cb(r.mapCatching { PanenModel.from(JSONArray(it).getJSONObject(0)) })
        }
    }

    fun update(id: Long, tanggal: String, bruto: Double, tara: Double, kasbon: Double, cb: (Result<PanenModel>) -> Unit) {
        SupabaseClient.request("PATCH", "panen?id=eq.$id", body(tanggal, bruto, tara, kasbon)) { r ->
            cb(r.mapCatching { PanenModel.from(JSONArray(it).getJSONObject(0)) })
        }
    }

    fun delete(id: Long, cb: (Result<Unit>) -> Unit) {
        SupabaseClient.request("DELETE", "panen?id=eq.$id") { r -> cb(r.map { }) }
    }
}

object KasbonRepository {
    fun getAll(userId: Long, cb: (Result<List<KasbonModel>>) -> Unit) {
        SupabaseClient.request("GET", "kasbon?user_id=eq.$userId&order=tanggal.desc,id.desc") { r ->
            cb(r.mapCatching { JSONArray(it).toObjects().map(KasbonModel::from) })
        }
    }

    fun insert(userId: Long, tanggal: String, jumlah: Double, ket: String, status: String, cb: (Result<KasbonModel>) -> Unit) {
        val b = JSONObject().put("user_id", userId).put("tanggal", tanggal)
            .put("jumlah", jumlah).put("keterangan", ket).put("status", status)
        SupabaseClient.request("POST", "kasbon", b) { r ->
            cb(r.mapCatching { KasbonModel.from(JSONArray(it).getJSONObject(0)) })
        }
    }

    fun update(id: Long, tanggal: String, jumlah: Double, ket: String, status: String, cb: (Result<KasbonModel>) -> Unit) {
        val b = JSONObject().put("tanggal", tanggal).put("jumlah", jumlah)
            .put("keterangan", ket).put("status", status)
        SupabaseClient.request("PATCH", "kasbon?id=eq.$id", b) { r ->
            cb(r.mapCatching { KasbonModel.from(JSONArray(it).getJSONObject(0)) })
        }
    }

    fun delete(id: Long, cb: (Result<Unit>) -> Unit) {
        SupabaseClient.request("DELETE", "kasbon?id=eq.$id") { r -> cb(r.map { }) }
    }
}