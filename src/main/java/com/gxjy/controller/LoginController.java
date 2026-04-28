package com.gxjy.controller;

import com.gxjy.entity.User;
import com.gxjy.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Controller
public class LoginController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "timeout", required = false) String timeout,
                        Model model) {
        if (error != null) {
            model.addAttribute("error", "用户名或密码错误");
        }
        if (timeout != null) {
            model.addAttribute("error", "登录已过期，请重新登录");
        }
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }
        return "redirect:/login?logout=true";
    }

    @GetMapping("/index")
    public String index(Model model, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        model.addAttribute("user", user);
        
        String role = "";
        if (user != null && user.getUserRole() != null) {
            role = user.getUserRole().getRoleCode();
        }
        
        if ("ADMIN".equals(role)) {
            return "admin/index";
        } else if ("TEACHER".equals(role)) {
            return "teacher/index";
        } else if ("STUDENT".equals(role)) {
            return "student/index";
        }
        
        return "index";
    }
}
