package com.example.IronWall.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
@CrossOrigin(origins = "*")
@Controller
@RequestMapping("/admin")
public class AdminController {

    // Static credentials (you can later store in MongoDB)
    private static final String ADMIN_USERNAME = "admin@gmail.com";
    private static final String ADMIN_PASSWORD = "password123";

    @GetMapping("/login")
    public String loginPage() {
        return "admin-login"; // maps to admin-login.html
    }

    @PostMapping("/login")
    @ResponseBody
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session) {
        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            session.setAttribute("admin", true);
            return "Login successful! <a href='/admin/dashboard'>Go to Dashboard</a>";
        } else {
            return "Invalid credentials!";
        }
    }

    @GetMapping("/dashboard")
    @ResponseBody
    public String dashboard(HttpSession session) {
        if (session.getAttribute("admin") != null) {
            return "<h1>Admin Dashboard</h1>" +
                    "<p>Welcome, Admin!</p>" +
                    "<a href='/admin/logout'>Logout</a>";
        }
        return "Unauthorized! Please <a href='/admin/login'>login</a>.";
    }

    @GetMapping("/logout")
    @ResponseBody
    public String logout(HttpSession session) {
        session.invalidate();
        return "Logged out successfully. <a href='/admin/login'>Login again</a>";
    }
}
