package com.project.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class PlacingController {

  
    @GetMapping("/placing")
    public String placingPage(Model model) {
      
        return "placing";
    }

   
}
