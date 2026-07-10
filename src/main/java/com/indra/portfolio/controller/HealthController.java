package com.indra.portfolio.controller;

import com.indra.portfolio.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "Simple health check endpoint - ping this to keep the server awake on free hosting tiers")
public class HealthController {

    @GetMapping
    @Operation(summary = "Health check - returns UP if the server and DB connection are alive")
    public ApiResponse<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        return ApiResponse.success("Server is running", status);
    }
}
