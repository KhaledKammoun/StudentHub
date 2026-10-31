package com.example.gestioncomptes;

import java.util.ArrayList;

public class UserData {
    // Liste statique = données en mémoire (Version 1)
    public static ArrayList<User> utilisateurs = new ArrayList<>();

    // Un compte de test pré-créé
    static {
        utilisateurs.add(new User("Admin", "Test", "admin@test.com", "1234"));
    }

    // Chercher un utilisateur par email
    public static User chercherParEmail(String email) {
        for (User u : utilisateurs) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return u;
            }
        }
        return null;
    }

    // Ajouter un nouvel utilisateur
    public static void ajouter(User u) {
        utilisateurs.add(u);
    }
}