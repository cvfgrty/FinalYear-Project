package com.example.demo;

import java.util.Map;
import java.util.logging.Logger;

import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api")
public class EquipmentApiController {

    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(EquipmentApiController.class);

    @PostMapping("/set-equipment")
    public ResponseEntity<String> setEquipment(
            @RequestBody Map<String, Object> payload,
            HttpSession session) {
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            String equipmentJson = mapper.writeValueAsString(payload.get("equipment"));
            
            // Store in server session
            session.setAttribute("currentEquipment", equipmentJson);
            logger.info("Equipment data stored in session: {}");
            
            return ResponseEntity.ok("Equipment data stored successfully");
        } catch (Exception e) {
            ((org.slf4j.Logger) logger).error("Error storing equipment data", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error storing equipment data");
        }
    }
}