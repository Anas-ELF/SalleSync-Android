# 🏢 SalleSync - Système de Réservation de Salles

Application Android native développée pour la gestion simplifiée et sécurisée de réservations de salles de réunion. 
Ce projet a été conçu avec une attention particulière portée à la sécurité des données, répondant aux standards d'un cursus d'ingénieur en cybersécurité.

## 🛡️ Focus Cybersécurité
En tant qu'étudiant en ingénierie cyber, j'ai intégré les principes suivants :
- **Hachage SHA-256** : Aucun mot de passe n'est stocké en clair. Utilisation de la classe `MessageDigest` pour générer des empreintes numériques sécurisées.
- **Protection contre l'énumération** : Messages d'erreur génériques lors de la connexion pour empêcher l'identification de comptes existants par un attaquant.
- **Validation des Entrées** : Nettoyage et validation stricte des formats d'email et robustesse des mots de passe.
- **Sécurité Locale** : Base de données Realm isolée et gestion de session via SharedPreferences sécurisées.

## 🚀 Fonctionnalités
- **Espace Utilisateur** : 
    - Recherche de salles par nom ou capacité.
    - Visualisation de la disponibilité en temps réel.
    - Gestion complète des réservations (ajout, modification, annulation).
    - Suivi historique (Réservations à venir vs passées).
- **Espace Administrateur** : 
    - Dashboard de statistiques globales.
    - Gestion CRUD des salles (Ajout/Modification/Suppression).
    - Supervision de toutes les réservations du système.
- **Interface Moderne** : Design basé sur Material Design, utilisation de CardViews et de feedbacks visuels dynamiques.

## 🛠️ Stack Technique
- **Langage** : Java (Android SDK 34)
- **Base de données** : Realm DB (Stockage local performant)
- **Architecture** : MVC (Model-View-Controller)
- **UI** : RecyclerViews dynamiques, Floating Action Buttons, Dialogs personnalisés.

## ⚙️ Installation
1. Clonez le dépôt : `git clone https://github.com/[TON_PSEUDO]/SalleSync-Android.git`
2. Ouvrez le projet dans **Android Studio**.
3. Laissez Gradle synchroniser les dépendances.
4. Lancez sur un émulateur ou un appareil physique (Min SDK 21).

---
*Projet réalisé dans le cadre de la 3ème année d'école d'ingénieur informatique.*
