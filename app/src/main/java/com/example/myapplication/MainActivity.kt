package com.example.myapplication

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var textoResultado: TextView
    private lateinit var sensorManager: SensorManager
    private var proximitySensor: Sensor? = null

    private var numeroSorteado = 0
    private var contador = 0
    private var estavaPerto = false
    private var jogoAtivo = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textoResultado = findViewById(R.id.text_resultado)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

        if (proximitySensor == null) {
            Toast.makeText(this, "Sensor de proximidade não encontrado", Toast.LENGTH_LONG).show()
            textoResultado.text = "Este celular não possui sensor de proximidade"
        }
    }

    fun clique(view: View) {
        numeroSorteado = Random.nextInt(11)
        contador = 0
        estavaPerto = false
        jogoAtivo = true

        if (numeroSorteado == 0) {
            textoResultado.text = "Número sorteado: 0. Você já venceu!"
            jogoAtivo = false
        } else {
            textoResultado.text = "Tampe o sensor $numeroSorteado vez(es)"
        }
    }

    override fun onResume() {
        super.onResume()
        proximitySensor?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_PROXIMITY) return
        if (!jogoAtivo) return

        val distancia = event.values[0]
        val estaPerto = distancia < (proximitySensor?.maximumRange ?: 0f)

        if (estaPerto && !estavaPerto) {
            contador++

            if (contador < numeroSorteado) {
                textoResultado.text = "Faltam ${numeroSorteado - contador} vez(es)"
            } else {
                textoResultado.text = "Parabéns! Você completou $numeroSorteado vez(es)"
                jogoAtivo = false
            }
        }

        estavaPerto = estaPerto
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}