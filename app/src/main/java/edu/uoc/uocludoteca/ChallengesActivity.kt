package edu.uoc.uocludoteca

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import edu.uoc.uocludoteca.databinding.ActivityChallengesBinding
import edu.uoc.uocludoteca.model.DataSource
import edu.uoc.uocludoteca.net.ImageLoader
import edu.uoc.uocludoteca.viewmodel.ChallengesViewModel
import kotlinx.coroutines.launch

class ChallengesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChallengesBinding

    val viewModel: ChallengesViewModel by viewModels()

    var gameId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChallengesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gameId = intent.getStringExtra(CollectionActivity.EXTRA_GAME_ID) ?: ""

        binding.iconGameChallenge.setImageResource(coverResource(gameId))

        lifecycleScope.launch {
            val bitmap = ImageLoader.load(ImageLoader.coverUrl(gameId))
            if (bitmap != null) {
                binding.iconGameChallenge.setImageBitmap(bitmap)
            }
        }

        val game = DataSource.getInstance().getGame(gameId)
        if (game != null) {
            binding.challengeTitle.text = game.name
        }

        viewModel.loadChallenges(gameId)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.level.collect { level ->
                    binding.tvProgress.text = getString(R.string.percentage, level)
                    if (level == 100) {
                        play(R.raw.cheer)
                    }
                }
            }
        }

        binding.btnExit.setOnClickListener {
            val returnIntent = Intent()
            returnIntent.putExtra(CollectionActivity.EXTRA_GAME_ID, gameId)
            setResult(RESULT_OK, returnIntent)
            finish()
        }
    }

    private fun coverResource(gameId: String): Int = when (gameId) {
        "1" -> R.drawable.game_cover_1
        "2" -> R.drawable.game_cover_2
        "3" -> R.drawable.game_cover_3
        else -> R.drawable.game_cover_default
    }

    private fun play(resource: Int) {
        val mediaPlayer = MediaPlayer.create(this, resource)
        mediaPlayer.setOnCompletionListener { it.release() }
        mediaPlayer.start()
    }
}
