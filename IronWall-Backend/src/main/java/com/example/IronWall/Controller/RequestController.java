package com.example.IronWall.Controller;

import com.example.IronWall.Entities.Request;
import com.example.IronWall.Service.RequestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;
    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @GetMapping("/pending")
    public List<Request> getPendingRequests() {
        return  requestService.getPendingRequests();
    }
    @GetMapping("/approved")
        public List<Request> getApprovedRequests() {
        return  requestService.getApprovedRequests();
    }
    @GetMapping("/rejected")
    public List<Request> getRejectedRequests() {
        return  requestService.getRejectedRequests();
    }

    @PostMapping
    public Request createRequest(@RequestBody Request request) {
        return requestService.save(request);
    }

}
