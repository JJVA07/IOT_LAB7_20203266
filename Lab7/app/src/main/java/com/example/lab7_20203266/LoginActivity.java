package com.example.lab7_20203266;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.example.lab7_20203266.databinding.ActivityLoginBinding;
import com.example.lab7_20203266.services.AuthService;

public class LoginActivity extends AppCompatActivity {

    ActivityLoginBinding b;
    AuthService auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        auth = new AuthService();

        b.btnLogin.setOnClickListener(v -> login());
        b.tvCrearCuenta.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String correo = b.etEmail.getText().toString();
        String pass = b.etPassword.getText().toString();

        if (correo.isBlank() || pass.isBlank()) {
            Toast.makeText(this, "Campos vacíos", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.login(correo, pass).addOnSuccessListener(u -> {
            if (u == null) {
                Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!u.isEmailVerified()) {
                startActivity(new Intent(this, VerifyEmailActivity.class));
                return;
            }

            startActivity(new Intent(this, MainActivity.class));
        });
    }
}
