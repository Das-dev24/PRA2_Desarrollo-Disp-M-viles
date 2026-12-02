package edu.uoc.uocludoteca

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import edu.uoc.uocludoteca.databinding.ActivityCollectionBinding
import edu.uoc.uocludoteca.viewmodel.CollectionViewModel

class CollectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCollectionBinding
    private lateinit var activityResultLauncher: ActivityResultLauncher<Intent>
    private lateinit var activityResultLauncherAdd: ActivityResultLauncher<Intent>
    private lateinit var localNetworkPermissionLauncher: ActivityResultLauncher<String>

    private val viewModel: CollectionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.loadGames()

        localNetworkPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                refreshCovers()
            }
        }

        //BEGIN-CODE-UOC-4.4
        if (Build.VERSION.SDK_INT >= 37 &&
            checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
        //END-CODE-UOC-4.4

        activityResultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val gameId = result.data?.getStringExtra(EXTRA_GAME_ID)
                if (gameId != null) {
                    viewModel.saveAndRefreshGame(gameId)
                }
            }
        }

        activityResultLauncherAdd = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val id = result.data?.getStringExtra(AddGameActivity.EXTRA_ID) ?: ""
                val name = result.data?.getStringExtra(AddGameActivity.EXTRA_NAME) ?: ""
                val players = result.data?.getStringExtra(AddGameActivity.EXTRA_PLAYERS) ?: ""
                val minutes = result.data?.getIntExtra(AddGameActivity.EXTRA_MINUTES, 0) ?: 0
                viewModel.addGame(id, name, players, minutes)
            }
        }

        //BEGIN-CODE-UOC-8.1
        // Exercise 8: create the click listener of binding.btnAddGame
        // and launch AddGameActivity with activityResultLauncherAdd.
        binding.btnAddGame.setOnClickListener {
            val intent = Intent(this, AddGameActivity::class.java)
            activityResultLauncherAdd.launch(intent)
        }
        //END-CODE-UOC-8.1
    }

    private fun refreshCovers() {
        val fragment = supportFragmentManager.findFragmentById(R.id.fragmentContainerGames) as? GamesFragment
        fragment?.adapter?.notifyDataSetChanged()
    }

    fun openChallenges(gameId: String) {
        val intent = Intent(this, ChallengesActivity::class.java)
        intent.putExtra(EXTRA_GAME_ID, gameId)
        activityResultLauncher.launch(intent)
    }

    companion object {
        const val EXTRA_GAME_ID = "game_id"
    }
}
