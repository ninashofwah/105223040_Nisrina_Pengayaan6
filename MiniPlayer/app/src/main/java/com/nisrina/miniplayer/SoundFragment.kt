package com.nisrina.miniplayer

import android.media.SoundPool
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment

class SoundFragment : Fragment(R.layout.activity_game_sound) {
    private var soundPool: SoundPool? = null
    private var soundIds = IntArray(3)
    private var isLoaded = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        soundPool = SoundPool.Builder().setMaxStreams(5).build()
        soundIds[0] = soundPool!!.load(context, R.raw.shoot, 1)
        soundIds[1] = soundPool!!.load(context, R.raw.boom, 1)
        soundIds[2] = soundPool!!.load(context, R.raw.coin, 1)

        soundPool?.setOnLoadCompleteListener { _, _, _ -> isLoaded = true }

        view.findViewById<Button>(R.id.btnShoot).setOnClickListener { play(soundIds[0]) }
        view.findViewById<Button>(R.id.btnBoom).setOnClickListener { play(soundIds[1]) }
        view.findViewById<Button>(R.id.btnCoin).setOnClickListener { play(soundIds[2]) }
    }

    private fun play(id: Int) {
        if (isLoaded) soundPool?.play(id, 1f, 1f, 1, 0, 1f)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        soundPool?.release()
        soundPool = null
    }
}