package com.example.IronWall.Controller;

import com.example.IronWall.DTOClasses.HQLoginRequest;
import com.example.IronWall.DTOClasses.HQRegisterRequest;
import com.example.IronWall.DTOClasses.HQResponse;
import com.example.IronWall.Entities.Headquarters;
import com.example.IronWall.Service.HeadquartersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hq")
@CrossOrigin(origins = "*")
public class HeadquartersController {

    @Autowired
    private HeadquartersService headquartersService;

    @PostMapping("/register")
    public ResponseEntity<HQResponse> register(@RequestBody HQRegisterRequest request) {
        HQResponse response = headquartersService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<HQResponse> login(@RequestBody HQLoginRequest request) {
        HQResponse response = headquartersService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/info")
    public ResponseEntity<Headquarters> getHQInfo() {
        Headquarters hq = headquartersService.getHeadquarters();
        return ResponseEntity.ok(hq);
    }
}
