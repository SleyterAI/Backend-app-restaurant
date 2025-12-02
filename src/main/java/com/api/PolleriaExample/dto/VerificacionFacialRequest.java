package com.api.PolleriaExample.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerificacionFacialRequest {

    @NotBlank(message = "La foto del DNI es requerida")
    private String fotoDni; // Base64

    @NotBlank(message = "La foto selfie es requerida")
    private String fotoSelfie; // Base64
}