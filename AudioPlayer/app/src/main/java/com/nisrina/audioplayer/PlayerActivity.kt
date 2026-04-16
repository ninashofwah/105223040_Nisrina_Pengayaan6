package com.nisrina.audioplayer

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class PlayerActivity : AppCompatActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var seekBar: SeekBar
    private lateinit var tvCurrent: TextView
    private lateinit var tvDurasi: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        seekBar = findViewById(R.id.seekBar)
        tvCurrent = findViewById(R.id.tvCurrent)
        tvDurasi = findViewById(R.id.tvDurasi)

        setupMediaPlayer()

        findViewById<Button>(R.id.btnPlay).setOnClickListener {
            mediaPlayer?.start()
            updateSeekBar()
        }

        findViewById<Button>(R.id.btnPause).setOnClickListener {
            mediaPlayer?.pause()
        }

        findViewById<Button>(R.id.btnStop).setOnClickListener {
            resetPlayer()
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) mediaPlayer?.seekTo(progress)
                tvCurrent.text = formatWaktu(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
    }

    private fun setupMediaPlayer() {
        mediaPlayer = MediaPlayer.create(this, R.raw.test)
        mediaPlayer?.let {
            seekBar.max = it.duration
            tvDurasi.text = formatWaktu(it.duration)
        }
        mediaPlayer?.setOnCompletionListener { resetPlayer() }
    }

    private fun updateSeekBar() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                seekBar.progress = it.currentPosition
                tvCurrent.text = formatWaktu(it.currentPosition)
                handler.postDelayed({ updateSeekBar() }, 500)
            }
        }
    }

    private fun resetPlayer() {
        mediaPlayer?.pause()
        mediaPlayer?.seekTo(0)
        seekBar.progress = 0
        tvCurrent.text = "0:00"
        handler.removeCallbacksAndMessages(null)
    }

    private fun formatWaktu(ms: Int): String {
        val detik = (ms / 1000) % 60
        val menit = ms / 60000
        return "%d:%02d".format(menit, detik)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        handler.removeCallbacksAndMessages(null)
    }
}