package com.example.gestioncomptes;

import android.app.Activity;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BottomNavHelper {

    public static void setup(Activity activity, int selectedItemId, int userId) {
        BottomNavigationView bottomNav = activity.findViewById(R.id.bottomNavigationView);
        if (bottomNav == null) {
            return;
        }

        bottomNav.setSelectedItemId(selectedItemId);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == selectedItemId) {
                return true;
            }

            Intent intent = null;
            if (itemId == R.id.nav_home) {
                intent = new Intent(activity, HomeActivity.class);
            } else if (itemId == R.id.nav_courses) {
                intent = new Intent(activity, SubjectsActivity.class);
            } else if (itemId == R.id.nav_tasks) {
                intent = new Intent(activity, TaskActivity.class);
            } else if (itemId == R.id.nav_archive) {
                intent = new Intent(activity, ArchiveActivity.class);
            }

            if (intent != null) {
                intent.putExtra("userId", userId);
                String email = activity.getIntent().getStringExtra("email");
                String prenom = activity.getIntent().getStringExtra("prenom");
                if (email != null) {
                    intent.putExtra("email", email);
                }
                if (prenom != null) {
                    intent.putExtra("prenom", prenom);
                }
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
                activity.finish();
            }
            return true;
        });
    }
}
