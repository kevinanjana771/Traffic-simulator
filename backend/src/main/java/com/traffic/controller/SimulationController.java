package com.traffic.controller;

import com.traffic.model.TrafficLight;
import com.traffic.model.Vehicle;
import com.traffic.service.SimulationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SimulationController {

    @Autowired
    private SimulationService simulationService;

    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("vehicles", simulationService.getVehicles());
        status.put("lights", simulationService.getLights());
        status.put("pedestrians", simulationService.getPedestrians());
        return status;
    }
}