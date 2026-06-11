package com.example.assginment2

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SearchView
import com.google.android.material.snackbar.Snackbar
import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import android.view.Gravity
import android.view.MenuItem
import com.google.android.material.materialswitch.MaterialSwitch
import androidx.appcompat.widget.PopupMenu

class CarActivity : AppCompatActivity() {

    // Data class for storing car info (used with Parcelable to send between activities)
    @Parcelize
    data class Car(
        val name: String,
        val model: String,
        val year: Int,
        val rating: Int,
        val kilometres: Int,
        val dailyCost: Int,
        val imageRes: Int
    ) : Parcelable

    // UI elements
    private lateinit var imgCar: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvYear: TextView
    private lateinit var tvKm: TextView
    private lateinit var tvCost: TextView
    private lateinit var ratingBar: RatingBar
    private lateinit var btnPrev: Button
    private lateinit var btnNext: Button
    private lateinit var btnRent: Button
    private lateinit var tvCredit: TextView
    private lateinit var btnFav: ImageButton
    private lateinit var chkFavOnly: CheckBox
    private lateinit var btnSort: Button
    private lateinit var search: SearchView
    private lateinit var switchDark: MaterialSwitch

    // Variables for keeping data
    private var currentCar: Car? = null
    private var credit = 500
    private val cars = mutableListOf<Car>()
    private val favourites = mutableSetOf<String>()
    private var query = ""
    private var favOnly = false
    private var night = false
    private var sortMode = SortMode.NONE

    // Enum for sorting options
    private enum class SortMode { NONE, RATING_DESC, YEAR_DESC, COST_ASC }

    // Launcher to handle results when coming back from RentDetailsActivity
    private val rentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (data != null) {
            val k = data.getStringExtra(EXTRA_CAR_KEY)
            val fav = data.getBooleanExtra(EXTRA_IS_FAV, false)
            if (k != null) {
                if (fav) favourites.add(k) else favourites.remove(k)
            }
        }

        // Handle cancel
        if (result.resultCode == RESULT_CANCELED) {
            Snackbar.make(findViewById(R.id.detail), "Booking cancelled", Snackbar.LENGTH_SHORT).show()
            showCurrentOrEmpty()
            return@registerForActivityResult
        }

        // Handle successful booking
        if (result.resultCode == RESULT_OK && data != null) {
            val total = data.getIntExtra(EXTRA_TOTAL_COST, 0)
            val carKey = data.getStringExtra(EXTRA_CAR_KEY) ?: return@registerForActivityResult
            if (total > credit) {
                Snackbar.make(findViewById(R.id.detail), "Insufficient credit", Snackbar.LENGTH_LONG).show()
                showCurrentOrEmpty()
                return@registerForActivityResult
            }
            credit -= total
            tvCredit.text = getString(R.string.credits_left, credit)

            // Remove rented car from the list
            cars.removeAll { keyOf(it) == carKey }

            Snackbar.make(findViewById(R.id.detail), "Booked! −$total credits", Snackbar.LENGTH_SHORT).show()
            showCurrentOrEmpty()
        }
    }

    // Main activity setup
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_car)

        // Connect UI elements to variables
        imgCar = findViewById(R.id.imgCar)
        tvName = findViewById(R.id.tvName)
        tvYear = findViewById(R.id.tvYear)
        tvKm = findViewById(R.id.tvKm)
        tvCost = findViewById(R.id.tvCost)
        ratingBar = findViewById(R.id.ratingBar)
        btnPrev = findViewById(R.id.btnPrev)
        btnNext = findViewById(R.id.btnNext)
        btnRent = findViewById(R.id.btnRent)
        tvCredit = findViewById(R.id.tvCredit)
        btnFav = findViewById(R.id.btnFav)
        chkFavOnly = findViewById(R.id.chkFavOnly)
        btnSort = findViewById(R.id.btnSort)
        search = findViewById(R.id.search)
        switchDark = findViewById(R.id.switchDark)

        restoreState(savedInstanceState)
        setupUI()
    }

    // Restore app state if rotated or reopened
    private fun restoreState(savedInstanceState: Bundle?) {
        credit = savedInstanceState?.getInt(KEY_CREDIT) ?: 500
        query = savedInstanceState?.getString(KEY_QUERY) ?: ""
        favOnly = savedInstanceState?.getBoolean(KEY_FAV_ONLY) ?: false
        night = savedInstanceState?.getBoolean(KEY_NIGHT) ?: false
        sortMode = savedInstanceState?.getSerializable(KEY_SORT) as? SortMode ?: SortMode.NONE
        val carKey = savedInstanceState?.getString(KEY_CURRENT_CAR)

        val restoredCars: ArrayList<Car>? =
            if (Build.VERSION.SDK_INT >= 33)
                savedInstanceState?.getParcelableArrayList(KEY_CARS, Car::class.java)
            else
                @Suppress("DEPRECATION") savedInstanceState?.getParcelableArrayList<Car>(KEY_CARS)

        val restoredFavs = savedInstanceState?.getStringArrayList(KEY_FAVS)

        if (restoredCars.isNullOrEmpty()) seedCars() else cars.addAll(restoredCars)
        if (restoredFavs != null) favourites.addAll(restoredFavs)

        if (carKey != null) currentCar = cars.find { keyOf(it) == carKey }
    }

    // Setup the UI and attach listeners
    private fun setupUI() {
        tvCredit.text = getString(R.string.credits_left, credit)
        chkFavOnly.isChecked = favOnly
        switchDark.isChecked = night
        applyNight(night)
        if (query.isNotEmpty()) {
            search.setQuery(query, false)
            search.clearFocus()
        }

        setupSearch()
        setupSort()
        setupFav()
        setupNav()
        setupRent()

        showCurrentOrEmpty()
    }

    // Initial car data (used on first launch)
    private fun seedCars() {
        cars.addAll(
            listOf(
                Car("Range Rover", "Evoque", 2016, 4, 50_000, 120, R.drawable.rangerover),
                Car("Pontiac", "GTO", 1965, 3, 95_500, 90, R.drawable.pontiac),
                Car("Volkswagen", "Beetle", 1970, 3, 68_200, 110, R.drawable.volkswagen),
                Car("Ferrari", "F1-75", 2022, 5, 140_300, 200, R.drawable.ferrari),
                Car("Mazda", "2", 2011, 4, 51_800, 130, R.drawable.mazda)
            )
        )
    }

    // Search bar and favourites-only filter
    private fun setupSearch() {
        search.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                query = newText.orEmpty()
                currentCar = null
                showCurrentOrEmpty()
                return true
            }
        })
        chkFavOnly.setOnCheckedChangeListener { _, isChecked ->
            favOnly = isChecked
            currentCar = null
            showCurrentOrEmpty()
        }
    }

    // Sort popup (rating, year, cost)
    private fun setupSort() {
        btnSort.setOnClickListener {
            val popup = PopupMenu(this, btnSort, Gravity.END)
            popup.menu.add(0, 1, 0, "Rating ↓")
            popup.menu.add(0, 2, 1, "Year ↓")
            popup.menu.add(0, 3, 2, "Cost ↑")
            popup.menu.add(0, 4, 3, "Default")
            popup.setOnMenuItemClickListener { item: MenuItem ->
                sortMode = when (item.itemId) {
                    1 -> SortMode.RATING_DESC
                    2 -> SortMode.YEAR_DESC
                    3 -> SortMode.COST_ASC
                    else -> SortMode.NONE
                }
                currentCar = null
                showCurrentOrEmpty()
                true
            }
            popup.show()
        }
    }

    // Handles adding/removing favourites
    private fun setupFav() {
        btnFav.setOnClickListener {
            val car = currentCar ?: return@setOnClickListener
            val k = keyOf(car)
            val isNowFav = if (favourites.contains(k)) { favourites.remove(k); false } else { favourites.add(k); true }
            updateFavIcon(isNowFav)
            Snackbar.make(findViewById(R.id.detail), if (isNowFav) getString(R.string.fav_added) else getString(R.string.fav_removed), Snackbar.LENGTH_SHORT).show()
        }
    }

    // Next and previous buttons + dark mode toggle
    private fun setupNav() {
        btnNext.setOnClickListener {
            val list = currentList()
            if (list.isNotEmpty()) {
                val idx = list.indexOf(currentCar).let { if (it < 0) 0 else it }
                currentCar = list[(idx + 1) % list.size]
                bindCar(currentCar!!)
            }
        }
        btnPrev.setOnClickListener {
            val list = currentList()
            if (list.isNotEmpty()) {
                val idx = list.indexOf(currentCar).let { if (it < 0) 0 else it }
                currentCar = list[(idx - 1 + list.size) % list.size]
                bindCar(currentCar!!)
            }
        }
        switchDark.setOnCheckedChangeListener { _, isChecked ->
            night = isChecked
            applyNight(isChecked)
        }
    }

    // Opens the RentDetailsActivity
    private fun setupRent() {
        btnRent.setOnClickListener {
            val carToRent = currentCar ?: return@setOnClickListener
            val k = keyOf(carToRent)
            val intent = Intent(this, RentDetailsActivity::class.java)
                .putExtra(EXTRA_CAR, carToRent)
                .putExtra(EXTRA_BALANCE, credit)
                .putExtra(EXTRA_CAR_KEY, k)
                .putExtra(EXTRA_IS_FAV, favourites.contains(k))
            rentLauncher.launch(intent)
        }
    }

    // Enables dark or light mode
    private fun applyNight(on: Boolean) {
        AppCompatDelegate.setDefaultNightMode(if (on) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
    }

    // Creates a unique key for each car
    private fun keyOf(c: Car): String = "${c.name}-${c.model}-${c.year}"

    // Filters, sorts, and returns the current list
    private fun currentList(): List<Car> {
        var seq = cars.asSequence()
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            seq = seq.filter { it.name.lowercase().contains(q) || it.model.lowercase().contains(q) }
        }
        if (favOnly) seq = seq.filter { favourites.contains("${it.name}-${it.model}-${it.year}") }

        val sorted: Sequence<Car> = when (sortMode) {
            SortMode.RATING_DESC -> seq.sortedByDescending { it.rating }
            SortMode.YEAR_DESC -> seq.sortedByDescending { it.year }
            SortMode.COST_ASC -> seq.sortedBy { it.dailyCost }
            else -> seq
        }
        return sorted.toList()
    }

    // Decides what to show (either a car or empty state)
    private fun showCurrentOrEmpty() {
        val list = currentList()
        if (list.isEmpty()) {
            currentCar = null
            bindEmpty()
        } else {
            currentCar = if (currentCar != null && list.contains(currentCar)) currentCar else list.first()
            bindCar(currentCar!!)
        }
    }

    // Updates UI with current car info
    private fun bindCar(car: Car) {
        imgCar.setImageResource(car.imageRes)
        imgCar.contentDescription = "${car.name} ${car.model}, ${car.year}"
        tvName.text = "${car.name} ${car.model}"
        tvYear.text = car.year.toString()
        ratingBar.rating = car.rating.toFloat()
        tvKm.text = getString(R.string.km_format, car.kilometres)
        tvCost.text = getString(R.string.credits_per_day, car.dailyCost)
        updateFavIcon(favourites.contains(keyOf(car)))
        btnRent.isEnabled = true
    }

    // Shows when no cars are available
    private fun bindEmpty() {
        imgCar.setImageDrawable(null)
        tvName.text = "No cars available"
        tvYear.text = ""
        ratingBar.rating = 0f
        tvKm.text = ""
        tvCost.text = ""
        updateFavIcon(false)
        btnRent.isEnabled = false
    }

    // Updates star icon depending on favourite status
    private fun updateFavIcon(isFav: Boolean) {
        btnFav.setImageResource(
            if (isFav) android.R.drawable.btn_star_big_on
            else android.R.drawable.btn_star_big_off
        )
    }

    // Saves app state before rotation
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_CREDIT, credit)
        outState.putParcelableArrayList(KEY_CARS, ArrayList(cars))
        outState.putStringArrayList(KEY_FAVS, ArrayList(favourites))
        outState.putString(KEY_QUERY, query)
        outState.putBoolean(KEY_FAV_ONLY, favOnly)
        outState.putBoolean(KEY_NIGHT, night)
        outState.putSerializable(KEY_SORT, sortMode)
        currentCar?.let { outState.putString(KEY_CURRENT_CAR, keyOf(it)) }
    }

    // Constant keys for passing or saving data
    companion object {
        private const val KEY_CURRENT_CAR = "current_car_key"
        private const val KEY_CREDIT = "credit"
        private const val KEY_CARS = "cars_list"
        private const val KEY_FAVS = "favs"
        private const val KEY_QUERY = "query"
        private const val KEY_FAV_ONLY = "fav_only"
        private const val KEY_NIGHT = "night"
        private const val KEY_SORT = "sort_mode"
        const val EXTRA_CAR = "extra_car"
        const val EXTRA_BALANCE = "extra_balance"
        const val EXTRA_TOTAL_COST = "extra_total_cost"
        const val EXTRA_CAR_KEY = "extra_car_key"
        const val EXTRA_IS_FAV = "extra_is_fav"
    }
}
