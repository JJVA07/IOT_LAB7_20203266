package com.example.lab7_20203266.data;

import com.example.lab7_20203266.models.Tarea;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

public class FirebaseDataSource {

    private final FirebaseFirestore db;
    private final String uid;
    private final CollectionReference col;

    public FirebaseDataSource() {
        db = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            col = db.collection("usuarios")
                    .document(uid)
                    .collection("tareas");
        } else {
            uid = null;
            col = null;
        }
    }

    // =========================================================
    // LISTENER EN VIVO
    // =========================================================
    public ListenerRegistration listenAll(EventListener<QuerySnapshot> listener) {
        if (col == null) return null;
        return col.orderBy("fechaLimiteMillis", Query.Direction.ASCENDING)
                .addSnapshotListener(listener);
    }

    // =========================================================
    // CREAR TAREA (VERSIÓN NUEVA CON CALLBACKS)
    // =========================================================
    public void crearTarea(Tarea t,
                           Runnable onSuccess,
                           Runnable onFail) {

        if (col == null) {
            if (onFail != null) onFail.run();
            return;
        }

        // generar ID
        String idDoc = col.document().getId();
        t.setId(idDoc);

        col.document(idDoc)
                .set(t)
                .addOnSuccessListener(v -> {
                    if (onSuccess != null) onSuccess.run();
                })
                .addOnFailureListener(e -> {
                    if (onFail != null) onFail.run();
                });
    }

    // =========================================================
    // ⚠ ALIAS para compatibilidad con código viejo
    // =========================================================
    public void addTarea(Tarea t) {
        // Llamamos a la nueva función pero sin callbacks
        crearTarea(t, null, null);
    }

    // =========================================================
    // ACTUALIZAR TAREA
    // =========================================================
    public void updateTarea(Tarea t) {
        if (col == null || t.getId() == null) return;

        Map<String, Object> map = new HashMap<>();
        map.put("titulo", t.getTitulo());
        map.put("descripcion", t.getDescripcion());
        map.put("fechaLimiteMillis", t.getFechaLimiteMillis());
        map.put("estado", t.isEstado());

        col.document(t.getId()).update(map);
    }

    // =========================================================
    // ELIMINAR TAREA
    // =========================================================
    public void deleteTarea(String id,
                            Runnable onSuccess,
                            Runnable onFail) {

        if (col == null || id == null) {
            if (onFail != null) onFail.run();
            return;
        }

        col.document(id)
                .delete()
                .addOnSuccessListener(v -> {
                    if (onSuccess != null) onSuccess.run();
                })
                .addOnFailureListener(e -> {
                    if (onFail != null) onFail.run();
                });
    }
}
