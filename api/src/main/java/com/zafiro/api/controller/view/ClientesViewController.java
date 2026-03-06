package com.zafiro.api.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/clientes")
public class ClientesViewController {

    @GetMapping
    public String index() {
        return "modulos/clientes/index";
    }

}
