package com.example.IronWall.Controller;

import com.example.IronWall.Entities.LogEntry;
import com.example.IronWall.Entities.UserAccount;
import com.example.IronWall.Service.LogService;
import com.example.IronWall.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {
    @Autowired
    private LogService logService;
    @Autowired
    private UserService userService;

    @GetMapping("/get-all")
    public List<LogEntry> getAllLogs() {
        return logService.getLogs();
    }

    @PutMapping("/block/{email}")
    public UserAccount blockUser(@PathVariable String email) {
        return userService.blockUser(email);
    }
}
