package com.windos.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> dados) {
        String usuario = dados.get("usuario");
        String senha = dados.get("senha");

        if (usuario != null && !usuario.isBlank() && senha != null && !senha.isBlank()) {
            return Map.of(
                "sucesso", true,
                "mensagem", "Login realizado com sucesso! Bem-vindo, " + usuario
            );
        }

        return Map.of(
            "sucesso", false,
            "mensagem", "Preencha usuário e senha."
        );
    }
}