package com.example.lab7_20203266.storage;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

/**
 * Clase para manejar Firebase Storage (Pregunta 2).
 */
public class CloudStorage {

    private final FirebaseStorage storage;
    private final StorageReference rootRef;

    // 🔹 Callback que usaremos desde el PerfilFragment
    public interface UploadCallback {
        void onSuccess(String downloadUrl);
        void onError(Exception e);
    }

    public CloudStorage() {
        storage = FirebaseStorage.getInstance();
        rootRef = storage.getReference();
    }

    /**
     * Sube una foto de perfil a la ruta: perfil/{uid}.jpg
     */
    public void subirFotoPerfil(@NonNull Uri fileUri,
                                @NonNull String uid,
                                @NonNull UploadCallback callback) {

        StorageReference fotoRef = rootRef.child("perfil/" + uid + ".jpg");

        UploadTask task = fotoRef.putFile(fileUri);

        task.continueWithTask(t -> {
            if (!t.isSuccessful()) {
                throw t.getException();
            }
            // Cuando termina el upload, pedimos la URL de descarga
            return fotoRef.getDownloadUrl();
        }).addOnSuccessListener(uri -> {
            if (callback != null) {
                callback.onSuccess(uri.toString());
            }
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e);
            }
        });
    }
}
