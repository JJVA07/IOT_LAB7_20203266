package com.example.lab7_20203266;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab7_20203266.databinding.ActivityRegisterBinding;
import com.example.lab7_20203266.services.RegistroApiClient;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding b;
    private FirebaseAuth auth;
    private RegistroApiClient registroApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        auth = FirebaseAuth.getInstance();
        registroApi = new RegistroApiClient();

        b.btnCrearCuenta.setOnClickListener(v -> registrar());
        b.btnIrLogin.setOnClickListener(v -> finish());
    }

    private void registrar() {

        String nombre = b.etNombre.getText().toString().trim();
        String dni = b.etDni.getText().toString().trim();
        String email = b.etEmail.getText().toString().trim();
        String pass = b.etPassword.getText().toString().trim();
        String pass2 = b.etPassword2.getText().toString().trim();

        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(dni) ||
                TextUtils.isEmpty(email) || TextUtils.isEmpty(pass) || TextUtils.isEmpty(pass2)) {
            toast("Completa todos los campos");
            return;
        }

        if (!pass.equals(pass2)) {
            toast("Las contraseñas no coinciden");
            return;
        }

        b.progress.setVisibility(View.VISIBLE);

        // 🔥 Validación REAL vía microservicio
        registroApi.validarRegistro(dni, email, new RegistroApiClient.ResultCallback() {
            @Override
            public void onSuccess() {
                crearUsuarioFirebase(nombre, dni, email, pass);
            }

            @Override
            public void onError(String mensaje) {
                b.progress.setVisibility(View.GONE);
                toast(mensaje); // mensaje REAL del microservicio
            }
        });
    }

    private void crearUsuarioFirebase(String nombre, String dni, String email, String pass) {

        auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(result -> {

                    String uid = result.getUser().getUid();

                    FirebaseFirestore.getInstance()
                            .collection("usuarios")
                            .document(uid)
                            .set(new UserModel(nombre, email, dni, ""))
                            .addOnSuccessListener(x -> {

                                // 🔥 Envío AUTOMÁTICO del correo de verificación
                                result.getUser().sendEmailVerification()
                                        .addOnSuccessListener(ok -> {
                                            toast("Cuenta creada. Revisa tu correo para verificarla.");
                                            b.progress.setVisibility(View.GONE);
                                            finish();
                                        })
                                        .addOnFailureListener(err -> {
                                            toast("Cuenta creada, pero no se pudo enviar el correo: " + err.getMessage());
                                            b.progress.setVisibility(View.GONE);
                                            finish();
                                        });

                            });

                })
                .addOnFailureListener(e -> {
                    b.progress.setVisibility(View.GONE);
                    toast("Error: " + e.getMessage());
                });
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    public static class UserModel {
        public String nombre;
        public String correo;
        public String dni;
        public String fotoUrl;

        public UserModel() {}

        public UserModel(String nombre, String correo, String dni, String fotoUrl) {
            this.nombre = nombre;
            this.correo = correo;
            this.dni = dni;
            this.fotoUrl = fotoUrl;
        }
    }
}
