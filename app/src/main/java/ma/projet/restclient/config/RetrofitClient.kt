package ma.projet.restclient.config

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.simplexml.SimpleXmlConverterFactory

object RetrofitClient {
    private var retrofit: Retrofit? = null
    private var currentFormat: String? = null
    private const val BASE_URL = "http://10.0.2.2:8082/"

    fun getClient(converterType: String): Retrofit {
        // Vérifier si le Retrofit existant peut être réutilisé
        if (retrofit == null || converterType != currentFormat) {
            currentFormat = converterType
            val builder = Retrofit.Builder()
                .baseUrl(BASE_URL)

            // Ajouter le convertisseur approprié en fonction du type demandé
            when (converterType) {
                "JSON" -> builder.addConverterFactory(GsonConverterFactory.create())
                "XML" -> builder.addConverterFactory(SimpleXmlConverterFactory.createNonStrict())
            }

            retrofit = builder.build()
        }
        return retrofit!!
    }
}
