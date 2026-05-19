package com.example.app3.controller

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale
import com.example.app3.R
import com.example.app3.model.Wallet
import com.example.app3.integration.RetrofitClient
import android.content.Intent


class ConversionActivity : AppCompatActivity() {

    private lateinit var spinnerOrigem: Spinner
    private lateinit var spinnerDestino: Spinner
    private lateinit var etValorOriginal: EditText
    private lateinit var btnConverter: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvResultado: TextView
    private lateinit var btnVoltar: ImageButton

    private val moedas = arrayOf("BRL", "USD", "BTC")


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversion)

        spinnerOrigem = findViewById(R.id.spinnerOrigem)
        spinnerDestino = findViewById(R.id.spinnerDestino)
        etValorOriginal = findViewById(R.id.etValorOriginal)
        btnConverter = findViewById(R.id.btnConverter)
        progressBar = findViewById(R.id.progressBar)
        tvResultado = findViewById(R.id.tvResultado)
        btnVoltar = findViewById(R.id.btnVoltar)

        btnVoltar.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, moedas)
        spinnerOrigem.adapter = adapter
        spinnerDestino.adapter = adapter

        btnConverter.setOnClickListener {
            realizarConversao()
        }

    }

    private fun realizarConversao() {
        val origem = spinnerOrigem.selectedItem.toString()
        val destino = spinnerDestino.selectedItem.toString()
        val valorStr = etValorOriginal.text.toString()

        if (origem == destino) {
            Toast.makeText(this, "Selecione moedas diferentes", Toast.LENGTH_SHORT).show()
            return
        }

        val valorOrigem = valorStr.replace(",", ".").toDoubleOrNull()
        if (valorOrigem == null || valorOrigem <= 0) {
            Toast.makeText(this, "Insira um valor válido maior que zero", Toast.LENGTH_SHORT).show()
            return
        }

        val saldoSuficiente = when (origem) {
            "BRL" -> Wallet.saldoBRL >= valorOrigem
            "USD" -> Wallet.saldoUSD >= valorOrigem
            "BTC" -> Wallet.saldoBTC >= valorOrigem
            else -> false
        }

        if (!saldoSuficiente) {
            Toast.makeText(this, "Saldo insuficiente para esta operação", Toast.LENGTH_LONG).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnConverter.isEnabled = false
        tvResultado.text = ""

        lifecycleScope.launch {
            try {
                val cotacoes = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getQuotes("USD-BRL,BTC-BRL")
                }

                val usdBrl = cotacoes["USDBRL"]?.bid?.toDouble() ?: 1.0
                val btcBrl = cotacoes["BTCBRL"]?.bid?.toDouble() ?: 1.0

                val valorEmReais = when (origem) {
                    "BRL" -> valorOrigem
                    "USD" -> valorOrigem * usdBrl
                    "BTC" -> valorOrigem * btcBrl
                    else -> 0.0
                }

                val valorConvertidoDestino = when (destino) {
                    "BRL" -> valorEmReais
                    "USD" -> valorEmReais / usdBrl
                    "BTC" -> valorEmReais / btcBrl
                    else -> 0.0
                }

                when (origem) {
                    "BRL" -> Wallet.saldoBRL -= valorOrigem
                    "USD" -> Wallet.saldoUSD -= valorOrigem
                    "BTC" -> Wallet.saldoBTC -= valorOrigem
                }
                when (destino) {
                    "BRL" -> Wallet.saldoBRL += valorConvertidoDestino
                    "USD" -> Wallet.saldoUSD += valorConvertidoDestino
                    "BTC" -> Wallet.saldoBTC += valorConvertidoDestino
                }

                val formatado = formatarMoeda(destino, valorConvertidoDestino)
                tvResultado.text = "Conversão realizada com sucesso!\nVocê recebeu: $formatado"

            } catch (e: Exception) {
                Toast.makeText(this@ConversionActivity, "Erro ao contatar API", Toast.LENGTH_SHORT).show()
            } finally {
                progressBar.visibility = View.GONE
                btnConverter.isEnabled = true
            }
        }
    }

    private fun formatarMoeda(moeda: String, valor: Double): String {
        return when (moeda) {
            "BRL" -> NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(valor)
            "USD" -> NumberFormat.getCurrencyInstance(Locale.US).format(valor)
            "BTC" -> String.format(Locale.US, "%.6f BTC", valor)
            else -> valor.toString()
        }
    }
}