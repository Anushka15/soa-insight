package com.example.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;

@Controller
class SoaInsightControllerWebApp {

    @GetMapping("/")
    public String home() {//home(Model model, Authentication auth) {
        //model.addAttribute("auth", auth);
        return "home";
    }

    @GetMapping("/courses")
    public String course() {//courses(Model model, Authentication auth) {
        //model.addAttribute("auth", auth);
        return "courses";
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')")
    public String getUsersPage(Model model, Authentication authentication) {
        if (authentication != null) {
            model.addAttribute("userRole", authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("STUDENT"));
            model.addAttribute("username", authentication.getName());
        }
        return "users";
    }

    @GetMapping("/login")
    public String getLoginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String getRegisterPage() {
        return "register";
    }
//    @GetMapping("/logout")
//    public String logout() {
//        return "logout";
//    }


    @GetMapping("/manage-courses")
    public String manageCourses() {//manageCourses(Model model, Authentication auth) {
//        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"))) {
//            model.addAttribute("auth", auth);
//            return "manage_courses";
//        }
        return "redirect:/";
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String admin() {//admin(Model model, Authentication auth) {
//        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
//            model.addAttribute("auth", auth);
//            return "admin";
//        }
        return "redirect:/";
    }

}