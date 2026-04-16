package com.nisrina.miniplayer

import android.media.MediaRecorder
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import java.io.File

class RecorderFragment : Fragment(R.layout.activity_voice_memo) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private lateinit var path: String
    private var isRecording = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        path = "${requireContext().externalCacheDir?.absolutePath}/mini_record.mp4"

        val btnRekam = view.findViewById<Button>(R.id.btnRekam)
        val btnPutar = view.findViewById<Button>(R.id.btnPutar)

        btnRekam.setOnClickListener {
            if (!isRecording) {
                recorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    setOutputFile(path)
                    prepare()
                    start()
                }
                isRecording = true
                btnRekam.text = "STOP REKAM"
            } else {
                recorder?.stop()
                recorder?.release()
                recorder = null
                isRecording = false
                btnRekam.text = "MULAI REKAM"
            }
        }

        btnPutar.setOnClickListener {
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        recorder?.release()
        player?.release()
    }
}