package com.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

//    @GetMapping("/logout")
//    public String logout() {
//        return "logout";
//    }

    @GetMapping("/users")
    public String users() {//courses(Model model, Authentication auth) {
        //model.addAttribute("auth", auth);
        return "users";
    }

    @GetMapping("/manage-courses")
    public String manageCourses() {//manageCourses(Model model, Authentication auth) {
//        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"))) {
//            model.addAttribute("auth", auth);
//            return "manage_courses";
//        }
        return "manage_courses";
    }

    @GetMapping("/admin")
    public String admin() {//admin(Model model, Authentication auth) {
//        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
//            model.addAttribute("auth", auth);
//            return "admin";
//        }
        return "redirect:/";
    }

}