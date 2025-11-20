package com.example.lab7.registroservice.client;

import com.example.lab7.registroservice.dto.ValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "validacion-service")
public interface ValidacionClient {

    @GetMapping("/validar/dni/{dni}")
    ValidationResponse validarDni(@PathVariable("dni") String dni);

    @GetMapping("/validar/correo/{correo}")
    ValidationResponse validarCorreo(@PathVariable("correo") String correo);
}
