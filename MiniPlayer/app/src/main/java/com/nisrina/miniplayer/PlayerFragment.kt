package com.nisrina.miniplayer

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment

class PlayerFragment : Fragment(R.layout.activity_player) {
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var seekBar: SeekBar
    private lateinit var tvCurrent: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        seekBar = view.findViewById(R.id.seekBar)
        tvCurrent = view.findViewById(R.id.tvCurrent)
        val tvDurasi = view.findViewById<TextView>(R.id.tvDurasi)

        mediaPlayer = MediaPlayer.create(context, R.raw.lagu).apply {
            tvDurasi.text = formatTime(duration)
            seekBar.max = duration
        }

        view.findViewById<Button>(R.id.btnPlay).setOnClickListener {
            mediaPlayer?.start()
            updateSeekBar()
        }

        view.findViewById<Button>(R.id.btnPause).setOnClickListener { mediaPlayer?.pause() }

        view.findViewById<Button>(R.id.btnStop).setOnClickListener {
            mediaPlayer?.pause()
            mediaPlayer?.seekTo(0)
            seekBar.progress = 0
        }
    }

    private fun updateSeekBar() {
        handler.postDelayed({
            mediaPlayer?.let {
                if (it.isPlaying) {
                    seekBar.progress = it.currentPosition
                    tvCurrent.text = formatTime(it.currentPosition)
                    updateSeekBar()
                }
            }
        }, 500)
    }

    private fun formatTime(ms: Int): String {
        val seconds = (ms / 1000) % 60
        val minutes = ms / 60000
        return "%d:%02d".format(minutes, seconds)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mediaPlayer?.release()
        mediaPlayer = null
        handler.removeCallbacksAndMessages(null)
    }
}