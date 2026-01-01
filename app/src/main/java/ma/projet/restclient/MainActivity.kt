package ma.projet.restclient

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import ma.projet.restclient.adapter.CompteAdapter
import ma.projet.restclient.entities.Compte
import ma.projet.restclient.repository.CompteRepository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar

class MainActivity : AppCompatActivity(), CompteAdapter.OnDeleteClickListener, CompteAdapter.OnUpdateClickListener {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CompteAdapter
    private lateinit var formatGroup: RadioGroup
    private lateinit var addbtn: FloatingActionButton
    private var currentFormat = "JSON"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        setupFormatSelection()
        setupAddButton()

        loadData(currentFormat)
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        formatGroup = findViewById(R.id.formatGroup)
        addbtn = findViewById(R.id.fabAdd)
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = CompteAdapter(this, this)
        recyclerView.adapter = adapter
    }

    private fun setupFormatSelection() {
        formatGroup.setOnCheckedChangeListener { _, checkedId ->
            currentFormat = if (checkedId == R.id.radioJson) "JSON" else "XML"
            loadData(currentFormat)
        }
    }

    private fun setupAddButton() {
        addbtn.setOnClickListener { showAddCompteDialog() }
    }

    private fun showAddCompteDialog() {
        val builder = AlertDialog.Builder(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_compte, null)

        val etSolde = dialogView.findViewById<EditText>(R.id.etSolde)
        val typeGroup = dialogView.findViewById<RadioGroup>(R.id.typeGroup)

        builder.setView(dialogView)
            .setTitle("Ajouter un compte")
            .setPositiveButton("Ajouter") { _, _ ->
                val solde = etSolde.text.toString()
                val type = if (typeGroup.checkedRadioButtonId == R.id.radioCourant) "COURANT" else "EPARGNE"

                val formattedDate = getCurrentDateFormatted()
                val compte = Compte(null, solde.toDouble(), type, formattedDate)
                addCompte(compte)
            }
            .setNegativeButton("Annuler", null)

        builder.create().show()
    }

    private fun getCurrentDateFormatted(): String {
        val calendar = Calendar.getInstance()
        val formatter = SimpleDateFormat("yyyy-MM-dd")
        return formatter.format(calendar.time)
    }

    private fun addCompte(compte: Compte) {
        val compteRepository = CompteRepository(currentFormat)
        compteRepository.addCompte(compte, object : Callback<Compte> {
            override fun onResponse(call: Call<Compte>, response: Response<Compte>) {
                if (response.isSuccessful) {
                    showToast("Compte ajouté")
                    loadData(currentFormat)
                }
            }

            override fun onFailure(call: Call<Compte>, t: Throwable) {
                showToast("Erreur lors de l'ajout")
            }
        })
    }

    private fun loadData(format: String) {
        val compteRepository = CompteRepository(format)
        compteRepository.getAllCompte(object : Callback<List<Compte>> {
            override fun onResponse(call: Call<List<Compte>>, response: Response<List<Compte>>) {
                if (response.isSuccessful && response.body() != null) {
                    val comptes = response.body()!!
                    // Pas besoin de runOnUiThread car le callback est déjà sur le thread principal
                    adapter.updateData(comptes)
                }
            }

            override fun onFailure(call: Call<List<Compte>>, t: Throwable) {
                showToast("Erreur: ${t.message}")
            }
        })
    }

    override fun onUpdateClick(compte: Compte) {
        showUpdateCompteDialog(compte)
    }

    private fun showUpdateCompteDialog(compte: Compte) {
        val builder = AlertDialog.Builder(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_compte, null)

        val etSolde = dialogView.findViewById<EditText>(R.id.etSolde)
        val typeGroup = dialogView.findViewById<RadioGroup>(R.id.typeGroup)
        etSolde.setText(compte.solde.toString())

        when {
            compte.type.equals("COURANT", ignoreCase = true) -> typeGroup.check(R.id.radioCourant)
            compte.type.equals("EPARGNE", ignoreCase = true) -> typeGroup.check(R.id.radioEpargne)
        }

        builder.setView(dialogView)
            .setTitle("Modifier un compte")
            .setPositiveButton("Modifier") { _, _ ->
                val solde = etSolde.text.toString()
                val type = if (typeGroup.checkedRadioButtonId == R.id.radioCourant) "COURANT" else "EPARGNE"
                compte.solde = solde.toDouble()
                compte.type = type
                updateCompte(compte)
            }
            .setNegativeButton("Annuler", null)

        builder.create().show()
    }

    private fun updateCompte(compte: Compte) {
        val compteRepository = CompteRepository(currentFormat)
        compteRepository.updateCompte(compte.id!!, compte, object : Callback<Compte> {
            override fun onResponse(call: Call<Compte>, response: Response<Compte>) {
                if (response.isSuccessful) {
                    showToast("Compte modifié")
                    loadData(currentFormat)
                }
            }

            override fun onFailure(call: Call<Compte>, t: Throwable) {
                showToast("Erreur lors de la modification")
            }
        })
    }

    override fun onDeleteClick(compte: Compte) {
        showDeleteConfirmationDialog(compte)
    }

    private fun showDeleteConfirmationDialog(compte: Compte) {
        AlertDialog.Builder(this)
            .setTitle("Confirmation")
            .setMessage("Voulez-vous vraiment supprimer ce compte ?")
            .setPositiveButton("Oui") { _, _ -> deleteCompte(compte) }
            .setNegativeButton("Non", null)
            .show()
    }

    private fun deleteCompte(compte: Compte) {
        val compteRepository = CompteRepository(currentFormat)
        compteRepository.deleteCompte(compte.id!!, object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    showToast("Compte supprimé")
                    loadData(currentFormat)
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                showToast("Erreur lors de la suppression")
            }
        })
    }

    private fun showToast(message: String) {
        // Pas besoin de runOnUiThread car nous sommes déjà sur le thread principal
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
