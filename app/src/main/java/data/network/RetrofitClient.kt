package data.network

import data.network.Service
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitClient {
    private const val BASE_URL = "https://gist.githubusercontent.com/Mozrix/f0ff1d8b8f6d00805f8d4e7c7e6b5ba1/raw/afc9d0ceb50e61892f31a9be50dd2a408046bb03/"

    val instance: Service by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(Service::class.java)
    }
}
