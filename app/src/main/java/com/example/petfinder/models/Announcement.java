package com.example.petfinder.models;


// Représente une annonce d'animal trouvé ou perdu (synchronisé avec le modèle Pet)
public class Announcement {

    // Champs venant directement de Pet
    public String ownerId;
    public String name;         // Nom de l'animal (ex: "Max")
    public String species;      // Espèce (ex: "Dog")
    public String status;       // Statut ("Lost" ou "Found")
    public String petDescription; // Description détaillée
    public String date;         // Date
    public String contact;      // Contact
    private String imageType;   // Type pour l'image locale (dog, cat, etc.)

    // NOUVEAU CHAMP : Pour l'affichage si on utilise des ressources locales
    public int imageResourceId;

    public Announcement() {
        // Constructeur vide nécessaire pour Firebase
    }

    // Getters pour Firebase et l'Adapter
    public String getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public String getSpecies() { return species; }
    public String getStatus() { return status; }
    public String getPetDescription() { return petDescription; }
    public String getDate() { return date; }
    public String getContact() { return contact; }
    public String getImageType() { return imageType; }

    // NOUVEAU GETTER pour l'image locale
    public int getImageResourceId() { return imageResourceId; }

    // Setter pour imageResourceId (sera utilisé dans DiscoverFragment)
    public void setImageResourceId(int imageResourceId) {
        this.imageResourceId = imageResourceId;
    }
}