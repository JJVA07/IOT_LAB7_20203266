package com.example.lab7.validacionservice.controller;

import com.example.lab7.validacionservice.dto.ValidationResponse;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/validar")
public class ValidacionController {

    private final Firestore firestore;

    public ValidacionController() {
        this.firestore = FirestoreClient.getFirestore();
    }

    // =============================
    // VALIDAR DNI
    // =============================
    @GetMapping("/dni/{dni}")
    public ValidationResponse validarDni(@PathVariable String dni) {

        // 1) Validación de formato
        if (dni == null || !dni.matches("\\d{8}")) {
            return new ValidationResponse(false, "El DNI no tiene un formato válido");
        }

        try {
            // 2) Verificación de duplicado
            ApiFuture<QuerySnapshot> future = firestore.collection("usuarios")
                    .whereEqualTo("dni", dni)
                    .get();

            List<QueryDocumentSnapshot> docs = future.get().getDocuments();

            if (!docs.isEmpty()) {
                return new ValidationResponse(false, "El DNI ya está registrado");
            }

            // DNI válido
            return new ValidationResponse(true, "DNI válido");

        } catch (Exception e) {
            return new ValidationResponse(false, "Error validando DNI");
        }
    }

    // =============================
    // VALIDAR CORREO
    // =============================
    @GetMapping("/correo/{correo}")
    public ValidationResponse validarCorreo(@PathVariable String correo) {

        // Validación dominio
        if (correo == null || !correo.endsWith("@pucp.edu.pe")) {
            return new ValidationResponse(false, "El correo debe ser del dominio @pucp.edu.pe");
        }

        try {
            // Verificar duplicado
            ApiFuture<QuerySnapshot> future = firestore.collection("usuarios")
                    .whereEqualTo("correo", correo)
                    .get();

            List<QueryDocumentSnapshot> docs = future.get().getDocuments();

            if (!docs.isEmpty()) {
                return new ValidationResponse(false, "El correo ya está registrado");
            }

            return new ValidationResponse(true, "Correo válido");

        } catch (Exception e) {
            return new ValidationResponse(false, "Error validando correo");
        }
    }
}
