# Lost & Found Map App - SIT305 Task 9.1P

## Overview

This Android application was developed for SIT305 Pass Task 9.1P. It extends the Lost & Found app created in Task 7.1P by adding geo-location and map features.

The app allows users to create lost or found item adverts, save them locally using SQLite, attach images, select item categories, store posting timestamps, choose locations using Google Places autocomplete, use their current location, and view saved items on a Google Map.

The purpose of the app is to help users report lost or found items and visually locate where those items were lost or found.

## Features

- Create a lost or found advert
- Choose whether the item is Lost or Found
- Enter user name, phone number, item description, date, and location
- Select a category such as Electronics, Pets, Wallets, Keys, Bags, Documents, or Other
- Upload/select an image for each advert
- Automatically save a posting date/time stamp
- Select a location using Google Places autocomplete
- Use the device/emulator's current location
- Save latitude and longitude coordinates for each advert
- View all saved lost and found adverts
- Filter adverts by category
- Tap an advert to view full details
- Remove an advert after the item has been resolved
- Show all saved lost/found items on a Google Map
- Search for items within a chosen radius from the user's current location

## Technologies Used

- Kotlin
- Android Studio
- SQLite
- SQLiteOpenHelper
- RecyclerView
- XML layouts
- Android image picker using OpenDocument
- Google Maps SDK for Android
- Google Places API
- Google Play Services Location API
- FusedLocationProviderClient

## App Screens

### Home Screen

The home screen provides three main options:

- Create a new advert
- Show all lost and found items
- Show saved items on a map

### Create Advert Screen

The create advert screen allows the user to enter all required information for a lost or found item.

The user can:

- Select whether the item is Lost or Found
- Choose an item category
- Enter contact and item details
- Select a location using Google Places autocomplete
- Use the Get Current Location button
- View the selected latitude and longitude
- Choose an image
- Save the advert into the SQLite database

The app validates that all required fields are completed, an image is selected, and a valid location has been chosen before saving the advert.

### Lost and Found List Screen

The list screen displays all saved adverts from the SQLite database.

Users can:

- View saved lost/found adverts
- Filter adverts by category
- Tap an advert to open its full details

### Item Detail Screen

The detail screen shows the full information for a selected advert, including:

- Item image
- Lost or Found type
- Category
- Description
- Contact name
- Phone number
- Item date
- Location
- Posting timestamp

The user can remove the advert from the database once the item has been resolved.

### Map Screen

The map screen displays saved lost/found item locations on a Google Map.

The user can:

- View saved item markers on the map
- View their current location
- Enter a radius in kilometres
- Search for items within that radius
- See how many items are within the selected distance

Each item marker displays basic information such as whether the item is Lost or Found, its category, description, and approximate distance from the user's current location.

## SQLite Database

The app uses a local SQLite database named:

```text
lost_found.db
```

The main table is:

```text
lost_found_items
```

The table stores:

- id
- post type
- name
- phone
- description
- item date
- location
- category
- image URI
- created at timestamp
- latitude
- longitude

The latitude and longitude fields were added for Task 9.1P so that each advert can be shown on the map and used in radius-based searching.

## Geo Features

The app includes the following geo-location features:

### Google Places Autocomplete

When the user taps the location text box on the create advert screen, the Google Places autocomplete interface opens. The selected place provides a readable address as well as latitude and longitude coordinates.

### Current Location

The user can press the Get Current Location button to use the device or emulator's current location. The app requests location permission and then retrieves the current latitude and longitude using `FusedLocationProviderClient`.

### Show On Map

The home screen includes a Show On Map button. This opens the map screen and displays saved lost/found item markers using their stored coordinates.

### Radius-Based Search

The map screen allows the user to enter a radius in kilometres. The app compares the user's current location with each saved item's coordinates using Android's location distance calculation. Only items within the selected radius are shown on the map.

## Google Maps API Setup

This project requires a Google Maps API key.

The following APIs must be enabled in Google Cloud Console:

- Maps SDK for Android
- Places API
- Places API (New), if required by the Google Cloud project

The API key should be added to:

```text
app/src/main/res/values/strings.xml
```

Example:

```xml
<string name="google_maps_key">YOUR_API_KEY_HERE</string>
```

The manifest uses the key with:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="@string/google_maps_key" />
```

For security, the API key should be restricted to the Android app package name and SHA-1 certificate fingerprint.

Package name:

```text
com.tph.lostandfoundapp
```

## Permissions

The app uses location permissions so that it can retrieve the user's current location for map and radius search features.

Required permissions:

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

## How to Run

1. Open the project in Android Studio.
2. Allow Gradle to sync.
3. Add a valid Google Maps API key in `strings.xml`.
4. Make sure Maps SDK for Android and Places API are enabled in Google Cloud Console.
5. Select an emulator or physical Android device.
6. Click Run.
7. Allow location permission when prompted.
8. Use the home screen to create, view, and map lost/found adverts.

## Testing Flow

The app can be tested using the following flow:

1. Open the app.
2. Tap "Create a New Advert".
3. Choose Lost or Found.
4. Select a category.
5. Fill in the contact and item details.
6. Tap the location field and select a location using autocomplete.
7. Confirm latitude and longitude appear on screen.
8. Choose an item image.
9. Save the advert.
10. Return to the home screen.
11. Tap "Show All Lost and Found Items".
12. Confirm the advert appears in the list.
13. Use the category filter to filter the item.
14. Tap the item to open the detail screen.
15. Return to the home screen.
16. Tap "Show On Map".
17. Allow location permission.
18. Enter a radius such as 10 km.
19. Press Search.
20. Increase the radius if needed and confirm more markers appear.
21. Remove an item from the detail screen if it has been resolved.

## Main Code Files

### MainActivity.kt

Controls the home screen navigation. It opens the create advert screen, item list screen, and map screen using Android intents.

### CreateAdvertActivity.kt

Handles creating new lost/found adverts. It manages form input, image selection, Google Places autocomplete, current location retrieval, validation, and saving data to SQLite.

### DatabaseHelper.kt

Handles the local SQLite database. It creates the database table and provides functions for inserting, retrieving, filtering, reading, and deleting lost/found adverts.

### LostFoundItem.kt

Data class representing one lost/found advert, including its text details, image URI, timestamp, latitude, and longitude.

### ItemListActivity.kt

Displays saved adverts in a RecyclerView and supports category-based filtering.

### LostFoundAdapter.kt

RecyclerView adapter that controls how each lost/found advert appears in the list.

### ItemDetailActivity.kt

Displays full advert details and allows the user to remove an advert from the database.

### MapActivity.kt

Displays saved adverts on Google Maps and performs radius-based searching from the user's current location.