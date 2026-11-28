package com.windos.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StatusController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of(
            "sistema", "WindOS",
            "status", "online",
            "camada", "backend-base-sem-mapeamento"
        );
    }
}