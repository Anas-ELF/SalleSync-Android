package com.example.projetmobile.models;

import java.util.UUID;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

/**
 * Modèle Realm : Salle
 *
 * Représente une salle physique disponible pour la réservation.
 * Exemples : "Salle de réunion A", "Amphithéâtre", "Salle Informatique 1"
 */
public class Room extends RealmObject {

    // Identifiant unique généré avec UUID (ex: "a3f2b1c0-...")
    // UUID.randomUUID() garantit un ID unique même sans serveur central
    @PrimaryKey
    private String id;

    private String name;         // Nom de la salle (ex: "Salle A")
    private String description;  // Description optionnelle (ex: "Équipée d'un projecteur")
    private int capacity;        // Nombre maximum de personnes

    // ---- Constructeur vide — OBLIGATOIRE pour Realm ----
    public Room() {}

    // ---- Constructeur utilitaire ----
    // L'ID est généré automatiquement : on n'a pas à s'en occuper
    public Room(String name, String description, int capacity) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.capacity = capacity;
    }

    // ---- Getters et Setters ----

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}
