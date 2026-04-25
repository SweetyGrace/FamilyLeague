package com.example.demo.controller;

import com.example.demo.dto.common.ApiResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Admin utilities and testing.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Utilities", description = "Admin testing and utility endpoints")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final JavaMailSender mailSender;
    private final UserRepository userRepository;

    @PostMapping("/test-email")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Test email configuration", description = "Send a test email to verify SMTP settings (Admin only)")
    public ResponseEntity<ApiResponse<String>> testEmail(@RequestParam String toEmail) {
        log.info("Testing email to: {}", toEmail);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@predictionengine.com");
            message.setTo(toEmail);
            message.setSubject("🧪 Test Email - Prediction Engine");
            message.setText(
                    "Hello!\n\n" +
                    "This is a test email from your Prediction Engine application.\n\n" +
                    "If you're receiving this, your email configuration is working correctly! ✅\n\n" +
                    "Schedulers are now active and will send:\n" +
                    "- Prediction reminders\n" +
                    "- Match results\n" +
                    "- Leaderboard updates\n" +
                    "- Weekly summaries\n\n" +
                    "Best regards,\n" +
                    "Prediction Engine Team"
            );

            mailSender.send(message);
            
            log.info("Test email sent successfully to: {}", toEmail);
            return ResponseEntity.ok(ApiResponse.success(
                    "Test email sent successfully to: " + toEmail + ". Check your inbox!"
            ));

        } catch (Exception e) {
            log.error("Failed to send test email", e);
            return ResponseEntity.ok(ApiResponse.error(
                    "Failed to send test email: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/email-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Check email configuration status", description = "Verify if email service is properly configured")
    public ResponseEntity<ApiResponse<String>> checkEmailStatus() {
        try {
            // Just check if mail sender is configured
            if (mailSender != null) {
                return ResponseEntity.ok(ApiResponse.success(
                        "Email service is configured and ready. SMTP settings are loaded. Use /test-email to verify connection."
                ));
            } else {
                return ResponseEntity.ok(ApiResponse.error(
                        "Email service is not configured"
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(
                    "Error checking email status: " + e.getMessage()
            ));
        }
    }
}
