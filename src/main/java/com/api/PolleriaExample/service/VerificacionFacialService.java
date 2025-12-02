package com.api.PolleriaExample.service;

import com.api.PolleriaExample.dto.VerificacionFacialResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Map;

@Service
public class VerificacionFacialService {

    @Value("${facenet.api.url:http://localhost:5000}")
    private String facenetApiUrl;

    private final RestTemplate restTemplate;

    public VerificacionFacialService() {
        this.restTemplate = new RestTemplate();
    }

    public VerificacionFacialResponse verificarRostros(String fotoDniBase64, String fotoSelfieBase64) {
        try {
            // Remover el prefijo "data:image/...;base64," si existe
            String fotoDni = limpiarBase64(fotoDniBase64);
            String fotoSelfie = limpiarBase64(fotoSelfieBase64);

            // Convertir Base64 a bytes
            byte[] dniBytes = Base64.getDecoder().decode(fotoDni);
            byte[] selfieBytes = Base64.getDecoder().decode(fotoSelfie);

            // Preparar la petición para el servicio de Python
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("dni_image", new ByteArrayResource(dniBytes) {
                @Override
                public String getFilename() {
                    return "dni.jpg";
                }
            });
            body.add("selfie_image", new ByteArrayResource(selfieBytes) {
                @Override
                public String getFilename() {
                    return "selfie.jpg";
                }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            // Llamar al servicio de Python con FaceNet
            String url = facenetApiUrl + "/api/verify";
            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> resultado = response.getBody();

                boolean coincide = (Boolean) resultado.get("coincide");
                double confianza = ((Number) resultado.get("confianza")).doubleValue();

                return new VerificacionFacialResponse(coincide, confianza);
            } else {
                throw new RuntimeException("Error en la respuesta del servicio de verificación facial");
            }

        } catch (Exception e) {
            System.err.println("Error en verificación facial: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al procesar las imágenes: " + e.getMessage());
        }
    }

    private String limpiarBase64(String base64String) {
        if (base64String.contains(",")) {
            return base64String.split(",")[1];
        }
        return base64String;
    }
}