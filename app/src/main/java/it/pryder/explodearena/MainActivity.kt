package it.pryder.explodearena

import android.app.Activity
import android.media.AudioManager
import android.os.Bundle

class MainActivity : Activity() {
    private lateinit var game: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC   // i tasti volume regolano il gioco
        game = GameView(this)
        setContentView(game)
    }

    override fun onPause() { super.onPause(); game.pause() }
    override fun onResume() { super.onResume(); game.resume() }

    override fun onDestroy() { game.release(); super.onDestroy() }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (!game.onBack()) super.onBackPressed()
    }
}
