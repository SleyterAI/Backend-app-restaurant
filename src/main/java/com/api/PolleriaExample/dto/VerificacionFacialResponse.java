package com.api.PolleriaExample.dto;


public class VerificacionFacialResponse {

    private boolean coincide;
    private double confianza;
    private String mensaje;

    // Constructor vacío
    public VerificacionFacialResponse() {
    }

    // Constructor con parámetros
    public VerificacionFacialResponse(boolean coincide, double confianza, String mensaje) {
        this.coincide = coincide;
        this.confianza = confianza;
        this.mensaje = mensaje;
    }

    // Constructor simplificado
    public VerificacionFacialResponse(boolean coincide, double confianza) {
        this.coincide = coincide;
        this.confianza = confianza;
        this.mensaje = coincide
                ? "Las imágenes coinciden. Identidad verificada correctamente."
                : "Las imágenes no coinciden. Por favor, intenta nuevamente.";
    }

    // Getters y Setters
    public boolean isCoincide() {
        return coincide;
    }

    public void setCoincide(boolean coincide) {
        this.coincide = coincide;
    }

    public double getConfianza() {
        return confianza;
    }

    public void setConfianza(double confianza) {
        this.confianza = confianza;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
