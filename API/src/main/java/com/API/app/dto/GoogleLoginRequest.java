package com.API.app.dto;

/**
 * DTO para solicitudes de login con Google
 * Contiene el token de Google recibido del frontend
 */
public class GoogleLoginRequest {
    private String idToken;
    private String accessToken;

    public GoogleLoginRequest() {
    }

    public GoogleLoginRequest(String idToken, String accessToken) {
        this.idToken = idToken;
        this.accessToken = accessToken;
    }

    public String getIdToken() {
        return idToken;
    }

    public void setIdToken(String idToken) {
        this.idToken = idToken;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}
