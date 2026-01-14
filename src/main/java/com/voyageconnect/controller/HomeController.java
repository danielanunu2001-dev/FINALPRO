package com.voyageconnect.controller; 
 
import org.springframework.stereotype.Controller; 
import org.springframework.ui.Model; 
import org.springframework.web.bind.annotation.GetMapping; 
 
@Controller 
public class HomeController { 
    @GetMapping("/") 
    public String home(Model model) { 
        model.addAttribute("message", "Welcome to VoyageConnect - Travel Agency Platform!"); 
        return "index"; 
    } 
} 
