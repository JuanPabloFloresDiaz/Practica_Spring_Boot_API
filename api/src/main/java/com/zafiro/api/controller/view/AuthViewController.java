package com.zafiro.api.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthViewController {

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    // Aquí puedes agregar un mapping para registro si lo necesitas
    @GetMapping("/registro")
    public String registro() {
        return "auth/registro";
    }
}
