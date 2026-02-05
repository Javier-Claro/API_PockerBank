package com.API.app.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Servicio para el envío de emails en el sistema bancario.
 * Configurado para apuntar correctamente a la carpeta del Frontend.
 */
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    
    // IMPORTANTE: Se añade la carpeta intermedia para evitar el error "Cannot GET"
    private static final String FRONTEND_URL = "http://localhost:5500";

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envía un email de confirmación de registro.
     */
    public void sendConfirmationEmail(String to, String token) {
        if (to == null || to.isEmpty()) {
            System.err.println("Error: Dirección de email no válida");
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");
            
            String url = FRONTEND_URL + "/confirmacion.html?token=" + token;
            
            helper.setTo(to);
            helper.setSubject("Activa tu cuenta - PocketBank");
            
            String htmlContent = "<h1>¡Bienvenido a PocketBank!</h1>" +
                                 "<p>Para activar tu cuenta y recibir tus 500€ de bienvenida, haz clic en el botón:</p>" +
                                 "<a href='" + url + "' style='background-color: #10b981; color: white; padding: 12px 25px; text-decoration: none; border-radius: 5px; display: inline-block;'>Activar Mi Cuenta</a>" +
                                 "<p style='margin-top:20px;'>O copia este enlace: <br>" + url + "</p>";
            
            helper.setText(htmlContent, true);
            mailSender.send(message);
            System.out.println("Email de confirmación enviado a: " + to);
        } catch (Exception e) {
            System.err.println("Error al enviar email: " + e.getMessage());
        }
    }

    /**
     * Envía un email de recuperación de contraseña.
     */
    public void sendPasswordResetEmail(String to, String token) {
        if (to == null || to.isEmpty()) {
            System.err.println("Error: Dirección de email no válida");
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");
            
            String url = FRONTEND_URL + "/reset-password.html?token=" + token;
            
            helper.setTo(to);
            helper.setSubject("Recupera tu contraseña - PocketBank");
            
            String htmlContent = "<h3>Restablecer Contraseña</h3>" +
                                 "<p>Haz clic abajo para cambiar tu contraseña:</p>" +
                                 "<a href='" + url + "' style='background-color: #764ba2; color: white; padding: 12px 25px; text-decoration: none; border-radius: 5px; display: inline-block;'>Restablecer Ahora</a>" +
                                 "<p style='margin-top:20px;'>Enlace directo: " + url + "</p>";
            
            helper.setText(htmlContent, true);
            mailSender.send(message);
            System.out.println("Email de recuperación enviado a: " + to);
        } catch (Exception e) {
            System.err.println("Error al enviar email: " + e.getMessage());
        }
    }
}