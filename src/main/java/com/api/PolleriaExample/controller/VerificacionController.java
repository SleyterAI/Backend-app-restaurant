package com.api.PolleriaExample.controller;

import com.api.PolleriaExample.dto.VerificacionFacialRequest;
import com.api.PolleriaExample.dto.VerificacionFacialResponse;
import com.api.PolleriaExample.service.VerificacionFacialService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verificacion")
@CrossOrigin(origins = "http://localhost:4200")
public class VerificacionController {

    @Autowired
    private VerificacionFacialService verificacionFacialService;

    @PostMapping("/facial")
    public ResponseEntity<?> verificarRostros(@Valid @RequestBody VerificacionFacialRequest request) {
        try {
            VerificacionFacialResponse response = verificacionFacialService.verificarRostros(
                    request.getFotoDni(),
                    request.getFotoSelfie()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new VerificacionFacialResponse(false, 0.0,
                            "Error al verificar las imágenes: " + e.getMessage()));
        }
    }
}
