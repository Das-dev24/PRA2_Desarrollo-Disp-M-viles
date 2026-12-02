package edu.uoc.uocludoteca.model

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
                    bValue = document.getBoolean("b_value") ?: false,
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
            if (challenge.firebaseId.isEmpty()) continue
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
        }
        //END-CODE-UOC-7.2
    }

    override suspend fun addGameAsync(id: String, name: String, players: String, minutes: Int) {
        val db = FirebaseFirestore.getInstance()

        //BEGIN-CODE-UOC-8.2
        // Exercise 8: add a new document to the Game collection with level = 0,
        // get the identifier of the created document and add the ModGame to GAMES.
        val data = hashMapOf(
            "id" to id,
            "name" to name,
            "players" to players,
            "minutes" to minutes,
            "level" to 0
        )
        val documentRef = db.collection(COLLECTION_GAME).add(data).await()

        GAMES.add(ModGame(id, name, players, minutes, 0, documentRef.id))
        //END-CODE-UOC-8.2
    }

    companion object {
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
