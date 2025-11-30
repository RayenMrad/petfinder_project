package com.example.petfinder.models;

public class Pet {

    public String ownerId;

    public String name;
    public String species;
    public String status;

    public String petDescription; // Pour la description complète (ou utilisez 'name' si vous voulez)
    public String date;
    public String contact;

    private String imageType;

    public Pet() {
    }

    public Pet(String ownerId, String name, String species, String status, String petDescription, String date, String contact) {
        this.ownerId = ownerId;
        this.name = name;
        this.species = species;
        this.status = status;
        this.petDescription = petDescription;
        this.date = date;
        this.contact = contact;
        this.imageType = species.toLowerCase();
    }

    public String getPetDescription() { return petDescription; }
    public String getDate() { return date; }
    public String getContact() { return contact; }
    public String getImageType() { return imageType; }
}
