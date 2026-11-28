package com.inverntory.authservice.controllers;

import com.inverntory.authservice.services.impl.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/**")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping(name = "/id")
    public String getOrderId(){
        return orderService.getOrderId();
    }
}
