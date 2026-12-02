package edu.uoc.uocludoteca.model

data class ModChallenge(
    val id: String,
    val name: String,
    val type: ChallengeType = ChallengeType.YES_NO,
    var actValue: Int = 0,
    var maxValue: Int = 1,
    var bValue: Boolean = false,
    var firebaseId: String = ""
) {
    enum class ChallengeType {
        NONE, YES_NO, COUNTER
    }
}
