package com.API.app.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio para verificar tokens de Google OAuth2
 */
@Service
public class GoogleOAuthService {

    @Value("${spring.security.oauth2.client.registration.google.client-id:}")
    private String googleClientId;

    /**
     * Verifica el token de Google y extrae la información del usuario
     * @param idToken Token enviado por el cliente
     * @return Map con la información del usuario (email, name, etc.)
     * @throws GeneralSecurityException si hay error de seguridad
     * @throws IOException si hay error de IO
     */
    public Map<String, Object> verifyToken(String idToken) throws GeneralSecurityException, IOException {
        if (googleClientId == null || googleClientId.isEmpty()) {
            throw new IllegalStateException("Google OAuth client ID not configured");
        }

        if (idToken == null || idToken.isEmpty()) {
            throw new GeneralSecurityException("Invalid token");
        }

        try {
            // Parse manual del JWT para desarrollo/testing
            // En producción, usar: com.google.auth.oauth2.GoogleIdTokenVerifier
            Map<String, Object> claims = parseJWT(idToken);
            
            if (claims == null || claims.isEmpty()) {
                throw new GeneralSecurityException("Could not parse token");
            }

            return claims;
        } catch (Exception e) {
            throw new GeneralSecurityException("Failed to verify token: " + e.getMessage(), e);
        }
    }

    /**
     * Parse básico de JWT para desarrollo
     * En producción usar GoogleIdTokenVerifier.verify()
     */
    private Map<String, Object> parseJWT(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return new HashMap<>();
            }

            // Decodificar payload (segunda parte)
            String payload = parts[1];
            // Agregar padding si es necesario
            int padding = 4 - (payload.length() % 4);
            if (padding != 4) {
                payload += "=".repeat(padding);
            }

            byte[] decodedBytes = Base64.getDecoder().decode(payload);
            String decodedString = new String(decodedBytes);

            // Parse JSON simple (en producción usar JSON library)
            Map<String, Object> claims = new HashMap<>();
            claims.put("email", extractJsonValue(decodedString, "email"));
            claims.put("name", extractJsonValue(decodedString, "name"));
            claims.put("sub", extractJsonValue(decodedString, "sub"));
            
            return claims;
        } catch (Exception e) {
            System.err.println("Error parsing JWT: " + e.getMessage());
            return new HashMap<>();
        }
    }

    /**
     * Extrae un valor de un JSON string simple
     */
    private String extractJsonValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\":\"";
            int startIdx = json.indexOf(searchKey);
            if (startIdx == -1) {
                return "";
            }
            
            startIdx += searchKey.length();
            int endIdx = json.indexOf("\"", startIdx);
            
            if (endIdx == -1) {
                return "";
            }
            
            return json.substring(startIdx, endIdx);
        } catch (Exception e) {
            return "";
        }
    }
}
