package de.paus.banking.demo;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @SuppressWarnings("SameReturnValue")
    @GetMapping("/")
    public String redirectToSwagger() {
        // Make sure that opening http://localhost:8080 redirects to the OpenAPI description
        return "redirect:/swagger-ui/index.html";
    }
}
