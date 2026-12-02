package edu.uoc.uocludoteca

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import edu.uoc.uocludoteca.data.UserPreferences
import edu.uoc.uocludoteca.databinding.ActivityMainBinding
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
                try {
                    auth.signInWithEmailAndPassword(user, password).await()
                    userPreferences.saveLastEmail(user)
                    startActivity(Intent(this@MainActivity, CollectionActivity::class.java))
                } catch (e: Exception) {
                    Toast.makeText(
                        applicationContext,
                        R.string.authentication_failed,
                        Toast.LENGTH_LONG
                    ).show()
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
                try {
                    auth.createUserWithEmailAndPassword(user, password).await()
                    Toast.makeText(
                        applicationContext,
                        R.string.registration_ok,
                        Toast.LENGTH_LONG
                    ).show()
                } catch (e: Exception) {
                    Toast.makeText(
                        applicationContext,
                        R.string.registration_failed,
                        Toast.LENGTH_LONG
                    ).show()
                }
                //END-CODE-UOC-5.2
            }
        }
    }
}
