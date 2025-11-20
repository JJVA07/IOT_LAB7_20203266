package com.example.lab7_20203266;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.lab7_20203266.databinding.ActivityMainBinding;
import com.example.lab7_20203266.ui.perfil.PerfilFragment;
import com.example.lab7_20203266.ui.resumen.ResumenFragment;
import com.example.lab7_20203266.ui.tareas.TareasFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        // Verificar usuario logueado
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            irALogin();
            return;
        }

        // Fragment inicial: Tareas (lo que ya tenías en Lab 6)
        replaceFragment(new TareasFragment());

        // Listener del BottomNavigation
        b.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_tareas) {
                replaceFragment(new TareasFragment());
                return true;
            }

            if (id == R.id.nav_resumen) {
                replaceFragment(new ResumenFragment());
                return true;
            }

            if (id == R.id.nav_perfil) {
                replaceFragment(new PerfilFragment());
                return true;
            }

            return false;
        });
    }

    private void replaceFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(b.navHostContainer.getId(), fragment)
                .commit();
    }

    private void irALogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finishAffinity(); // evita volver atrás a Main
    }
}
