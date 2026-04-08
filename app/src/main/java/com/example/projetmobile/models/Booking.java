package com.example.projetmobile.models;

import java.util.UUID;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

/**
 * Modèle Realm : Réservation
 *
 * Représente une réservation d'une salle par une personne.
 * On stocke à la fois l'ID et le NOM de la salle pour faciliter l'affichage
 * sans avoir à faire une requête supplémentaire.
 *
 * Exemple de réservation :
 * - Salle : "Salle A"
 * - Réservant : "Marie Dupont"
 * - Date : "15/04/2025"
 * - Début : "09:00"  →  Fin : "11:00"
 */
public class Booking extends RealmObject {

    @PrimaryKey
    private String id;          // Identifiant unique de la réservation

    private String roomId;       // ID de la salle (lien vers Room.id)
    private String roomName;     // Nom de la salle (copié pour affichage rapide)
    private String bookerName;   // Nom de la personne qui réserve
    private String bookerEmail;  // Email du compte connecté (pour filtrer "Mes Réservations")
    private String date;         // Date au format "dd/MM/yyyy" (ex: "15/04/2025")
    private String startTime;    // Heure de début au format "HH:mm" (ex: "09:00")
    private String endTime;      // Heure de fin au format "HH:mm" (ex: "11:00")

    // ---- Constructeur vide — OBLIGATOIRE pour Realm ----
    public Booking() {}

    // ---- Constructeur utilitaire ----
    public Booking(String roomId, String roomName, String bookerName, String bookerEmail,
                   String date, String startTime, String endTime) {
        this.id = UUID.randomUUID().toString();
        this.roomId = roomId;
        this.roomName = roomName;
        this.bookerName = bookerName;
        this.bookerEmail = bookerEmail;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // ---- Getters et Setters ----

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getBookerName() { return bookerName; }
    public void setBookerName(String bookerName) { this.bookerName = bookerName; }

    public String getBookerEmail() { return bookerEmail; }
    public void setBookerEmail(String bookerEmail) { this.bookerEmail = bookerEmail; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
}
