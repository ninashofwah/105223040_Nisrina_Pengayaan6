package com.nisrina.voicememo

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.io.IOException

class VoiceMemoActivity : AppCompatActivity() {

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var outputFile: String = ""
    private var isRecording = false

    companion object {
        const val REQUEST_MIC = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_voice_memo)

        outputFile = "${externalCacheDir?.absolutePath}/rekaman_memo.mp4"

        val btnRekam = findViewById<Button>(R.id.btnRekam)
        val btnPutar = findViewById<Button>(R.id.btnPutar)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_MIC
            )
        }

        btnRekam.setOnClickListener {
            if (!isRecording) {
                if (mulaiRekam()) {
                    tvStatus.text = "Sedang merekam..."
                    btnRekam.text = "Stop Rekam"
                }
            } else {
                hentiRekam()
                tvStatus.text = "Rekaman selesai. Tekan Putar untuk mendengarkan."
                btnRekam.text = "Mulai Rekam"
            }
        }

        btnPutar.setOnClickListener {
            val file = File(outputFile)
            if (file.exists() && file.length() > 0) {
                putarHasilRekaman()
            } else {
                Toast.makeText(this, "Belum ada rekaman atau file kosong.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun mulaiRekam(): Boolean {
        return try {
            recorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outputFile)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(128000)
                prepare()
                start()
            }
            isRecording = true
            true
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal menyiapkan rekaman", Toast.LENGTH_SHORT).show()
            false
        }
    }

    private fun hentiRekam() {
        try {
            recorder?.apply {
                stop()
                reset()
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            recorder = null
            isRecording = false
        }
    }

    private fun putarHasilRekaman() {
        try {
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(outputFile)
                prepare()
                start()
                setOnCompletionListener {
                    release()
                    Toast.makeText(this@VoiceMemoActivity, "Selesai memutar", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal memutar rekaman", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_MIC) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Izin Mikrofon Diberikan", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Izin Ditolak. Aplikasi tidak bisa merekam.", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        recorder?.release()
        player?.release()
    }
}