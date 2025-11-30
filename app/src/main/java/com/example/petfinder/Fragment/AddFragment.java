package com.example.petfinder.Fragment;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.petfinder.R;
import com.example.petfinder.activities.MapSelectionActivity;
import com.example.petfinder.models.Pet;
import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddFragment extends Fragment {

    private static final String TAG = "AddFragment";
    private static final int MAP_REQUEST_CODE = 999; // Unique code for Map Activity

    // UI elements
    private CardView cardFound, cardLost;
    private TextInputLayout tilDescription, tilDate, tilLocation, tilContact,tilPetName;
    private TextInputEditText etDescription, etDate, etLocation, etContact,etPetName;
    private ImageView imgPreview;
    private CheckBox cbDog, cbCat, cbRabbit, cbOther;
    private Button btnSubmit;

    // Data
    private String selectedStatus = "Lost";
    private String selectedImageName = "other";
    private double currentLat = 0.0;
    private double currentLon = 0.0;

    // Firebase
    private FirebaseAuth mAuth;
    private DatabaseReference petsRef;
    private DatabaseReference petLocationsRef;
    private GeoFire geoFire;

    public AddFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        petsRef = FirebaseDatabase.getInstance().getReference("pets");
        petLocationsRef = FirebaseDatabase.getInstance().getReference("pet_locations");
        geoFire = new GeoFire(petLocationsRef);

        initializeViews(view);

        setupStatusCards();
        setupCheckboxes();
        setupDatePicker();
        setupLocationClick(); // Changed from Search to Click
        setupSubmitButton(view);
    }

    private void initializeViews(View view) {
        cardFound = view.findViewById(R.id.cardFound);
        cardLost = view.findViewById(R.id.cardLost);
        imgPreview = view.findViewById(R.id.imgPreview);
        imgPreview.setImageResource(R.drawable.other);

        tilDescription = view.findViewById(R.id.tilDescription);
        tilDate = view.findViewById(R.id.tilDate);
        tilLocation = view.findViewById(R.id.tilLocation);
        tilContact = view.findViewById(R.id.tilContact);
        tilPetName = view.findViewById(R.id.tilPetName);

        etDescription = (TextInputEditText) tilDescription.getEditText();
        etDate = (TextInputEditText) tilDate.getEditText();
        etLocation = (TextInputEditText) tilLocation.getEditText();
        etContact = (TextInputEditText) tilContact.getEditText();
        etPetName = (TextInputEditText) tilPetName.getEditText();

        cbDog = view.findViewById(R.id.cbDog);
        cbCat = view.findViewById(R.id.cbCat);
        cbRabbit = view.findViewById(R.id.cbRabbit);
        cbOther = view.findViewById(R.id.cbOther);
    }

    private void setupStatusCards() {
        cardLost.setCardBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
        cardFound.setOnClickListener(v -> {
            selectedStatus = "Found";
            cardFound.setCardBackgroundColor(getResources().getColor(android.R.color.holo_green_light));
            cardLost.setCardBackgroundColor(getResources().getColor(android.R.color.white));
        });
        cardLost.setOnClickListener(v -> {
            selectedStatus = "Lost";
            cardLost.setCardBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
            cardFound.setCardBackgroundColor(getResources().getColor(android.R.color.white));
        });
    }

    private void setupCheckboxes() {
        setupSingleSelectionCheckbox(cbDog, R.drawable.dog, "dog");
        setupSingleSelectionCheckbox(cbCat, R.drawable.cat, "cat");
        setupSingleSelectionCheckbox(cbRabbit, R.drawable.rabbit, "rabbit");
        setupSingleSelectionCheckbox(cbOther, R.drawable.other, "other");
    }

    private void setupSingleSelectionCheckbox(CheckBox checkBox, int drawableId, String imageName) {
        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cbDog.setChecked(checkBox == cbDog);
                cbCat.setChecked(checkBox == cbCat);
                cbRabbit.setChecked(checkBox == cbRabbit);
                cbOther.setChecked(checkBox == cbOther);
                imgPreview.setImageResource(drawableId);
                selectedImageName = imageName;
            }
        });
    }

    private void setupDatePicker() {
        tilDate.setEndIconOnClickListener(v -> showDatePicker());
        if (etDate != null) {
            etDate.setFocusable(false);
            etDate.setOnClickListener(v -> showDatePicker());
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    String date = dayOfMonth + "/" + (month + 1) + "/" + year;
                    etDate.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    // --- NEW: Setup Location Click to Open Map ---
    private void setupLocationClick() {
        View.OnClickListener openMapListener = v -> {
            Intent intent = new Intent(getActivity(), MapSelectionActivity.class);
            startActivityForResult(intent, MAP_REQUEST_CODE);
        };

        // Open map when clicking the Edit Text or the Icon
        if (etLocation != null) {
            etLocation.setFocusable(false); // Disable typing manually
            etLocation.setOnClickListener(openMapListener);
        }
        tilLocation.setStartIconOnClickListener(openMapListener);
    }

    // --- NEW: Handle result from MapSelectionActivity ---
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == MAP_REQUEST_CODE && resultCode == Activity.RESULT_OK && data != null) {
            // Get coordinates from the intent
            currentLat = data.getDoubleExtra("latitude", 0.0);
            currentLon = data.getDoubleExtra("longitude", 0.0);

            Log.d(TAG, "Selected Location: " + currentLat + ", " + currentLon);

            // Turn coordinates into an address string to show the user
            reverseGeocode(currentLat, currentLon);
        }
    }

    private void reverseGeocode(double lat, double lon) {
        Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                // Try to get a specific locality, otherwise get country
                String locality = address.getLocality();
                String subLocality = address.getSubLocality();
                String country = address.getCountryName();

                String locationStr = (locality != null ? locality : subLocality);
                if (locationStr == null) locationStr = country;
                else locationStr += ", " + country;

                if (etLocation != null) {
                    etLocation.setText(locationStr);
                }
            } else {
                etLocation.setText(String.format(Locale.getDefault(), "Lat: %.4f, Lon: %.4f", lat, lon));
            }
        } catch (IOException e) {
            Log.e(TAG, "Geocoder failed: " + e.getMessage());
            etLocation.setText(String.format(Locale.getDefault(), "Lat: %.4f, Lon: %.4f", lat, lon));
        }
    }

    private void setupSubmitButton(View view) {
        btnSubmit = view.findViewById(R.id.btnSubmit);
        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> validateAndSubmit());
        }
    }

    private void validateAndSubmit() {
        String species = "";
        if (cbDog.isChecked()) species = "Dog";
        else if (cbCat.isChecked()) species = "Cat";
        else if (cbRabbit.isChecked()) species = "Rabbit";
        else if (cbOther.isChecked()) species = "Other";

        if (species.isEmpty()) {
            Toast.makeText(getContext(), "Please select pet type", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etPetName != null ? etPetName.getText().toString().trim() : "";
        if (name.isEmpty()) {
            Toast.makeText(getContext(), "Please enter the pet's name", Toast.LENGTH_SHORT).show();
            return;
        }

        String description = etDescription != null ? etDescription.getText().toString().trim() : "";
        if (description.isEmpty()) {
            Toast.makeText(getContext(), "Please add a description", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentLat == 0.0 && currentLon == 0.0) {
            Toast.makeText(getContext(), "Please select a location on the map", Toast.LENGTH_SHORT).show();
            return;
        }

        // Date
        String date = etDate != null ? etDate.getText().toString().trim() : "";
        if (date.isEmpty()) {
            Toast.makeText(getContext(), "Please select date and time", Toast.LENGTH_SHORT).show();
            return;
        }

        // Contact
        String contact = etContact != null ? etContact.getText().toString().trim() : "";
        if (contact.isEmpty()) {
            Toast.makeText(getContext(), "Please provide contact information", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "anonymous";
        Pet pet = new Pet(userId, name, species, selectedStatus, description, date, contact);

        // Ensure you have added the logic to save the image type in your Pet model as discussed before
        // pet.setImageType(selectedImageName);

        uploadPetData(pet);
    }

    private void uploadPetData(Pet pet) {
        String petId = petsRef.push().getKey();
        if (petId == null) return;

        petsRef.child(petId).setValue(pet)
                .addOnSuccessListener(aVoid -> {
                    GeoLocation geoLocation = new GeoLocation(currentLat, currentLon);
                    geoFire.setLocation(petId, geoLocation, (key, error) -> {
                        if (error != null) {
                            Toast.makeText(getContext(), "Error saving location", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getContext(), "Pet added successfully!", Toast.LENGTH_LONG).show();
                            clearForm();
                        }
                    });
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to add pet", Toast.LENGTH_SHORT).show());
    }

    private void clearForm() {
        if (etPetName != null) etPetName.setText("");
        if (etDescription != null) etDescription.setText("");
        if (etDate != null) etDate.setText("");
        if (etLocation != null) etLocation.setText("");
        if (etContact != null) etContact.setText("");

        cbDog.setChecked(false);
        cbCat.setChecked(false);
        cbRabbit.setChecked(false);
        cbOther.setChecked(false);

        imgPreview.setImageResource(R.drawable.other);
        selectedImageName = "other";
        currentLat = 0.0;
        currentLon = 0.0;

        selectedStatus = "Lost";
        cardLost.setCardBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
        cardFound.setCardBackgroundColor(getResources().getColor(android.R.color.white));
    }
}