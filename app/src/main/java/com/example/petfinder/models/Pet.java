package com.example.petfinder.models;

public class Pet {

    public String ownerId;

    public String name;
    public String species;
    public String status;

    private String imageType;

    public Pet() {
    }

    public Pet(String ownerId, String name, String species, String status) {
        this.ownerId = ownerId;
        this.name = name;
        this.species = species;
        this.status = status;
        this.imageType = species.toLowerCase();
    }

    public String getImageType() { return imageType; }
}
