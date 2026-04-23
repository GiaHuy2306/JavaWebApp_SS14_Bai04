package com.session14_bai04.controller;

import com.session14_bai04.service.CheckoutService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam Long productId,
                           @RequestParam int quantity,
                           Model model) {

        String result = checkoutService.checkout(productId, quantity);
        model.addAttribute("message", result);

        return "index";
    }
}
