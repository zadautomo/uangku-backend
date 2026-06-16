package com.uangku.app.Controller;

import com.uangku.app.model.User;
import com.uangku.app.model.LoginRequest;
import com.uangku.app.Repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // URL: POST http://localhost:8080/api/auth/login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // 1. Cari user di database berdasarkan username
        Optional<User> userOptional = userRepository.findByUsername(request.getUsername());

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            
            // 2. Cocokkan password (sementara pakai plain text sesuai isi database dummy kamu kemarin)
            if (user.getPassword().equals(request.getPassword())) {
                
                // Jika sukses, kirim status OK dan data user beserta id-nya untuk disimpan di browser
                Map<String, Object> response = new HashMap<>();
                response.put("status", "success");
                response.put("message", "Login berhasil!");
                response.put("userId", user.getId());
                response.put("nama", user.getUsername());
                
                return ResponseEntity.ok(response);
            }
        }

        // Jika salah username atau password, kirim status error Unauthorized (401)
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("status", "error");
        errorResponse.put("message", "Username atau Password salah!");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }
      
        // URL: POST http://localhost:8080/api/auth/register
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User userBaru) {
        Map<String, String> response = new HashMap<>();

        // 1. Cek dulu apakah username sudah ada yang pakai di database
        if (userRepository.findByUsername(userBaru.getUsername()).isPresent()) {
            response.put("status", "error");
            response.put("message", "Username sudah terdaftar! Gunakan nama lain.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // 2. Jika aman, simpan user baru tersebut ke MySQL
        userRepository.save(userBaru);

        response.put("status", "success");
        response.put("message", "Pendaftaran berhasil! Silakan login.");
        return ResponseEntity.ok(response);
    }
}