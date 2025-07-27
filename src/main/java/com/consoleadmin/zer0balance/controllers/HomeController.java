package com.consoleadmin.zer0balance.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/status", "/health"} )
public class HomeController {

    @GetMapping
    public String healthCheck(){
        return "Zer0Balance Server : CONSOLEADMIN !";
    }

}
