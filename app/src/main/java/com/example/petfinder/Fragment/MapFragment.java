package com.example.petfinder.Fragment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.petfinder.R;
import com.example.petfinder.models.Pet;
import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.firebase.geofire.GeoQuery;
import com.firebase.geofire.GeoQueryEventListener;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class MapFragment extends Fragment implements OnMapReadyCallback, GoogleMap.OnCameraIdleListener {

    private static final String TAG = "MapFragment";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 101;
    private static final double GEO_QUERY_RADIUS_KM = 5000.0; // 50 km search radius

    private GoogleMap mMap;
    private GeoFire geoFire;
    private GeoQuery geoQuery;

    // Map to track visible markers (Pet ID -> Marker Object)
    private final Map<String, Marker> petMarkers = new HashMap<>();

    // Firebase references
    private DatabaseReference petLocationsRef;
    private DatabaseReference petsDataRef;

    public MapFragment() {
        // Required empty public constructor
    }

    // --- FRAGMENT LIFECYCLE ---

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize Firebase References here (good practice in onCreate)
        petLocationsRef = FirebaseDatabase.getInstance().getReference("pet_locations");
        petsDataRef = FirebaseDatabase.getInstance().getReference("pets");
        geoFire = new GeoFire(petLocationsRef);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Obtain the SupportMapFragment and get notified when the map is ready
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map); // Ensure your XML fragment ID is 'map'
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        mMap.getUiSettings().setZoomControlsEnabled(true);

        setupMapDefaults();
        checkLocationPermission();

        // Listener for map movement to update the GeoFire query center
        mMap.setOnCameraIdleListener(this); // Implements GoogleMap.OnCameraIdleListener

        // Set up marker click listener
        mMap.setOnMarkerClickListener(marker -> {
            String petId = (String) marker.getTag();
            if (petId != null) {
                fetchAndDisplayPetDetails(petId);
            }
            return false;
        });
    }

    @Override
    public void onCameraIdle() {
        // Called when the user stops moving the map
        updateGeoQueryCenter();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Stop the GeoQuery listener when the view is destroyed
        if (geoQuery != null) {
            geoQuery.removeAllListeners();
        }
    }

    // --- SETUP AND PERMISSIONS ---

    private void setupMapDefaults() {
        // Default location (Tunis center)
        LatLng tunis = new LatLng(36.8065, 10.1815);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(tunis, 12));
    }

    private void checkLocationPermission() {
        if (getContext() != null && ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            startGeoQuery(mMap.getCameraPosition().target); // Start initial query
        } else {
            // Request permissions using the Fragment's method
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (getContext() != null && ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                mMap.setMyLocationEnabled(true);
                // The map might still be moving, so use the current camera position
                startGeoQuery(mMap.getCameraPosition().target);
            }
        } else {
            Toast.makeText(getContext(), "Location permission denied. Nearby pet search disabled.", Toast.LENGTH_SHORT).show();
            // If denied, still query based on the initial default map location (Tunis)
            startGeoQuery(mMap.getCameraPosition().target);
        }
    }

    // --- GEOFIRE LOGIC: FETCHING LOCATIONS ---

    private void startGeoQuery(LatLng center) {
        if (geoQuery != null) {
            // Stop any previous query
            geoQuery.removeAllListeners();
        }

        GeoLocation geoLocation = new GeoLocation(center.latitude, center.longitude);
        geoQuery = geoFire.queryAtLocation(geoLocation, GEO_QUERY_RADIUS_KM);

        geoQuery.addGeoQueryEventListener(new GeoQueryEventListener() {
            @Override
            public void onKeyEntered(String key, GeoLocation location) {
                Log.d(TAG, "Key Entered: " + key + " at: " + location.latitude + ", " + location.longitude);

                // Key is the pet ID. Fetch its details before placing the marker.
                fetchPetDetailsAndAddMarker(key, new LatLng(location.latitude, location.longitude));
            }

            @Override
            public void onKeyExited(String key) {
                removePetMarker(key);
            }

            @Override
            public void onKeyMoved(String key, GeoLocation location) {
                updatePetMarker(key, new LatLng(location.latitude, location.longitude));
            }
            @Override public void onGeoQueryReady() {
                Log.d(TAG, "GeoQuery is ready.");
            }
            @Override public void onGeoQueryError(DatabaseError error) {
                Log.e(TAG, "GeoQuery Error: " + error.getMessage());
            }
        });
    }

    private void updateGeoQueryCenter() {
        if (geoQuery != null && mMap != null) {
            LatLng newCenter = mMap.getCameraPosition().target;
            geoQuery.setCenter(new GeoLocation(newCenter.latitude, newCenter.longitude));
        }
    }

    // --- FIREBASE DATA FETCHING ---

    /**
     * Fetches detailed pet data using the Pet ID and adds the marker to the map.
     */
    private void fetchPetDetailsAndAddMarker(String petId, LatLng location) {
        petsDataRef.child(petId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Pet pet = snapshot.getValue(Pet.class);
                if (pet != null) {
                    addPetMarker(petId, location, pet);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to load pet details for " + petId + ": " + error.getMessage());
            }
        });
    }

    /**
     * Fetches full details when a user clicks the marker.
     */
    private void fetchAndDisplayPetDetails(String petId) {
        petsDataRef.child(petId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Pet pet = snapshot.getValue(Pet.class);
                if (pet != null && getContext() != null) {
                    String info = "Name: " + pet.name + "\nStatus: " + pet.status + "\nOwner: " + pet.ownerId;
                    Toast.makeText(getContext(), info, Toast.LENGTH_LONG).show();
                    // Implement a Bottom Sheet or Dialog here later
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    // --- MARKER MANAGEMENT ---

    // NOTE: You must have created R.drawable.paw_icon_lost and R.drawable.paw_icon_found
    private BitmapDescriptor bitmapDescriptorFromVector(int vectorResId) {
        if (getContext() == null) return null;

        // 1. Get the Drawable
        Drawable vectorDrawable = ContextCompat.getDrawable(getContext(), vectorResId);
        if (vectorDrawable == null) return null;

        // 2. Define the desired size in DIPs (Density-Independent Pixels)
        // 48dp is a good standard size for map markers. Adjust this value (e.g., 60f) if needed.
        float dp = 48f;

        // 3. Convert DIPs to actual device pixels (px)
        Resources resources = getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        int sizePx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, metrics);

        // 4. Set the Drawable's bounds to the desired pixel size
        vectorDrawable.setBounds(0, 0, sizePx, sizePx);

        // 5. Create a new Bitmap with the desired pixel size
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // 6. Draw the vector drawable onto the canvas/bitmap
        vectorDrawable.draw(canvas);

        // 7. Convert the correctly sized bitmap to a BitmapDescriptor
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    private void addPetMarker(String petId, LatLng location, Pet pet) {
        if (petMarkers.containsKey(petId)) return;

        // Determine icon based on status
        int iconResId = pet.status != null && pet.status.equalsIgnoreCase("Lost") ? R.drawable.paw_icon_lost : R.drawable.paw_icon_found;

        BitmapDescriptor petIcon = bitmapDescriptorFromVector(iconResId);

        // Fallback to default marker if custom icon fails
        if (petIcon == null) {
            petIcon = BitmapDescriptorFactory.defaultMarker(pet.status != null && pet.status.equalsIgnoreCase("Lost") ? BitmapDescriptorFactory.HUE_RED : BitmapDescriptorFactory.HUE_AZURE);
        }

        Marker marker = mMap.addMarker(new MarkerOptions()
                .position(location)
                .icon(petIcon)
                .title(pet.name + " (" + pet.status + ")")
                .snippet("Tap for details")
        );

        if (marker != null) {
            marker.setTag(petId);
            petMarkers.put(petId, marker);
        }
    }

    private void updatePetMarker(String petId, LatLng newLocation) {
        Marker marker = petMarkers.get(petId);
        if (marker != null) {
            marker.setPosition(newLocation);
        }
    }

    private void removePetMarker(String petId) {
        Marker marker = petMarkers.get(petId);
        if (marker != null) {
            marker.remove();
            petMarkers.remove(petId);
        }
    }
}