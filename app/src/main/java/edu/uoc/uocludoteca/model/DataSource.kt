package edu.uoc.uocludoteca.model

abstract class DataSource protected constructor() {

    enum class DataSourceType {
        HARDCODED, JSON, SQL, FIRESTORE
    }

    var GAMES: MutableList<ModGame> = mutableListOf()

    abstract suspend fun loadModelAsync()

    abstract suspend fun loadChallengesAsync(gameId: String)

    abstract suspend fun saveChallengesAsync(gameId: String)

    abstract suspend fun addGameAsync(id: String, name: String, players: String, minutes: Int)

    fun getGames(): List<ModGame> = GAMES

    fun getGame(gameId: String): ModGame? = GAMES.firstOrNull { it.id == gameId }

    fun getChallenges(gameId: String): List<ModChallenge> = getGame(gameId)?.challenges ?: emptyList()

    fun recalculate(gameId: String): Int {
        val game = getGame(gameId) ?: return 0

        if (game.challenges.isEmpty()) {
            game.level = 0
            return game.level
        }

        var numOk = 0
        for (challenge in game.challenges) {
            when (challenge.type) {
                ModChallenge.ChallengeType.YES_NO -> if (challenge.bValue) numOk++
                ModChallenge.ChallengeType.COUNTER -> if (challenge.actValue >= challenge.maxValue) numOk++
                ModChallenge.ChallengeType.NONE -> {}
            }
        }

        game.level = (numOk.toFloat() / game.challenges.size * 100).toInt()
        return game.level
    }

    companion object {
        internal var instance: DataSource? = null

        fun getInstance(): DataSource {
            return instance ?: throw IllegalStateException(
                "No DataSource has been created. Call DataSourceFactory.getDataSource() first"
            )
        }
    }
}
