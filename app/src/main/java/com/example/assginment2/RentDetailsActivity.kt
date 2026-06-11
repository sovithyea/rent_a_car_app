package com.example.assginment2

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.slider.Slider
import com.google.android.material.snackbar.Snackbar

class RentDetailsActivity : AppCompatActivity() {

    // Views on this screen
    private lateinit var img: ImageView
    private lateinit var title: TextView
    private lateinit var rating: RatingBar
    private lateinit var km: TextView
    private lateinit var costPerDay: TextView
    private lateinit var daysValue: TextView
    private lateinit var totalValue: TextView
    private lateinit var slider: Slider
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var btnFavDetail: ImageButton

    // Data passed in from CarActivity
    private lateinit var car: CarActivity.Car
    private var balance: Int = 0
    private lateinit var carKey: String
    private var isFav: Boolean = false

    // Standard setup: bind views, read extras, and populate UI
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rent_details)

        img = findViewById(R.id.img)
        title = findViewById(R.id.title)
        rating = findViewById(R.id.rating)
        km = findViewById(R.id.km)
        costPerDay = findViewById(R.id.costPerDay)
        daysValue = findViewById(R.id.daysValue)
        totalValue = findViewById(R.id.totalValue)
        slider = findViewById(R.id.daysSlider)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
        btnFavDetail = findViewById(R.id.btnFavDetail)

        // Get the car and other values sent from the previous screen
        car = getCarOrNull(intent) ?: run {
            Snackbar.make(findViewById(R.id.root), "No car received", Snackbar.LENGTH_LONG).show()
            finish(); return
        }
        balance = intent.getIntExtra(CarActivity.EXTRA_BALANCE, 0)
        carKey = intent.getStringExtra(CarActivity.EXTRA_CAR_KEY) ?: ""
        isFav = intent.getBooleanExtra(CarActivity.EXTRA_IS_FAV, false)

        // Fill the UI with the car details
        img.setImageResource(car.imageRes)
        img.contentDescription = "${car.name} ${car.model}, ${car.year}"
        title.text = "${car.name} ${car.model} (${car.year})"
        rating.rating = car.rating.toFloat()
        km.text = getString(R.string.km_format, car.kilometres)
        costPerDay.text = getString(R.string.credits_per_day, car.dailyCost)

        // Slider controls number of days (1..7) and we recalc the total when it moves
        slider.valueFrom = 1f
        slider.valueTo = 7f
        slider.value = 1f
        updateTotals()
        slider.addOnChangeListener { _, _, _ -> updateTotals() }

        // Star toggle on the details screen (kept in sync back to CarActivity)
        btnFavDetail.setImageResource(
            if (isFav) android.R.drawable.btn_star_big_on
            else android.R.drawable.btn_star_big_off
        )
        btnFavDetail.setOnClickListener {
            isFav = !isFav
            btnFavDetail.setImageResource(
                if (isFav) android.R.drawable.btn_star_big_on
                else android.R.drawable.btn_star_big_off
            )
        }

        // Save = validate rules, send result back (total cost + fav state + key)
        btnSave.setOnClickListener {
            val days = slider.value.toInt()
            val total = days * car.dailyCost
            if (total > 400) {
                Snackbar.make(findViewById(R.id.root), "Limit per car is 400 credits", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (total > balance) {
                Snackbar.make(findViewById(R.id.root), "Insufficient credit (You have $balance)", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }
            setResult(
                RESULT_OK,
                Intent()
                    .putExtra(CarActivity.EXTRA_TOTAL_COST, total)
                    .putExtra(CarActivity.EXTRA_CAR_KEY, carKey)
                    .putExtra(CarActivity.EXTRA_IS_FAV, isFav)
            )
            finish()
        }

        // Cancel = just return fav state + key so the star stays consistent
        btnCancel.setOnClickListener {
            setResult(
                RESULT_CANCELED,
                Intent()
                    .putExtra(CarActivity.EXTRA_CAR_KEY, carKey)
                    .putExtra(CarActivity.EXTRA_IS_FAV, isFav)
            )
            finish()
        }
    }

    // Update the days text and the computed total
    private fun updateTotals() {
        val days = slider.value.toInt()
        daysValue.text = days.toString()
        val total = days * car.dailyCost
        totalValue.text = getString(R.string.credits_total, total)
    }

    // Helper to read a typed Parcelable safely on API 33+
    private fun getCarOrNull(intent: Intent): CarActivity.Car? =
        if (Build.VERSION.SDK_INT >= 33)
            intent.getParcelableExtra(CarActivity.EXTRA_CAR, CarActivity.Car::class.java)
        else
            @Suppress("DEPRECATION") intent.getParcelableExtra<CarActivity.Car>(CarActivity.EXTRA_CAR)
}
