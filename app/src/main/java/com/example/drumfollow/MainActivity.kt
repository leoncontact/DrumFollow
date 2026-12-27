package com.example.drumfollow

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface

class MainActivity : Activity() {

    private var bpm = 100
    private var isPlaying = false
    private var beat = 0
    private var volume = 70

    private val handler = Handler(Looper.getMainLooper())
    private var toneGenerator: ToneGenerator? = null

    private lateinit var bpmText: TextView
    private lateinit var beatText: TextView
    private lateinit var playButton: Button
    private lateinit var volumeText: TextView

    private val backgroundColor = Color.rgb(18, 18, 28)
    private val cardColor = Color.rgb(35, 35, 50)
    private val accentColor = Color.rgb(0, 210, 160)
    private val textColor = Color.WHITE

    private val metronomeRunnable = object : Runnable {
        override fun run() {
            if (!isPlaying) return

            beat++
            if (beat > 4) beat = 1

            playBeatSound()
            updateBeatDisplay()

            val interval = 60000L / bpm
            handler.postDelayed(this, interval)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, volume)

        createInterface()
    }

    private fun createInterface() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER
        root.setPadding(32, 32, 32, 32)
        root.setBackgroundColor(backgroundColor)

        val title = TextView(this)
        title.text = "DRUMFOLLOW"
        title.textSize = 30f
        title.setTextColor(accentColor)
        title.typeface = Typeface.DEFAULT_BOLD
        title.gravity = Gravity.CENTER

        root.addView(
            title,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                100
            )
        )

        val subtitle = TextView(this)
        subtitle.text = "METRÔNOMO • MUSIC FOLLOWER"
        subtitle.textSize = 13f
        subtitle.setTextColor(Color.LTGRAY)
        subtitle.gravity = Gravity.CENTER

        root.addView(
            subtitle,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                50
            )
        )

        val bpmCard = LinearLayout(this)
        bpmCard.orientation = LinearLayout.VERTICAL
        bpmCard.gravity = Gravity.CENTER
        bpmCard.setBackgroundColor(cardColor)
        bpmCard.setPadding(20, 30, 20, 30)

        val bpmLabel = TextView(this)
        bpmLabel.text = "TEMPO"
        bpmLabel.textSize = 16f
        bpmLabel.setTextColor(Color.LTGRAY)
        bpmLabel.gravity = Gravity.CENTER

        bpmCard.addView(bpmLabel)

        bpmText = TextView(this)
        bpmText.text = bpm.toString()
        bpmText.textSize = 64f
        bpmText.setTextColor(accentColor)
        bpmText.typeface = Typeface.DEFAULT_BOLD
        bpmText.gravity = Gravity.CENTER

        bpmCard.addView(bpmText)

        val bpmButtons = LinearLayout(this)
        bpmButtons.gravity = Gravity.CENTER

        val minusButton = createButton("-")
        minusButton.setOnClickListener {
            if (bpm > 30) {
                bpm--
                updateBpm()
            }
        }

        val plusButton = createButton("+")
        plusButton.setOnClickListener {
            if (bpm < 300) {
                bpm++
                updateBpm()
            }
        }

        bpmButtons.addView(minusButton)
        bpmButtons.addView(plusButton)

        bpmCard.addView(bpmButtons)

        root.addView(
            bpmCard,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                280
            )
        )

        beatText = TextView(this)
        beatText.text = "●  ○  ○  ○"
        beatText.textSize = 32f
        beatText.setTextColor(accentColor)
        beatText.gravity = Gravity.CENTER

        root.addView(
            beatText,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                100
            )
        )

        playButton = createButton("▶  INICIAR")
        playButton.textSize = 20f
        playButton.setBackgroundColor(accentColor)
        playButton.setTextColor(Color.BLACK)

        playButton.setOnClickListener {
            togglePlayback()
        }

        root.addView(
            playButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                80
            )
        )

        volumeText = TextView(this)
        volumeText.text = "VOLUME: $volume%"
        volumeText.setTextColor(Color.LTGRAY)
        volumeText.textSize = 16f
        volumeText.gravity = Gravity.CENTER

        root.addView(
            volumeText,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                50
            )
        )

        val volumeBar = SeekBar(this)
        volumeBar.max = 100
        volumeBar.progress = volume

        volumeBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    volume = progress
                    volumeText.text = "VOLUME: $volume%"
                    updateToneGenerator()
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}

                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            }
        )

        root.addView(volumeBar)

        val footer = TextView(this)
        footer.text = "DRUMFOLLOW • VERSÃO 1.0"
        footer.textSize = 12f
        footer.setTextColor(Color.GRAY)
        footer.gravity = Gravity.CENTER

        root.addView(
            footer,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                70
            )
        )

        setContentView(root)
    }

    private fun createButton(text: String): Button {
        val button = Button(this)
        button.text = text
        button.textSize = 24f
        button.setTextColor(textColor)
        button.setBackgroundColor(cardColor)

        val params = LinearLayout.LayoutParams(
            140,
            70
        )

        params.setMargins(12, 12, 12, 12)
        button.layoutParams = params

        return button
    }

    private fun updateBpm() {
        bpmText.text = bpm.toString()
    }

    private fun togglePlayback() {
        if (isPlaying) {
            stopMetronome()
        } else {
            startMetronome()
        }
    }

    private fun startMetronome() {
        isPlaying = true
        beat = 0
        playButton.text = "⏸  PAUSAR"
        handler.removeCallbacks(metronomeRunnable)
        metronomeRunnable.run()
    }

    private fun stopMetronome() {
        isPlaying = false
        handler.removeCallbacks(metronomeRunnable)
        playButton.text = "▶  INICIAR"
        beatText.text = "○  ○  ○  ○"
    }

    private fun playBeatSound() {
        val currentVolume = volume.coerceIn(0, 100)

        if (currentVolume == 0) return

        val tone = if (beat == 1) {
            ToneGenerator.TONE_PROP_BEEP2
        } else {
            ToneGenerator.TONE_PROP_BEEP
        }

        toneGenerator?.startTone(tone, 100)
    }

    private fun updateBeatDisplay() {
        val display = StringBuilder()

        for (i in 1..4) {
            if (i == beat) {
                display.append("●")
            } else {
                display.append("○")
            }

            if (i < 4) {
                display.append("  ")
            }
        }

        beatText.text = display.toString()
    }

    private fun updateToneGenerator() {
        toneGenerator?.release()

        val audioVolume = if (volume == 0) 0 else volume.coerceIn(1, 100)

        toneGenerator = ToneGenerator(
            AudioManager.STREAM_MUSIC,
            audioVolume
        )
    }

    override fun onDestroy() {
        handler.removeCallbacks(metronomeRunnable)
        toneGenerator?.release()
        toneGenerator = null
        super.onDestroy()
    }
}