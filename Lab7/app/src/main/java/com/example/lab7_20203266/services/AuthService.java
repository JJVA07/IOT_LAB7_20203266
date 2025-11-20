package com.example.lab7_20203266.services;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.lab7_20203266.api.ApiRegistro;
import com.example.lab7_20203266.api.RespuestaRegistro;
import com.example.lab7_20203266.api.RetrofitClient;
import com.example.lab7_20203266.api.UsuarioRegistro;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthService {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private final ApiRegistro api = RetrofitClient.getInstance()
            .create(ApiRegistro.class);

    // 🔥 LOGIN
    public Task<FirebaseUser> login(String correo, String password) {
        return auth.signInWithEmailAndPassword(correo, password)
                .continueWith(t -> auth.getCurrentUser());
    }

    // 🔥 LOGOUT
    public void logout() {
        auth.signOut();
    }

    // 🔥 RESET PASSWORD
    public Task<Void> resetPassword(String correo) {
        return auth.sendPasswordResetEmail(correo);
    }

    // 🔥 REGISTRO (por ahora SIEMPRE OK aunque no existan microservicios)
    public void registrarUsuario(
            String nombre,
            String dni,
            String correo,
            String pass,
            Runnable onSuccess,
            Runnable onError
    ) {

        UsuarioRegistro body = new UsuarioRegistro(dni, correo);

        // Por ahora: mock → siempre OK
        Call<RespuestaRegistro> call = api.registrar(body);
        call.enqueue(new Callback<RespuestaRegistro>() {
            @Override
            public void onResponse(@NonNull Call<RespuestaRegistro> call,
                                   @NonNull Response<RespuestaRegistro> response) {

                // MODO SIN MICROSERVICIOS → siempre proceder
                crearEnFirebase(nombre, dni, correo, pass, onSuccess, onError);
            }

            @Override
            public void onFailure(@NonNull Call<RespuestaRegistro> call,
                                  @NonNull Throwable t) {
                // Igual lo dejamos pasar para que puedas avanzar
                crearEnFirebase(nombre, dni, correo, pass, onSuccess, onError);
            }
        });
    }

    private void crearEnFirebase(
            String nombre,
            String dni,
            String correo,
            String pass,
            Runnable onSuccess,
            Runnable onError) {

        auth.createUserWithEmailAndPassword(correo, pass)
                .addOnSuccessListener(r -> {
                    String uid = auth.getCurrentUser().getUid();

                    db.collection("usuarios").document(uid)
                            .set(new Usuario(nombre, dni, correo))
                            .addOnSuccessListener(x -> onSuccess.run())
                            .addOnFailureListener(e -> onError.run());
                })
                .addOnFailureListener(e -> onError.run());
    }

    // Clase interna para Firestore
    public static class Usuario {
        public String nombre;
        public String dni;
        public String correo;

        public Usuario() {}

        public Usuario(String n, String d, String c) {
            nombre = n;
            dni = d;
            correo = c;
        }
    }
}
