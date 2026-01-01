package ma.projet.restclient.repository

import ma.projet.restclient.api.CompteService
import ma.projet.restclient.entities.Compte
import ma.projet.restclient.entities.CompteList
import ma.projet.restclient.config.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CompteRepository(converterType: String) {
    private val compteService: CompteService = RetrofitClient.getClient(converterType).create(CompteService::class.java)
    private val format: String = converterType

    // Méthode pour récupérer tous les comptes
    fun getAllCompte(callback: Callback<List<Compte>>) {
        if (format == "JSON") {
            val call = compteService.getAllCompteJson()
            call.enqueue(callback)
        } else {
            val call = compteService.getAllCompteXml()
            call.enqueue(object : Callback<CompteList> {
                override fun onResponse(call: Call<CompteList>, response: Response<CompteList>) {
                    if (response.isSuccessful && response.body() != null) {
                        // Convertir CompteList en List<Compte>
                        val comptes = response.body()!!.comptes

                        // Utiliser une approche différente pour éviter le NullPointerException
                        // Faire un nouvel appel JSON juste pour obtenir un Call<List<Compte>> valide
                        val jsonCall = compteService.getAllCompteJson()
                        jsonCall.enqueue(object : Callback<List<Compte>> {
                            override fun onResponse(call: Call<List<Compte>>, r: Response<List<Compte>>) {
                                // Ignorer la réponse réelle et utiliser notre liste de comptes XML
                                callback.onResponse(call, Response.success(comptes))
                            }

                            override fun onFailure(call: Call<List<Compte>>, t: Throwable) {
                                // Ne devrait pas être appelé car nous interceptons la réponse
                                callback.onFailure(call, Exception("Failed to process XML response"))
                            }
                        })
                    } else {
                        // Gérer l'erreur en utilisant un appel JSON pour obtenir le bon type
                        val jsonCall = compteService.getAllCompteJson()
                        callback.onFailure(jsonCall, Exception("XML response not successful or body is null"))
                    }
                }

                override fun onFailure(call: Call<CompteList>, t: Throwable) {
                    // Propager l'erreur en utilisant un appel JSON pour obtenir le bon type
                    val jsonCall = compteService.getAllCompteJson()
                    callback.onFailure(jsonCall, t)
                }
            })
        }
    }

    // Méthode pour récupérer un compte par son ID
    fun getCompteById(id: Long, callback: Callback<Compte>) {
        val call = compteService.getCompteById(id)
        call.enqueue(callback)
    }

    // Méthode pour ajouter un compte
    fun addCompte(compte: Compte, callback: Callback<Compte>) {
        val call = compteService.addCompte(compte)
        call.enqueue(callback)
    }

    // Méthode pour mettre à jour un compte
    fun updateCompte(id: Long, compte: Compte, callback: Callback<Compte>) {
        val call = compteService.updateCompte(id, compte)
        call.enqueue(callback)
    }

    // Méthode pour supprimer un compte
    fun deleteCompte(id: Long, callback: Callback<Void>) {
        val call = compteService.deleteCompte(id)
        call.enqueue(callback)
    }
}
