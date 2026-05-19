package com.example.app3.controller

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale
import com.example.app3.R
import android.content.Intent
import com.example.app3.model.Wallet



class MainActivity : AppCompatActivity() {

    private lateinit var tvSaldoBRL: TextView
    private lateinit var tvSaldoUSD: TextView
    private lateinit var tvSaldoBTC: TextView
    private lateinit var btnIrParaConversao: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSaldoBRL = findViewById(R.id.tvSaldoBRL)
        tvSaldoUSD = findViewById(R.id.tvSaldoUSD)
        tvSaldoBTC = findViewById(R.id.tvSaldoBTC)
        btnIrParaConversao = findViewById(R.id.btnIrParaConversao)

        btnIrParaConversao.setOnClickListener {
            val intent = Intent(this, ConversionActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        atualizarSaldos()
    }

    private fun atualizarSaldos() {
        val formatadorBRL = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        val formatadorUSD = NumberFormat.getCurrencyInstance(Locale.US)

        tvSaldoBRL.text = "Real: ${formatadorBRL.format(Wallet.saldoBRL)}"
        tvSaldoUSD.text = "Dólar: ${formatadorUSD.format(Wallet.saldoUSD)}"
        tvSaldoBTC.text = "Bitcoin: ${String.Companion.format(Locale.US, "%.6f BTC", Wallet.saldoBTC)}"
    }
}