package com.example.projetmobile.models;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

/**
 * Modèle Realm : Utilisateur
 *
 * Un modèle Realm est une simple classe Java qui étend RealmObject.
 * Chaque champ (field) de la classe devient automatiquement une colonne
 * dans la base de données Realm.
 *
 * Règles importantes pour les modèles Realm :
 * 1. Toujours étendre RealmObject
 * 2. Avoir un constructeur vide (sans paramètres)
 * 3. Fournir des getters et setters pour chaque champ
 */
public class User extends RealmObject {

    // @PrimaryKey : identifiant unique. Realm garantit qu'il n'y a pas deux utilisateurs
    // avec le même email. Équivalent d'une clé primaire en base de données SQL.
    @PrimaryKey
    private String email;

    // Mot de passe stocké en clair (simplifié pour l'apprentissage).
    // En production, il faudrait hasher le mot de passe (ex: bcrypt).
    private String password;

    // Nom affiché de l'utilisateur dans l'interface
    private String name;

    // Vrai si cet utilisateur est administrateur
    private boolean isAdmin;

    // ---- Constructeur vide — OBLIGATOIRE pour Realm ----
    public User() {}

    // ---- Constructeur utilitaire pour créer facilement un utilisateur ----
    public User(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    // ---- Getters et Setters ----
    // Realm utilise ces méthodes pour lire et écrire les données.

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean admin) { isAdmin = admin; }
}
