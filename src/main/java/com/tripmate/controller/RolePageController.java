package com.tripmate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RolePageController {
    @GetMapping({"/login", "/register", "/stays", "/bookings", "/admin/login", "/admin/dashboard",
            "/admin/users", "/admin/destinations", "/admin/attractions", "/admin/stays", "/admin/trips",
            "/admin/reviews", "/user/dashboard", "/user/profile"})
    public String rolePage() {
        return "forward:/index.html";
    }
}
