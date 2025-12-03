package com.estudo.placar

import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.estudo.placar.databinding.ActivityMainBinding
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var scoreA: Int = 0
    private var scoreB: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fullscreen (sem barra de status / ocupa 100% da tela)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(
                WindowInsetsCompat.Type.statusBars() or
                        WindowInsetsCompat.Type.navigationBars()
            )
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        // ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Restaura estado se girar a tela
        if (savedInstanceState != null) {
            scoreA = savedInstanceState.getInt("scoreA", 0)
            scoreB = savedInstanceState.getInt("scoreB", 0)
        }

        // Configura gestos nos placares
        setupScoreView(binding.tvScoreA, isTeamA = true)
        setupScoreView(binding.tvScoreB, isTeamA = false)

        // Botão central de reset
        binding.btnReset.setOnClickListener {
            scoreA = 0
            scoreB = 0
            updateScores()
        }

        updateScores()
    }

    // Salva os valores antes de destruir a Activity (ex: rotação)
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("scoreA", scoreA)
        outState.putInt("scoreB", scoreB)
    }

    private fun setupScoreView(scoreView: android.widget.TextView, isTeamA: Boolean) {
        val gestureDetector = GestureDetector(
            this,
            ScoreGestureListener(
                onTap = {
                    if (isTeamA) {
                        scoreA++
                    } else {
                        scoreB++
                    }
                    updateScores()
                },
                onSwipeDown = {
                    if (isTeamA) {
                        if (scoreA > 0) scoreA--
                    } else {
                        if (scoreB > 0) scoreB--
                    }
                    updateScores()
                }
            )
        )

        scoreView.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    private fun updateScores() {
        binding.tvScoreA.text = scoreA.toString()
        binding.tvScoreB.text = scoreB.toString()
    }

    /**
     * Detecta:
     * - toque simples (tap) -> onTap()
     * - fling para baixo -> onSwipeDown()
     */
    private class ScoreGestureListener(
        private val onTap: () -> Unit,
        private val onSwipeDown: () -> Unit
    ) : GestureDetector.SimpleOnGestureListener() {

        override fun onDown(e: MotionEvent): Boolean = true

        override fun onSingleTapUp(e: MotionEvent): Boolean {
            onTap()
            return true
        }

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (e1 == null || e2 == null) return false

            val diffX = e2.x - e1.x
            val diffY = e2.y - e1.y

            val SWIPE_THRESHOLD = 100
            val SWIPE_VELOCITY_THRESHOLD = 100

            // Movimento mais vertical que horizontal
            if (abs(diffY) > abs(diffX)
                && abs(diffY) > SWIPE_THRESHOLD
                && abs(velocityY) > SWIPE_VELOCITY_THRESHOLD
            ) {
                if (diffY > 0) {
                    // Swipe para baixo
                    onSwipeDown()
                    return true
                }
            }

            return false
        }
    }
}