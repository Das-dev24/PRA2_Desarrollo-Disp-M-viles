package edu.uoc.uocludoteca.model

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

class DataSourceFirebase private constructor() : DataSource() {

    override suspend fun loadModelAsync() {
        GAMES.clear()

        val db = FirebaseFirestore.getInstance()

        //BEGIN-CODE-UOC-3.2
        // Exercise 3: load all the documents of the Game collection
        // sorted by the "name" field and add a ModGame for each document to the GAMES list.
        val snapshot = db.collection(COLLECTION_GAME)
            .orderBy("name")
            .get(Source.SERVER)
            .await()

        for (document in snapshot.documents) {
            GAMES.add(
                ModGame(
                    id = document.getString("id") ?: "",
                    name = document.getString("name") ?: "",
                    players = document.getString("players") ?: "",
                    minutes = document.getLong("minutes")?.toInt() ?: 0,
                    level = document.getLong("level")?.toInt() ?: 0,
                    firebaseId = document.id
                )
            )
        }
        //END-CODE-UOC-3.2
    }

    override suspend fun loadChallengesAsync(gameId: String) {
        val game = getGame(gameId) ?: return

        val db = FirebaseFirestore.getInstance()

        //BEGIN-CODE-UOC-6.2
        // Exercise 6: load the documents of the Challenge collection
        // whose game_id field is equal to the gameId parameter
        // and add a ModChallenge for each document to game.challenges.
        val snapshot = db.collection(COLLECTION_CHALLENGE)
            .whereEqualTo("game_id", gameId)
            .get(Source.SERVER)
            .await()

        game.challenges.clear()
        for (document in snapshot.documents) {
            game.challenges.add(
                ModChallenge(
                    id = document.getString("id") ?: "",
                    name = document.getString("name") ?: "",
                    bValue = readBoolean(document.get("b_value"), document.id),
                    firebaseId = document.id
                )
            )
        }
        //END-CODE-UOC-6.2
    }

    override suspend fun saveChallengesAsync(gameId: String) {
        val game = getGame(gameId) ?: return

        val db = FirebaseFirestore.getInstance()

        //BEGIN-CODE-UOC-7.1
        // Exercise 7: update the b_value field of every challenge in game.challenges
        // using its firebaseId.
        for (challenge in game.challenges) {
            if (challenge.firebaseId.isEmpty()) {
                Log.w(TAG, "Challenge ${challenge.id} of game $gameId has no firebaseId: not saved")
                continue
            }
            db.collection(COLLECTION_CHALLENGE)
                .document(challenge.firebaseId)
                .update("b_value", challenge.bValue)
                .await()
        }
        //END-CODE-UOC-7.1

        //BEGIN-CODE-UOC-7.2
        // Exercise 7: update the level field of the game document.
        if (game.firebaseId.isNotEmpty()) {
            db.collection(COLLECTION_GAME)
                .document(game.firebaseId)
                .update("level", game.level)
                .await()
        } else {
            Log.w(TAG, "Game $gameId has no firebaseId: level not saved")
        }
        //END-CODE-UOC-7.2
    }

    override suspend fun addGameAsync(id: String, name: String, players: String, minutes: Int) {
        val db = FirebaseFirestore.getInstance()

        //BEGIN-CODE-UOC-8.2
        // Exercise 8: add a new document to the Game collection with level = 0,
        // get the identifier of the created document and add the ModGame to GAMES.
        // The app identifies games by their "id" field (getGame), so it must be unique.
        require(GAMES.none { it.id == id }) { "Ya existe un juego con el id $id" }

        val data = hashMapOf(
            "id" to id,
            "name" to name,
            "players" to players,
            "minutes" to minutes,
            "level" to 0
        )
        val documentRef = db.collection(COLLECTION_GAME).add(data).await()

        GAMES.add(ModGame(id, name, players, minutes, 0, documentRef.id))
        // Keep the same order as loadModelAsync (orderBy("name")).
        GAMES.sortBy { it.name }
        //END-CODE-UOC-8.2
    }

    // b_value must be a Firestore boolean. getBoolean() throws a RuntimeException if the
    // field has another type (e.g. the string "false"), so read it defensively and log it.
    private fun readBoolean(value: Any?, documentId: String): Boolean = when (value) {
        is Boolean -> value
        is String -> {
            Log.w(TAG, "Challenge $documentId: b_value is a String, expected Boolean")
            value.equals("true", ignoreCase = true)
        }
        else -> false
    }

    companion object {
        private const val TAG = "DataSourceFirebase"
        const val COLLECTION_GAME = "Game"
        const val COLLECTION_CHALLENGE = "Challenge"

        @Synchronized
        fun getInstance(): DataSource {
            if (instance == null) {
                instance = DataSourceFirebase()
            }
            return instance!!
        }
    }
}
