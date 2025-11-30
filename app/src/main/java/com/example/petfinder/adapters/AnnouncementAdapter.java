package com.example.petfinder.adapters;

import android.content.Context;
// import android.graphics.Color; // Suppression de l'import inutile
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
// import androidx.core.content.ContextCompat; // Suppression de l'import inutile
import androidx.recyclerview.widget.RecyclerView;

import com.example.petfinder.R;
import com.example.petfinder.models.Announcement;

import java.util.List;

public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.AnnouncementViewHolder> {

    private final Context context;
    private List<Announcement> announcements;

    // ✅ Constructeur (Non fourni, mais nécessaire)
    public AnnouncementAdapter(Context context, List<Announcement> announcements) {
        this.context = context;
        this.announcements = announcements;
    }

    // ✅ Méthode pour mettre à jour la liste (Non fourni, mais utile)
    public void updateAnnouncements(List<Announcement> newAnnouncements) {
        this.announcements = newAnnouncements;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AnnouncementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_announcement, parent, false);
        return new AnnouncementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnnouncementViewHolder holder, int position) {
        Announcement announcement = announcements.get(position);

        // Affichage des données
        // 1. Nom : Utilise le champ 'name' de l'objet Pet
        holder.petName.setText("Name: " + announcement.getName());

        // 2. Lieu/Détails : Utilise la 'petDescription' du modèle Pet (qui contient la description du lieu/détail)
        holder.locationText.setText(announcement.getPetDescription());

        // 3. Date
        holder.dateText.setText(announcement.getDate());

        // 4. Image : Utilise le champ imageResourceId mappé dans DiscoverFragment
        if (announcement.getImageResourceId() != 0) {
            holder.petImage.setImageResource(announcement.getImageResourceId());
        } else {
            // Placeholder par défaut si l'ID est 0
            holder.petImage.setImageResource(R.drawable.ic_other_category);
        }

        // Optionnel : Afficher le statut (Found/Lost) si vous avez un champ TextView pour cela
        // Note : Votre item_announcement.xml ne semble pas avoir de champ pour le statut, mais vous pouvez l'ajouter si besoin.
    }

    @Override
    public int getItemCount() {
        return announcements.size();
    }

    public static class AnnouncementViewHolder extends RecyclerView.ViewHolder {
        ImageView petImage;
        TextView petName;
        TextView locationText;
        TextView dateText;

        public AnnouncementViewHolder(@NonNull View itemView) {
            super(itemView);
            // Initialisation des vues (comme corrigé)
            petImage = itemView.findViewById(R.id.petImage);
            petName = itemView.findViewById(R.id.petName);
            locationText = itemView.findViewById(R.id.locationText);
            dateText = itemView.findViewById(R.id.dateText);
        }
    }
}