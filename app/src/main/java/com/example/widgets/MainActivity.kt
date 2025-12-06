package com.example.widgets

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.example.widgets.databinding.ActivityMainBinding
import org.json.JSONObject
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var isCelsius = true
    private var showWindDirection = true
    private var currentTemperature = 0.0
    private var currentWindDeg = 0
    private var currentWindSpeed = 0.0
    private var currentDescription = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)

        setupCitySpinner()
        setupTemperatureRadioGroup()
        setupWindDirectionCheckbox()

        // Загрузка погоды для первого города при запуске
        val cities = resources.getStringArray(R.array.cities_array)
        if (cities.isNotEmpty()) {
            loadWeatherForCity(cities[0])
        }
    }

    private fun setupCitySpinner() {
        val cities = resources.getStringArray(R.array.cities_array)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.citySpinner.adapter = adapter

        binding.citySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCity = cities[position]
                loadWeatherForCity(selectedCity)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupTemperatureRadioGroup() {
        binding.temperatureRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            isCelsius = (checkedId == R.id.radioCelsius)
            updateTemperatureDisplay()
        }
    }

    private fun setupWindDirectionCheckbox() {
        binding.windDirectionCheckbox.setOnCheckedChangeListener { _, isChecked ->
            showWindDirection = isChecked
            updateWindDisplay()
        }
    }

    private fun loadWeatherForCity(city: String) {
        try {
            val jsonString = assets.open("weather_data.json").bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            val cityData = jsonObject.getJSONObject(city)

            currentTemperature = cityData.getDouble("temperature")
            currentDescription = cityData.getString("description")
            currentWindSpeed = cityData.getDouble("windSpeed")
            currentWindDeg = cityData.getInt("windDeg")

            updateUI()
        } catch (e: Exception) {
            binding.temperatureText.text = "Ошибка"
            binding.descriptionText.text = "Не удалось загрузить данные"
        }
    }

    private fun updateUI() {
        updateTemperatureDisplay()
        updateWindDisplay()
        binding.descriptionText.text = currentDescription.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
    }

    private fun updateTemperatureDisplay() {
        val temp = if (isCelsius) {
            currentTemperature
        } else {
            currentTemperature * 9 / 5 + 32
        }
        val unit = if (isCelsius) "°C" else "°F"
        binding.temperatureText.text = String.format("%.1f%s", temp, unit)
    }

    private fun updateWindDisplay() {
        binding.windSpeedText.text = String.format("%.1f м/с", currentWindSpeed)

        if (showWindDirection) {
            binding.windDirectionText.visibility = View.VISIBLE
            binding.windDirectionText.text = getWindDirection(currentWindDeg)
        } else {
            binding.windDirectionText.visibility = View.GONE
        }
    }

    private fun getWindDirection(degrees: Int): String {
        val directions = arrayOf("С", "СВ", "В", "ЮВ", "Ю", "ЮЗ", "З", "СЗ")
        val index = ((degrees + 22.5) / 45).toInt() % 8
        return "Направление: ${directions[index]} ($degrees°)"
    }
}