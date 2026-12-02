package edu.uoc.uocludoteca.model

data class ModGame(
    val id: String,
    val name: String,
    val players: String = "",
    val minutes: Int = 0,
    var level: Int = 0,
    var firebaseId: String = ""
) {
    var challenges: MutableList<ModChallenge> = mutableListOf()
}
