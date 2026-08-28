package com.example.currencyconverter

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private var ratesMap: Map<String, Double> = emptyMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etAmount = findViewById<EditText>(R.id.etAmount)
        val spinnerFrom = findViewById<Spinner>(R.id.spinnerFrom)
        val spinnerTo = findViewById<Spinner>(R.id.spinnerTo)
        val btnConvert = findViewById<Button>(R.id.btnConvert)
        val btnSwap = findViewById<Button>(R.id.btnSwap)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        // 1. Initialize Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl("https://open.er-api.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(CurrencyApiService::class.java)

        // 2. Fetch API Data
        apiService.getRates("USD").enqueue(object : Callback<ExchangeRateResponse> {
            override fun onResponse(
                call: Call<ExchangeRateResponse>,
                response: Response<ExchangeRateResponse>
            ) {
                if (response.isSuccessful) {
                    ratesMap = response.body()?.rates ?: emptyMap()

                    // Populate both spinners with available currency codes
                    val currencyList = ratesMap.keys.toList().sorted()
                    val adapter = ArrayAdapter(
                        this@MainActivity,
                        android.R.layout.simple_spinner_dropdown_item,
                        currencyList
                    )
                    spinnerFrom.adapter = adapter
                    spinnerTo.adapter = adapter
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Failed to retrieve rates from server.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(call: Call<ExchangeRateResponse>, t: Throwable) {
                // Network error / Internet disconnected handling
                Toast.makeText(
                    this@MainActivity,
                    "Network error: Please check your internet connection.",
                    Toast.LENGTH_LONG
                ).show()
            }
        })

        // 3. Convert Button Click Listener
        btnConvert.setOnClickListener {
            val amount = etAmount.text.toString().toDoubleOrNull()
            val fromCurrency = spinnerFrom.selectedItem?.toString()
            val toCurrency = spinnerTo.selectedItem?.toString()

            if (amount == null) {
                tvResult.text = "Please enter a valid number"
                return@setOnClickListener
            }

            if (fromCurrency == null || toCurrency == null) {
                tvResult.text = "Rates not loaded yet"
                return@setOnClickListener
            }

            val fromRate = ratesMap[fromCurrency]
            val toRate = ratesMap[toCurrency]

            if (fromRate != null && toRate != null) {
                // Cross-currency conversion calculation based on USD base rate
                val converted = (amount / fromRate) * toRate
                tvResult.text = "%.2f %s".format(converted, toCurrency)
            } else {
                tvResult.text = "Rate not available"
            }
        }

        // 4. Swap Button Click Listener
        btnSwap.setOnClickListener {
            val fromPos = spinnerFrom.selectedItemPosition
            val toPos = spinnerTo.selectedItemPosition

            spinnerFrom.setSelection(toPos)
            spinnerTo.setSelection(fromPos)
        }
    }
}