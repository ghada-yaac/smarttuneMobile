// MainActivity.kt
package com.isetr.smarttune.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.isetr.smarttune.data.SessionManager
import com.isetr.smarttune.databinding.ActivityMainBinding
import com.isetr.smarttune.ui.auth.SignupTypeActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Toujours afficher activity_main en premier
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn) {
            // UTILISATEUR CONNECTÉ
            binding.tvTitle.text = "Bienvenue,\n${sessionManager.username ?: "Utilisateur"} !"
            binding.tvSubtitle.text = "Ta musique t’attend partout, tout le temps."

            binding.btnStart.text = "Découvrir la musique"
            binding.btnStart.setOnClickListener {
                Toast.makeText(this, "Feed en cours de développement", Toast.LENGTH_SHORT).show()
                // Plus tard : ouvrir HomeFragment, Player, etc.
            }

            binding.btnMore.text = "Se déconnecter"
            binding.btnMore.setOnClickListener {
                sessionManager.clearSession()
                recreate() // Recharge MainActivity → affiche version non connectée
            }
        } else {
            // PAS CONNECTÉ → Onboarding
            binding.tvTitle.text = "Votre musique,\nPartout, Toujours"
            binding.tvSubtitle.text = "Écoutez, découvrez et partagez avec une communauté passionnée."

            binding.btnStart.text = "Commencer maintenant"
            binding.btnStart.setOnClickListener {
                startActivity(Intent(this, SignupTypeActivity::class.java))
            }

            binding.btnMore.text = "En savoir plus"
            binding.btnMore.setOnClickListener {
                Toast.makeText(this, "SmartTune – La musique réinventée", Toast.LENGTH_SHORT).show()
            }
        }
    }
}