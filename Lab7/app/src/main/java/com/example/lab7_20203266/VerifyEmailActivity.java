package com.example.lab7_20203266;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.example.lab7_20203266.databinding.ActivityVerifyEmailBinding;
import com.google.firebase.auth.FirebaseAuth;

public class VerifyEmailActivity extends AppCompatActivity {

    ActivityVerifyEmailBinding b;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityVerifyEmailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        auth = FirebaseAuth.getInstance();

        b.btnReenviar.setOnClickListener(v ->
                auth.getCurrentUser().sendEmailVerification()
                        .addOnSuccessListener(x ->
                                Toast.makeText(this, "Correo enviado", Toast.LENGTH_SHORT).show())
        );

        b.btnYaVerifique.setOnClickListener(v ->
                auth.getCurrentUser().reload().addOnSuccessListener(x -> {
                    if (auth.getCurrentUser().isEmailVerified()) {
                        startActivity(new Intent(this, MainActivity.class));
                    } else {
                        Toast.makeText(this, "Aún no está verificado", Toast.LENGTH_SHORT).show();
                    }
                })
        );

        b.btnCambiarCorreo.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
    }
}
