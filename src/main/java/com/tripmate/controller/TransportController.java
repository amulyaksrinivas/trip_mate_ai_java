package com.tripmate.controller;

import com.tripmate.service.TransportService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transport")
public class TransportController {
    private final TransportService transport;

    public TransportController(TransportService transport) {
        this.transport = transport;
    }

    @GetMapping
    public List<Map<String, Object>> options(@RequestParam(required = false) Long destinationId,
            @RequestParam(required = false) String mode,
            @RequestParam(required = false) String from) {
        return transport.forDestination(destinationId, mode, from);
    }

    @GetMapping("/modes")
    public List<String> modes() {
        return TransportService.MODES;
    }
}
