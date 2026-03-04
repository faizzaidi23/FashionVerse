
data class UserProfile(
    val userId:String="",
    val name:String="",
    val phone: String="",
    val address: String="",

    val profileImageUrl: String=""

    // email is not stored here
    // email comes directly from AuthState.Authenticated which gets if from the Firebase Auth
    // storing it here would create duplication and inconsistency
)