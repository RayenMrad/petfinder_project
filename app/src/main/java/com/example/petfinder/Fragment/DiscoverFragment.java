package com.example.petfinder.Fragment;


import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petfinder.R;
import com.example.petfinder.adapters.AnnouncementAdapter;
import com.example.petfinder.adapters.CategoryAdapter;
import com.example.petfinder.models.Announcement;
import com.example.petfinder.models.Category;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DiscoverFragment extends Fragment  implements CategoryAdapter.OnCategorySelectedListener{

    private TextView foundText;
    private TextView lostText;
    private RecyclerView categoriesRecyclerView;
    private RecyclerView announcementsRecyclerView;

    private AnnouncementAdapter announcementAdapter;
    private CategoryAdapter categoryAdapter;

    private String currentStatus = "Found";
    private String currentSpecies = "Dog";
    private DatabaseReference petsRef;
    private static final String TAG = "DiscoverFragment";

    private int colorWhite;
    private int colorGrayDark;
    private int selectedBackground;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_discover, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialiser Firebase
        petsRef = FirebaseDatabase.getInstance().getReference("pets");

        // Init Views
        foundText = view.findViewById(R.id.foundText);
        lostText = view.findViewById(R.id.lostText);
        categoriesRecyclerView = view.findViewById(R.id.categoriesRecyclerView); announcementsRecyclerView = view.findViewById(R.id.announcementsRecyclerView);

        // Init Colors

        Context context = getContext();
        if (context != null) {
            colorWhite = ContextCompat.getColor(context, R.color.white);
            colorGrayDark = ContextCompat.getColor(context, R.color.gray_dark);
            selectedBackground = R.drawable.bg_tab_selected;
        }

        // Clicks for Found / Lost tabs
        foundText.setOnClickListener(v -> selectTab(foundText, lostText, "Found"));
        lostText.setOnClickListener(v -> selectTab(lostText, foundText, "Lost"));

        // Setup RecyclerViews
        setupCategoriesRecyclerView();
        setupAnnouncementsRecyclerView();

        // Load default
        selectTab(foundText, lostText, currentStatus);

        if (categoryAdapter != null) {
            categoryAdapter.setSelectedCategory(currentSpecies);
        }
    }

    @Override
    public void onCategorySelected(String categoryName) {
        this.currentSpecies = categoryName; // Met à jour l'espèce
        loadAnnouncements(currentStatus, currentSpecies); // Recharge les annonces
    }


    private void selectTab(TextView selected, TextView unselected, String status) {
        selected.setTextColor(colorWhite);
        selected.setBackgroundResource(selectedBackground);
        selected.setTypeface(null, Typeface.BOLD);

        unselected.setTextColor(colorGrayDark);
        unselected.setBackgroundResource(0);
        unselected.setTypeface(null, Typeface.BOLD);

        this.currentStatus = status;
        loadAnnouncements(currentStatus, currentSpecies);
    }

    private void setupCategoriesRecyclerView() {
        categoriesRecyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );

        List<Category> categories = new ArrayList<>();
        categories.add(new Category("Dog", R.drawable.ic_dog_category));
        categories.add(new Category("Cat", R.drawable.ic_cat_category));
        categories.add(new Category("Rabbit", R.drawable.ic_other_category));
        categories.add(new Category("Other", R.drawable.other_icon));

        categoryAdapter = new CategoryAdapter(getContext(), categories, this);
        categoriesRecyclerView.setAdapter(categoryAdapter);
    }

    private void setupAnnouncementsRecyclerView() {
        announcementsRecyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false)
        );
        // Initialiser l'adaptateur avec une liste vide
        announcementAdapter = new AnnouncementAdapter(getContext(), new ArrayList<>());
        announcementsRecyclerView.setAdapter(announcementAdapter);
    }

    /**
     * Charge les annonces depuis Firebase, filtrées par statut.
     */
    private void loadAnnouncements(String status,String species) {
        petsRef.orderByChild("status").equalTo(status).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Announcement> loadedAnnouncements = new ArrayList<>();

                for (DataSnapshot petSnapshot : snapshot.getChildren()) {
                    Announcement announcement = petSnapshot.getValue(Announcement.class);

                    if (announcement != null && getContext() != null) {

                        if (announcement.getSpecies() != null && announcement.getSpecies().equalsIgnoreCase(species)) {
                            int imageRes = getPetImageResource(announcement.getImageType());
                            announcement.setImageResourceId(imageRes);
                            loadedAnnouncements.add(announcement);
                        }
                    }
                }

                // Mettre à jour l'adaptateur avec les données réelles
                if (announcementAdapter != null) {
                    announcementAdapter.updateAnnouncements(loadedAnnouncements);
                }

                if (loadedAnnouncements.isEmpty()) {
                    // Optionnel : Afficher un message "Pas d'annonces"
                    Log.d(TAG, "No announcements found for status: " + status);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to load announcements: " + error.getMessage());
                // Optionnel : Afficher un Toast d'erreur
            }
        });
    }

    private int getPetImageResource(String imageType) {
        if (imageType == null) return R.drawable.other;

        switch (imageType.toLowerCase()) {
            case "dog":
                return R.drawable.dog;
            case "cat":
                return R.drawable.cat;
            case "rabbit":
                return R.drawable.rabbit; // Remplacez si vous avez un drawable rabbit
            default:
                return R.drawable.other;
        }
    }
}