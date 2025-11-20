package com.example.lab7.registroservice.controller;

import com.example.lab7.registroservice.client.ValidacionClient;
import com.example.lab7.registroservice.dto.RegistroRequest;
import com.example.lab7.registroservice.dto.RegistroResponse;
import com.example.lab7.registroservice.dto.ValidationResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/registro")
public class RegistroController {

    private final ValidacionClient validacionClient;

    public RegistroController(ValidacionClient validacionClient) {
        this.validacionClient = validacionClient;
    }

    @PostMapping
    public ResponseEntity<RegistroResponse> registrar(@RequestBody RegistroRequest request) {

        // 1) Validar DNI llamando al microservicio validacion-service
        ValidationResponse resDni = validacionClient.validarDni(request.getDni());
        if (!resDni.isExito()) {   // AHORA USAMOS isExito()
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new RegistroResponse(false, resDni.getMensaje()));
        }

        // 2) Validar correo llamando al microservicio validacion-service
        ValidationResponse resCorreo = validacionClient.validarCorreo(request.getCorreo());
        if (!resCorreo.isExito()) {   // AHORA USAMOS isExito()
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new RegistroResponse(false, resCorreo.getMensaje()));
        }

        // 3) Si todo OK → devolver éxito
        return ResponseEntity.ok(
                new RegistroResponse(true, "Validaciones correctas. Puede registrar el usuario en Firebase.")
        );
    }
}
