import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

data class ExchangeRateResponse(
    val result: String,
    val base_code: String,
    val rates: Map<String, Double>
)

interface CurrencyApiService {
    @GET("v6/latest/{base}")
    fun getRates(@Path("base") base: String): Call<ExchangeRateResponse>
}