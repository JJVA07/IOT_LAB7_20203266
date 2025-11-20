package com.example.lab7_20203266.ui.perfil;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.lab7_20203266.LoginActivity;
import com.example.lab7_20203266.databinding.FragmentPerfilBinding;
import com.example.lab7_20203266.storage.CloudStorage;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Vista de Perfil – Lab 7
 * Muestra datos + permite subir foto a Firebase Storage
 */
public class PerfilFragment extends Fragment {

    private FragmentPerfilBinding b;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private ActivityResultLauncher<String> pickImageLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        b = FragmentPerfilBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser u = auth.getCurrentUser();
        if (u == null) return;

        // ---------------------------
        // 1. Registrar selector de imágenes
        // ---------------------------
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        b.imgPerfil.setImageURI(uri);  // vista previa
                        subirImagenAFirebase(uri);
                    }
                }
        );

        // ---------------------------
        // 2. Cargar datos desde Firestore
        // ---------------------------
        db.collection("usuarios")
                .document(u.getUid())
                .get()
                .addOnSuccessListener(doc -> mostrarDatosUsuario(doc, u))
                .addOnFailureListener(e -> Toast.makeText(
                        getContext(),
                        "Error cargando perfil: " + e.getMessage(),
                        Toast.LENGTH_SHORT
                ).show());

        // ---------------------------
        // 3. Botón cambiar foto
        // ---------------------------
        b.btnCambiarFoto.setOnClickListener(x -> seleccionarImagen());

        // ---------------------------
        // 4. Botón cerrar sesión
        // ---------------------------
        b.btnCerrarSesion.setOnClickListener(x -> {
            auth.signOut();
            startActivity(new Intent(getContext(), LoginActivity.class));
            requireActivity().finishAffinity();
        });
    }

    // ======================================================================================
    // MÉTODOS DE PERFIL
    // ======================================================================================

    private void mostrarDatosUsuario(DocumentSnapshot doc, FirebaseUser u) {
        if (!doc.exists()) return;

        String nombre = doc.getString("nombre");
        String dni = doc.getString("dni");
        String email = u.getEmail();
        String fotoUrl = doc.getString("fotoUrl");

        b.tvNombre.setText(nombre != null ? nombre : "");
        b.tvDni.setText(dni != null ? "DNI: " + dni : "");
        b.tvCorreo.setText(email != null ? email : "");

        // Foto de perfil
        if (fotoUrl != null && !fotoUrl.isEmpty()) {
            Glide.with(requireContext())
                    .load(fotoUrl)
                    .placeholder(com.example.lab7_20203266.R.drawable.ic_person)
                    .into(b.imgPerfil);
        }
    }

    private void seleccionarImagen() {
        pickImageLauncher.launch("image/*");
    }

    // ======================================================================================
    // SUBIR IMAGEN A FIREBASE STORAGE
    // ======================================================================================

    private void subirImagenAFirebase(Uri imagenUri) {
        FirebaseUser u = auth.getCurrentUser();
        if (u == null) return;

        CloudStorage cloud = new CloudStorage();

        cloud.subirFotoPerfil(imagenUri, u.getUid(), new CloudStorage.UploadCallback() {
            @Override
            public void onSuccess(String downloadUrl) {

                // 1. Guardar URL en Firestore
                db.collection("usuarios")
                        .document(u.getUid())
                        .update("fotoUrl", downloadUrl);

                // 2. Mostrar toast (requisito del lab)
                Toast.makeText(
                        getContext(),
                        "Imagen subida correctamente:\n" + downloadUrl,
                        Toast.LENGTH_LONG
                ).show();

                // 3. Actualizar en pantalla
                if (isAdded()) {
                    Glide.with(requireContext())
                            .load(downloadUrl)
                            .placeholder(com.example.lab7_20203266.R.drawable.ic_person)
                            .into(b.imgPerfil);
                }
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(
                        getContext(),
                        "Error subiendo foto: " + e.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
