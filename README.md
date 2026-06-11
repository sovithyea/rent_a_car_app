# Rent A Car With Intent 🚗

An Android car rental application 

The project focuses on implementing **Android Intents**, **Parcelable objects**, and multi-activity navigation while providing users with an interactive vehicle rental experience.

---

## Features

### Core Features

* Browse available rental vehicles
* View detailed vehicle information
* Rent vehicles for a selected number of days
* Credit-based rental system
* Multi-activity navigation using Intents

### Additional Features

* Favorite vehicles
* Search vehicles by name
* Sort vehicles by:

  * Rating
  * Year
  * Cost
* Dark Mode toggle
* Portrait and Landscape layouts
* Snackbar notifications
* Parcelable data transfer between activities

---

## Technologies Used

* Kotlin
* Android Studio
* Android Intents
* Parcelable
* RecyclerView
* Material Design Components
* SearchView
* PopupMenu
* Snackbar
* AppCompatDelegate (Dark Mode)

---

## Application Structure

### MainActivity

The application's welcome screen.

Features:

* Welcome message
* App introduction
* Navigation to vehicle selection screen

---

### CarActivity

The main vehicle browsing screen.

Features:

* Displays available vehicles
* Vehicle details:

  * Name
  * Model
  * Year
  * Rating
  * Kilometers
  * Daily rental cost
* Search functionality
* Sorting options
* Favorite system
* Dark Mode toggle
* Navigation controls

---

### RentDetailsActivity

Rental confirmation screen.

Features:

* Displays selected vehicle information
* Rental duration slider (1–7 days)
* Credit calculation
* Credit validation
* Rental confirmation and cancellation

---

## Vehicle Information

The application includes five rental vehicles, each with:

* Vehicle name
* Model
* Year
* Rating
* Kilometers driven
* Daily rental price
* Vehicle image
* Unique description

---

## Credit System 

Users begin with:

**500 Credits**

Rules:

* A single rental cannot exceed **400 credits**
* Users cannot spend more credits than they have available
* Snackbar messages notify users when:

  * Rental exceeds the limit
  * Insufficient credits remain
  * Credits are exhausted

---

## Favorite System 

Users can:

* Mark vehicles as favorites using the star icon
* Remove vehicles from favorites
* Filter the vehicle list to display only favorite vehicles

Favorite vehicles remain available unless rented.

---

## Search Functionality 

The SearchView allows users to:

* Search vehicles by name
* Filter the displayed list instantly
* Quickly locate a specific vehicle

---

## Sorting Functionality 

Vehicles can be sorted by:

### Rating

Highest → Lowest

### Year

Newest → Oldest

### Cost

Lowest → Highest

Sorting is implemented using PopupMenu selections.

---

## Dark Mode 

The application supports Light and Dark themes.

Implemented using:

```kotlin
AppCompatDelegate.MODE_NIGHT_YES
AppCompatDelegate.MODE_NIGHT_NO
```

Dark Mode is available in:

* CarActivity
* RentDetailsActivity

---

## Parcelable Implementation

Vehicle data is transferred between activities using Parcelable.

Benefits:

* Efficient object transfer
* Reduced boilerplate code
* State preservation support
* Better Android performance

Example use case:

* Selected vehicle in CarActivity
* Sent directly to RentDetailsActivity

---

## Responsive Design

The application includes dedicated layouts for:

* Portrait Orientation
* Landscape Orientation

This improves usability and provides a more optimized experience across different screen orientations.

---

## How to Run

### Requirements

* Android Studio
* Android SDK
* Kotlin Support

### Installation

Clone the repository:

```bash
git clone https://github.com/sovithyea/rent_a_car_app
```

Open the project in Android Studio.

Sync Gradle dependencies.

Run on:

* Android Emulator
* Physical Android Device

---

## Key Learning Outcomes

This project strengthened understanding of:

* Android Intents
* Activity navigation
* Parcelable implementation
* Android UI/UX design
* Search and filtering systems
* Data passing between screens
* Theme switching (Dark Mode)
* Responsive layouts
* State management

---

## Future Improvements

Potential enhancements include:

* Dedicated Favorites Activity
* Persistent storage with Room Database
* User accounts
* Vehicle categories
* Rental history tracking
* Improved filtering options
* Online vehicle database integration

---

## Author

**Sovithyea Prach**

---

## Repository

GitHub Repository:

https://github.com/sovithyea/rent_a_car_app
---

## References

* Android Parcelable Documentation
* Android SearchView Documentation
* Android Snackbar Documentation
* Android RatingBar Documentation
* Android Theme & Styling Documentation
* Material Design 3 Sliders
* Course Lecture Notes and Lab Materials
