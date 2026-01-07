package com.example.IronWall.Service;

import com.example.IronWall.DTOClasses.HQLoginRequest;
import com.example.IronWall.DTOClasses.HQRegisterRequest;
import com.example.IronWall.DTOClasses.HQResponse;
import com.example.IronWall.Entities.Headquarters;
import com.example.IronWall.Repository.HeadquartersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class HeadquartersService {

    @Autowired
    private HeadquartersRepository headquartersRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // HQ Registration (only once)
    public HQResponse register(HQRegisterRequest req) {
        // ✅ Ensure only one HQ record exists
        if (headquartersRepository.count() > 0) {
            return new HQResponse("Headquarters already registered.", false);
        }

        Headquarters hq = new Headquarters();
        hq.setUsername(req.getUsername());
        hq.setEmail(req.getEmail());
        hq.setPassword(passwordEncoder.encode(req.getPassword()));
        hq.setRole("HQ_ADMIN");

        headquartersRepository.save(hq);

        return new HQResponse("Headquarters registered successfully.", true);
    }

    // HQ Login
    public HQResponse login(HQLoginRequest req) {
        Headquarters hq = headquartersRepository.findByUsername(req.getUsername())
                .orElse(null);

        if (hq == null) {
            return new HQResponse("HQ account not found.", false);
        }

        if (!passwordEncoder.matches(req.getPassword(), hq.getPassword())) {
            return new HQResponse("Invalid credentials.", false);
        }

        return new HQResponse("Login successful.", true);
    }

    // Get HQ Info (Optional)
    public Headquarters getHeadquarters() {
        return headquartersRepository.findAll().stream().findFirst().orElse(null);
    }
}
