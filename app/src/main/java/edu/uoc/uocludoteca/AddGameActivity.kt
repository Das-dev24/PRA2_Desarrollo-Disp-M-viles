package edu.uoc.uocludoteca

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import edu.uoc.uocludoteca.databinding.ActivityAddGameBinding

class AddGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddGameBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnOk.setOnClickListener {
            val id = binding.edGameId.text.toString()
            val name = binding.edGameName.text.toString()

            if (id.isEmpty() || name.isEmpty()) {
                Toast.makeText(applicationContext, R.string.add_game_error, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val returnIntent = Intent()
            returnIntent.putExtra(EXTRA_ID, id)
            returnIntent.putExtra(EXTRA_NAME, name)
            returnIntent.putExtra(EXTRA_PLAYERS, binding.edGamePlayers.text.toString())
            returnIntent.putExtra(
                EXTRA_MINUTES,
                binding.edGameMinutes.text.toString().toIntOrNull() ?: 0
            )
            setResult(Activity.RESULT_OK, returnIntent)
            finish()
        }
    }

    companion object {
        const val EXTRA_ID = "id"
        const val EXTRA_NAME = "name"
        const val EXTRA_PLAYERS = "players"
        const val EXTRA_MINUTES = "minutes"
    }
}
