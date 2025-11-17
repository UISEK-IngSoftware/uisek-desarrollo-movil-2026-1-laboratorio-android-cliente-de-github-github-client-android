package ec.edu.uisek.githubclient

import android.os.Build // nueva línea implementada
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ec.edu.uisek.githubclient.databinding.ActivityRepoFormBinding
import ec.edu.uisek.githubclient.models.Repo
import ec.edu.uisek.githubclient.models.RepoRequest
import ec.edu.uisek.githubclient.services.GithubApiService // nueva línea implementada
import ec.edu.uisek.githubclient.services.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RepoForm : AppCompatActivity() {
    private lateinit var binding: ActivityRepoFormBinding
    private val apiService: GithubApiService = RetrofitClient.gitHubApiService // nueva línea implementada
    private var repoToEdit: Repo? = null // nueva línea implementada

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRepoFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // -------------------------
        // RECIBIR REPO DESDE MAIN
        // -------------------------
        repoToEdit = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // nueva línea implementada
            intent.getSerializableExtra("EXTRA_REPO", Repo::class.java) // nueva línea implementada
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("EXTRA_REPO") as? Repo // nueva línea implementada
        }

        // -------------------------
        // CONFIGURAR MODO EDITAR / CREAR
        // -------------------------
        if (repoToEdit != null) {
            prepareEditMode(repoToEdit!!) // nueva línea implementada
        } else {
            prepareCreateMode() // nueva línea implementada
        }

        binding.cancelButton.setOnClickListener { finish() }
    }

    // -------------------------
    // MODO EDICIÓN
    // -------------------------
    private fun prepareEditMode(repo: Repo) { // nueva función implementada
        supportActionBar?.title = "Editar Repositorio" // nueva línea implementada
        binding.saveButton.text = "Actualizar" // nueva línea implementada

        // Cargar datos existentes
        binding.repoNameInput.setText(repo.name) // nueva línea implementada
        binding.repoDescriptionInput.setText(repo.description) // nueva línea implementada

        // El botón actualizar llama a handleUpdate()
        binding.saveButton.setOnClickListener { handleUpdate(repo) } // nueva línea implementada
    }

    // -------------------------
    // MODO CREACIÓN
    // -------------------------
    private fun prepareCreateMode() { // nueva función implementada
        supportActionBar?.title = "Nuevo Repositorio" // nueva línea implementada
        binding.saveButton.text = "Crear" // nueva línea implementada
        binding.saveButton.setOnClickListener { createRepo() } // nueva línea implementada
    }

    // -------------------------
    // ACTUALIZAR REPOSITORIO
    // -------------------------
    private fun handleUpdate(originalRepo: Repo) { // nueva función implementada
        if (!validateForm()) return

        val newName = binding.repoNameInput.text.toString().trim() // nueva línea implementada
        val newDescription = binding.repoDescriptionInput.text.toString().trim() // nueva línea implementada
        val repoRequest = RepoRequest(newName, newDescription) // nueva línea implementada

        apiService.updateRepo(
            originalRepo.owner.login, // nueva línea implementada
            originalRepo.name, // nueva línea implementada
            repoRequest // nueva línea implementada
        ).enqueue(object : Callback<Repo> { // nueva línea implementada

            override fun onResponse(call: Call<Repo>, response: Response<Repo>) {
                if (response.isSuccessful) {
                    showMessage("Repositorio actualizado exitosamente") // nueva línea implementada
                    finish() // nueva línea implementada
                } else {
                    showMessage("Error al actualizar: ${response.code()}") // nueva línea implementada
                    Log.e("RepoForm", "Error: ${response.errorBody()?.string()}") // nueva línea implementada
                }
            }

            override fun onFailure(call: Call<Repo>, t: Throwable) {
                showMessage("Fallo de conexión al actualizar: ${t.message}") // nueva línea implementada
            }
        })
    }

    // -------------------------
    // CREAR REPOSITORIO (YA EXISTÍA)
    // -------------------------
    private fun createRepo() {
        if (!validateForm()) {
            return
        }
        val repoName = binding.repoNameInput.text.toString().trim()
        val repoDescription = binding.repoDescriptionInput.text.toString().trim()

        val repoRequest = RepoRequest(repoName, repoDescription)
        val apiService = RetrofitClient.gitHubApiService
        val call = apiService.addRepo(repoRequest)

        call.enqueue(object: Callback<Repo> {
            override fun onResponse(call: Call<Repo>, response: Response<Repo>) {
                if (response.isSuccessful) {
                    showMessage("Repositorio creado exitosamente")
                    finish()
                } else {
                    val errorMessage = when (response.code()) {
                        401 -> "No Autorizado"
                        403 -> "Prohibido"
                        404 -> "No Encontrado"
                        else -> "Error ${response.code()}"
                    }
                    showMessage("Error: $errorMessage")
                }
            }

            override fun onFailure(call: Call<Repo>, t: Throwable) {
                val errorMsg = "Error al crear el repositorio: ${t.message}"
                Log.e("RepoForm", errorMsg, t)
                showMessage(errorMsg)
            }
        })
    }

    private fun validateForm(): Boolean {
        val repoName = binding.repoNameInput.text.toString()
        if (repoName.isBlank()) {
            binding.repoNameInput.error = "El nombre del repositorio es requerido"
            return false
        }
        if (repoName.contains(" ")) {
            binding.repoNameInput.error = "El nombre del repositorio no puede contener espacios"
            return false
        }
        binding.repoNameInput.error = null
        return true

    }

    private fun showMessage (message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}