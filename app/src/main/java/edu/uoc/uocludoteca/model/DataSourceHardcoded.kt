package edu.uoc.uocludoteca.model

class DataSourceHardcoded private constructor() : DataSource() {

    override suspend fun loadModelAsync() {
        GAMES = mutableListOf(
            ModGame("1", "Catacumbes de Vallbona", "1-4 jugadors", 60),
            ModGame("2", "La Ruta de les Espècies", "2-5 jugadors", 90),
            ModGame("3", "Estació Orbital 7", "2-4 jugadors", 45)
        )
    }

    override suspend fun loadChallengesAsync(gameId: String) {
        val game = getGame(gameId) ?: return
        if (game.id == "1") {
            game.challenges = mutableListOf(
                ModChallenge("101", "Guanyar una partida a 4 jugadors"),
                ModChallenge("102", "Completar la campanya en solitari"),
                ModChallenge("103", "Acabar una partida en menys de 45 minuts")
            )
        }
    }

    override suspend fun saveChallengesAsync(gameId: String) {
        recalculate(gameId)
    }

    override suspend fun addGameAsync(id: String, name: String, players: String, minutes: Int) {
        GAMES.add(ModGame(id, name, players, minutes))
    }

    companion object {
        @Synchronized
        fun getInstance(): DataSource {
            if (instance == null) {
                instance = DataSourceHardcoded()
            }
            return instance!!
        }
    }
}
