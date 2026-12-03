package edu.uoc.uocludoteca

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import edu.uoc.uocludoteca.data.UserPreferences
import edu.uoc.uocludoteca.databinding.ActivityMainBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var userPreferences: UserPreferences
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userPreferences = UserPreferences(applicationContext)

        lifecycleScope.launch {
            val email = userPreferences.lastEmail.first()
            if (email.isNotEmpty()) {
                binding.edUserName.setText(email)
            }
        }

        binding.btnLogin.setOnClickListener {
            val user = binding.edUserName.text.toString()
            val password = binding.edPasswd.text.toString()

            if (user.isEmpty() || password.isEmpty()) {
                Toast.makeText(applicationContext, R.string.login_error, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                //BEGIN-CODE-UOC-5.1
                // Exercise 5: replace this local validation with Firebase Authentication.
                // If the authentication succeeds, save the e-mail with
                // userPreferences.saveLastEmail(user) and open CollectionActivity.
                // If it fails, show a Toast with R.string.authentication_failed.
                setButtonsEnabled(false)
                try {
                    auth.signInWithEmailAndPassword(user, password).await()
                    userPreferences.saveLastEmail(user)
                    startActivity(Intent(this@MainActivity, CollectionActivity::class.java))
                } catch (e: CancellationException) {
                    // The activity is being destroyed: do not show any error, just propagate it.
                    throw e
                } catch (e: FirebaseException) {
                    // Generic message for the user; only the error type goes to the log
                    // (never the password).
                    Log.w(TAG, "Sign-in failed: ${e.javaClass.simpleName}")
                    Toast.makeText(
                        applicationContext,
                        R.string.authentication_failed,
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    setButtonsEnabled(true)
                }
                //END-CODE-UOC-5.1
            }
        }

        binding.btnRegister.setOnClickListener {
            val user = binding.edUserName.text.toString()
            val password = binding.edPasswd.text.toString()

            lifecycleScope.launch {
                //BEGIN-CODE-UOC-5.2
                // Exercise 5: register a new user with Firebase Authentication
                // and show a Toast with the result of the operation.
                if (user.isEmpty() || password.isEmpty()) {
                    Toast.makeText(applicationContext, R.string.login_error, Toast.LENGTH_LONG).show()
                    return@launch
                }
                setButtonsEnabled(false)
                try {
                    auth.createUserWithEmailAndPassword(user, password).await()
                    // createUserWithEmailAndPassword also signs the new user in. Close that
                    // session so the user has to log in explicitly, as with existing users.
                    auth.signOut()
                    Toast.makeText(
                        applicationContext,
                        R.string.registration_ok,
                        Toast.LENGTH_LONG
                    ).show()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: FirebaseException) {
                    Log.w(TAG, "Registration failed: ${e.javaClass.simpleName}")
                    Toast.makeText(
                        applicationContext,
                        R.string.registration_failed,
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    setButtonsEnabled(true)
                }
                //END-CODE-UOC-5.2
            }
        }
    }

    // Avoids launching the same request twice while waiting for Firebase.
    private fun setButtonsEnabled(enabled: Boolean) {
        binding.btnLogin.isEnabled = enabled
        binding.btnRegister.isEnabled = enabled
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
