package com.example.Backend.controller;

import com.example.Backend.dto.LoginDTO;
import com.example.Backend.dto.LoginResponseDTO;
import com.example.Backend.dto.RegisterCustomerDTO;
import com.example.Backend.dto.auth.ChangePasswordDTO;
import com.example.Backend.dto.auth.RegisterManagerDTO;
import com.example.Backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    @Autowired
    AuthService authService;

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void register(
            @RequestPart("firstName") String firstName,
            @RequestPart("lastName") String lastName,
            @RequestPart("email") String email,
            @RequestPart("password") String password,
            @RequestPart("profileImage") MultipartFile image
    ) {
        RegisterCustomerDTO dto = new RegisterCustomerDTO();
        dto.setFirstName(firstName);
        dto.setLastName(lastName);
        dto.setEmail(email);
        dto.setPassword(password);
        authService.register(dto, image);
    }


    @PostMapping("/login")
    public LoginResponseDTO login(@RequestBody LoginDTO dto) {
        return authService.login(dto);
    }

//    @GetMapping("/activate")
//    public void activate(@RequestParam String token) {
//        authService.activate(token);
//    }
    @GetMapping("/activate")
    public ResponseEntity<String> activateAccount(@RequestParam("token") String token) {
        try {
            authService.activate(token);
//            String successHtml = "<html><body>"
//                    + "<h1>Account Activated Successfully!</h1>"
//                    + "<p>Your SmartFactory account has been successfully activated. You can now close this page and log in to the app.</p>"
//                    + "<p>Thank you!</p>"
//                    + "</body></html>";
            String successHtml = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <title>Account Activated</title>
              <style>
                body {
                  margin: 0;
                  padding: 0;
                  font-family: Inter, Arial, sans-serif;
                  background: #F5F6F8;
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  height: 100vh;
                }
                .card {
                  background: #ffffff;
                  padding: 40px 48px;
                  border-radius: 14px;
                  max-width: 460px;
                  text-align: center;
                  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.12);
                }
                h1 {
                  color: #001E50;
                  margin-bottom: 16px;
                  font-size: 26px;
                }
                p {
                  color: #333333;
                  font-size: 15px;
                  line-height: 1.6;
                  margin-bottom: 20px;
                }
                .success {
                  font-size: 42px;
                  margin-bottom: 16px;
                }
                .note {
                  font-size: 13px;
                  color: #6b7280;
                }
              </style>
            </head>
            <body>
              <div class="card">
                <div class="success">✅</div>
                <h1>Account Activated</h1>
                <p>
                  Your <strong>Smart Factory</strong> account has been successfully activated.
                  You can now log in and start using the platform.
                </p>
                <p class="note">
                  You may safely close this page.
                </p>
              </div>
            </body>
            </html>
            """;
            return ResponseEntity.ok().body(successHtml);
        } catch (RuntimeException e) {
//            String errorHtml = "<html><body>"
//                    + "<h1>Account Activation Failed!</h1>"
//                    + "<p>An error occurred during activation: " + e.getMessage() + "</p>"
//                    + "<p>Please ensure you are using a valid and unexpired activation link. If the link has expired, you will need to re-register.</p>"
//                    + "</body></html>";
            String errorHtml = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <title>Activation Failed</title>
              <style>
                body {
                  margin: 0;
                  padding: 0;
                  font-family: Inter, Arial, sans-serif;
                  background: #F5F6F8;
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  height: 100vh;
                }
                .card {
                  background: #ffffff;
                  padding: 40px 48px;
                  border-radius: 14px;
                  max-width: 460px;
                  text-align: center;
                  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.12);
                }
                h1 {
                  color: #B00020;
                  margin-bottom: 16px;
                  font-size: 26px;
                }
                p {
                  color: #333333;
                  font-size: 15px;
                  line-height: 1.6;
                  margin-bottom: 16px;
                }
                .error {
                  font-size: 42px;
                  margin-bottom: 16px;
                }
                .note {
                  font-size: 13px;
                  color: #6b7280;
                }
              </style>
            </head>
            <body>
              <div class="card">
                <div class="error">❌</div>
                <h1>Activation Failed</h1>
                <p>
                  The activation link is invalid or has expired.
                </p>
                <p class="note">
                  Please register again to receive a new activation email.
                </p>
              </div>
            </body>
            </html>
            """;
            return ResponseEntity.badRequest().body(errorHtml);
        }
    }


    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(@RequestBody ChangePasswordDTO dto) {
        authService.changePassword(dto.getPassword());
        return ResponseEntity.noContent().build();
    }


    @PreAuthorize("hasRole('SUPER_MANAGER')")
    @PostMapping(value = "/register-manager", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> registerManager(
            @RequestPart("firstName") String firstName,
            @RequestPart("lastName") String lastName,
            @RequestPart("email") String email,
            @RequestPart("password") String password,
            @RequestPart("profileImage") MultipartFile image
    ) {
        RegisterManagerDTO dto = new RegisterManagerDTO();
        dto.setFirstName(firstName);
        dto.setLastName(lastName);
        dto.setEmail(email);
        dto.setPassword(password);
        authService.registerManager(dto, image);

        return ResponseEntity.noContent().build();
    }

}

