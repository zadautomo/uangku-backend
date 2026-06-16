package com.uangku.app.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Mematikan CSRF sementara agar frontend bisa mengirim data POST API tanpa token
            .csrf(csrf -> csrf.disable())
            // Mengatur izin akses URL
            .authorizeHttpRequests(auth -> auth
                // Izinkan semua orang mengakses halaman index.html, static assets, dan seluruh API keuangan
                .requestMatchers("/", "/index.html", "/static/**", "/api/keuangan/**").permitAll()
                // Sisa URL lainnya wajib login (jika nanti dikembangkan lebih lanjut)
                .anyRequest().permitAll()
            )
            // Mematikan form login bawaan Spring Security yang menghadang di layar kamu
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }
}