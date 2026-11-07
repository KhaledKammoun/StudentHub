package com.example.gestioncomptes;

import java.util.ArrayList;

public class UserData {
    public static ArrayList<User> utilisateurs = new ArrayList<>();

    static {
        utilisateurs.add(new User("Admin", "Test", "admin@test.com", "1234"));
    }

    public static User chercherParEmail(String email) {
        for (User u : utilisateurs) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return u;
            }
        }
        return null;
    }

    public static void ajouter(User u) {
        utilisateurs.add(u);
    }
}
