package com.example.war_kitkat

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.example.war_kitkat.databinding.ActivityQrNotaBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

class QrNotaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQrNotaBinding
    private var cameraProvider: ProcessCameraProvider? = null
    private var sudahTerbaca = false

    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
    )

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCamera()
            else Toast.makeText(this, "Izin kamera diperlukan", Toast.LENGTH_SHORT).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQrNotaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setNavigationOnClickListener { finish() }

        muatNota()

        binding.btnScan.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) startCamera()
            else permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Ambil data panen terbaru dari Supabase, lalu jadikan QR
    private fun muatNota() {
        PanenRepository.getAll(Session.userId(this)) { r ->
            if (isDestroyed) return@getAll
            r.onSuccess { list ->
                val p = list.firstOrNull()
                if (p == null) {
                    binding.tvNota.text = "Belum ada data panen"
                    return@onSuccess
                }
                val nota = """
                    NOTA WAR KITKAT
                    Petani: ${Session.nama(this)}
                    Tanggal: ${Fmt.tanggal(p.tanggal)}
                    Netto: ${Fmt.kg(p.netto)}
                    Kasbon: ${Fmt.rupiah(p.potonganKasbon)}
                    Bersih: ${Fmt.rupiah(p.pendapatanBersih)}
                """.trimIndent()
                binding.tvNota.text = nota
                binding.ivQrCode.setImageBitmap(createQR(nota))
            }.onFailure { binding.tvNota.text = "Gagal memuat data panen" }
        }
    }

    private fun createQR(text: String): Bitmap {
        val size = 500
        val matrix = QRCodeWriter().encode(
            text, BarcodeFormat.QR_CODE, size, size,
            mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
        )
        val pixels = IntArray(size * size) {
            if (matrix.get(it % size, it / size)) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.RGB_565)
    }

    private fun startCamera() {
        sudahTerbaca = false
        binding.boxScan.visibility = View.VISIBLE
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()
            cameraProvider = provider
            val preview = Preview.Builder().build()
            preview.setSurfaceProvider(binding.previewView.surfaceProvider)
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analysis.setAnalyzer(ContextCompat.getMainExecutor(this)) { analyze(it) }
            provider.unbindAll()
            provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
        }, ContextCompat.getMainExecutor(this))
    }

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    private fun analyze(proxy: ImageProxy) {
        val media = proxy.image
        if (media == null || sudahTerbaca) {
            proxy.close()
            return
        }
        val image = InputImage.fromMediaImage(media, proxy.imageInfo.rotationDegrees)
        scanner.process(image)
            .addOnSuccessListener { codes ->
                val hasil = codes.firstOrNull()?.rawValue
                if (hasil != null && !sudahTerbaca) tampilkanHasil(hasil)
            }
            .addOnCompleteListener { proxy.close() }
    }

    private fun tampilkanHasil(hasil: String) {
        sudahTerbaca = true
        cameraProvider?.unbindAll()
        binding.boxScan.visibility = View.GONE
        val judul = if (hasil.startsWith("NOTA WAR KITKAT")) "Nota Terbaca" else "Bukan Nota WAR KitKat"
        MaterialAlertDialogBuilder(this).setTitle(judul).setMessage(hasil)
            .setPositiveButton("OK", null).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        scanner.close()
    }
}