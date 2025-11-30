package com.example.petfinder.models;

public class Pet {

    public String ownerId;

    public String name;
    public String species;
    public String status;

    public Pet() {
    }

    public Pet(String ownerId, String name, String species, String status) {
        this.ownerId = ownerId;
        this.name = name;
        this.species = species;
        this.status = status;
    }

}
