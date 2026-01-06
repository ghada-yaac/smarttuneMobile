package com.isetr.smarttune.data

import android.content.Context
import com.isetr.smarttune.data.SessionManager
import com.isetr.smarttune.data.RetrofitClient
import com.isetr.smarttune.data.ArtistRegistrationRequest
import com.isetr.smarttune.data.LoginRequest
import com.isetr.smarttune.data.UserRegistrationRequest
import com.isetr.smarttune.data.ArtistRequest
import com.isetr.smarttune.data.User
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class AuthRepository(context: Context) {

    private val sessionManager = SessionManager(context.applicationContext)
    private val api = RetrofitClient.getAuthApi()

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!
                Result.success(user)
            } else {
                val error = response.errorBody()?.string() ?: "Erreur inconnue"
                Result.failure(Exception("Connexion échouée : $error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerUser(
        username: String,
        nom: String?,
        prenom: String?,
        email: String,
        password: String
    ): Result<User> {
        return try {
            val request = UserRegistrationRequest(
                username = username,
                nom = nom,
                prenom = prenom,
                email = email,
                password = password
            )
            val response = api.registerUser(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Inscription échouée"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerArtist(
        username: String,
        nom: String,
        prenom: String,
        email: String,
        numTel: String?,
        age: Int,
        genre: String, // "H" ou "F"
        password: String,
        bio: String,
        pdfFile: File
    ): Result<ArtistRequest> {
        return try {
            val pdfPart = MultipartBody.Part.createFormData(
                "pdf",
                pdfFile.name,
                pdfFile.asRequestBody("application/pdf".toMediaTypeOrNull())
            )

            val response = api.registerArtist(
                username = username.toRequestBody("text/plain".toMediaTypeOrNull()),
                nom = nom.toRequestBody("text/plain".toMediaTypeOrNull()),
                prenom = prenom.toRequestBody("text/plain".toMediaTypeOrNull()),
                email = email.toRequestBody("text/plain".toMediaTypeOrNull()),
                numTel = numTel?.toRequestBody("text/plain".toMediaTypeOrNull()),
                age = age.toString().toRequestBody("text/plain".toMediaTypeOrNull()),
                genre = genre.toRequestBody("text/plain".toMediaTypeOrNull()),
                password = password.toRequestBody("text/plain".toMediaTypeOrNull()),
                bio = bio.toRequestBody("text/plain".toMediaTypeOrNull()),
                pdf = pdfPart
            )

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val error = response.errorBody()?.string() ?: "Erreur serveur"
                Result.failure(Exception("Demande artiste refusée : $error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}