package ma.projet.restclient.api

import ma.projet.restclient.entities.Compte
import ma.projet.restclient.entities.CompteList
import retrofit2.Call
import retrofit2.http.*

interface CompteService {
    // Récupérer tous les comptes en JSON
    @GET("banque/comptes")
    @Headers("Accept: application/json")
    fun getAllCompteJson(): Call<List<Compte>>

    // Récupérer tous les comptes en XML
    @GET("banque/comptes")
    @Headers("Accept: application/xml")
    fun getAllCompteXml(): Call<CompteList>

    // Récupérer un compte par son ID
    @GET("banque/comptes/{id}")
    fun getCompteById(@Path("id") id: Long): Call<Compte>

    // Ajouter un nouveau compte
    @POST("banque/comptes")
    fun addCompte(@Body compte: Compte): Call<Compte>

    // Mettre à jour un compte existant
    @PUT("banque/comptes/{id}")
    fun updateCompte(@Path("id") id: Long, @Body compte: Compte): Call<Compte>

    // Supprimer un compte
    @DELETE("banque/comptes/{id}")
    fun deleteCompte(@Path("id") id: Long): Call<Void>
}
