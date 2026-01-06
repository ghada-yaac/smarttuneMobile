package com.isetr.smarttune.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.isetr.smarttune.databinding.ActivitySignupUserBinding
import com.isetr.smarttune.ui.MainActivity
import com.isetr.smarttune.viewModel.AuthUiState
import com.isetr.smarttune.viewModel.AuthViewModel
import kotlinx.coroutines.launch

class SignupUserActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupUserBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnCreateAccount.setOnClickListener {
            if (!validateForm()) return@setOnClickListener

            viewModel.registerUser(
                username = binding.etUsername.text.toString().trim(),
                nom = binding.etNom.text.toString().trim(),
                prenom = binding.etPrenom.text.toString().trim(),
                email = binding.etEmail.text.toString().trim(),
                password = binding.etPassword.text.toString()
            )
        }

        binding.tvLogin.setOnClickListener { finish() }

        observeViewModel()
    }

    private fun validateForm(): Boolean {
        val username = binding.etUsername.text.toString().trim()
        val nom = binding.etNom.text.toString().trim()
        val prenom = binding.etPrenom.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        when {
            username.isBlank() -> showError("Nom d'utilisateur requis")
            nom.isBlank() -> showError("Nom requis")
            prenom.isBlank() -> showError("Prénom requis")
            email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> showError("Email invalide")
            password.length < 8 -> showError("Mot de passe trop court (8 caractères minimum)")
            !password.matches(Regex(".*[A-Z].*")) -> showError("Mot de passe : au moins 1 majuscule")
            !password.matches(Regex(".*[a-z].*")) -> showError("Mot de passe : au moins 1 minuscule")
            !password.matches(Regex(".*[0-9].*")) -> showError("Mot de passe : au moins 1 chiffre")
            !password.matches(Regex(".*[^A-Za-z0-9].*")) -> showError("Mot de passe : au moins 1 caractère spécial")
            password != confirmPassword -> showError("Les mots de passe ne correspondent pas")
            else -> return true
        }
        return false
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is AuthUiState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.btnCreateAccount.isEnabled = false
                            binding.tvError.visibility = View.GONE
                        }
                        is AuthUiState.SuccessUser -> {
                            Toast.makeText(this@SignupUserActivity, "Compte créé avec succès !", Toast.LENGTH_LONG).show()
                            startActivity(Intent(this@SignupUserActivity, MainActivity::class.java))
                            finish()
                        }
                        is AuthUiState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnCreateAccount.isEnabled = true
                            showError(state.message)
                        }
                        else -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnCreateAccount.isEnabled = true
                        }
                    }
                }
            }
        }
    }
}