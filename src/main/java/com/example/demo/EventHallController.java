package com.example.demo;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.Base64;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@CrossOrigin(origins = "http://localhost:8080") // Enable CORS
@Controller
@RequestMapping({"/event-halls", "/"})
public class EventHallController {
    private static final Logger logger = LoggerFactory.getLogger(EventHallController.class);

    @Autowired
    private EventHallRepository eventHallRepo;
    @Autowired
    private PaymentRepository paymentRepo;
    // Add a new event hall
    @Autowired
    private PaymentService paymentService;
   @Autowired 
   private BookingRepository bookingRepo;
   @PostMapping("/eventhalls")
   public ResponseEntity<String> addEventHall(
           @RequestParam String hallType,
           @RequestParam String location,
           @RequestParam int seatingCapacity,
           @RequestParam double pricePerHour,
           @RequestParam("image") MultipartFile image,
           @RequestParam String availableFrom,
           @RequestParam String availableTo) throws IOException {

       // Validate dates
       LocalDate fromDate;
       LocalDate toDate;
       try {
           fromDate = LocalDate.parse(availableFrom);
           toDate = LocalDate.parse(availableTo);
           
           if (fromDate.isAfter(toDate)) {
               return ResponseEntity.badRequest().body("Available From date must be before Available To date");
           }
       } catch (Exception e) {
           return ResponseEntity.badRequest().body("Invalid date format. Please use YYYY-MM-DD");
       }

       if (image == null || image.isEmpty()) {
           return ResponseEntity.badRequest().body("Image file is required");
       }

       EventHallEntity eventHall = new EventHallEntity();
       eventHall.setHallType(hallType);
       eventHall.setLocation(location);
       eventHall.setSeatingCapacity(seatingCapacity);
       eventHall.setPricePerHour(pricePerHour);
       eventHall.setImage(image.getBytes());
       eventHall.setAvailableFrom(fromDate);
       eventHall.setAvailableTo(toDate);

       eventHallRepo.save(eventHall);
       return ResponseEntity.ok("Event hall added successfully");
   }
    // Get all event halls or filter by category
    @GetMapping("/eventhalls")
    public ResponseEntity<List<Map<String, Object>>> getEventHallsByCategory(
            @RequestParam(required = false) String category) {

        logger.info("Fetching event halls for category: {}", category);

        List<EventHallEntity> allHalls = eventHallRepo.findAll();
        List<EventHallEntity> categorizedHalls = new ArrayList<>();

        if (category != null) {
            switch (category.toLowerCase()) {
                case "premium":
                    categorizedHalls = allHalls.stream()
                        .filter(hall -> hall.getPricePerHour() >= 900 && hall.getPricePerHour() <= 1000)
                        .collect(Collectors.toList());
                    break;
                case "mid-range":
                    categorizedHalls = allHalls.stream()
                        .filter(hall -> hall.getPricePerHour() >= 600 && hall.getPricePerHour() <= 800)
                        .collect(Collectors.toList());
                    break;
                case "budget-friendly":
                    categorizedHalls = allHalls.stream()
                        .filter(hall -> hall.getPricePerHour() < 600)
                        .collect(Collectors.toList());
                    break;
                default:
                    categorizedHalls = allHalls; // Return all halls if no valid category is specified
                    break;
            }
        } else {
            categorizedHalls = allHalls; // Return all halls if no category is specified
        }

        // Convert the filtered halls to a list of maps for the response
        List<Map<String, Object>> hallList = new ArrayList<>();
        for (EventHallEntity hall : categorizedHalls) {
            Map<String, Object> hallData = new HashMap<>();
            hallData.put("id", hall.getId());
            hallData.put("hallType", hall.getHallType());
            hallData.put("location", hall.getLocation());
            hallData.put("seatingCapacity", hall.getSeatingCapacity());
            hallData.put("pricePerHour", hall.getPricePerHour());
            hallData.put("availableFrom", hall.getAvailableFrom().toString());
            hallData.put("availableTo", hall.getAvailableTo().toString());
            hallData.put("image", hall.getImage() != null ?
                    Base64.getEncoder().encodeToString(hall.getImage()) : null);
            hallList.add(hallData);
        }

        return ResponseEntity.ok(hallList);
    }

    // Get event hall by ID
    @GetMapping("/{id}")
    public ResponseEntity<EventHallEntity> getEventHallById(@PathVariable int id) {
        return eventHallRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update an event hall
    @PutMapping("/{id}")
    public ResponseEntity<EventHallEntity> updateEventHall(@PathVariable int id,
                                                         @RequestBody EventHallEntity updatedHall) {
        return eventHallRepo.findById(id).map(existingHall -> {
            // Validate dates
            if (updatedHall.getAvailableFrom().isAfter(updatedHall.getAvailableTo())) {
                throw new IllegalArgumentException("Available From date must be before Available To date");
            }
            
            existingHall.setHallType(updatedHall.getHallType());
            existingHall.setLocation(updatedHall.getLocation());
            existingHall.setSeatingCapacity(updatedHall.getSeatingCapacity());
            existingHall.setPricePerHour(updatedHall.getPricePerHour());
            existingHall.setAvailableFrom(updatedHall.getAvailableFrom());
            existingHall.setAvailableTo(updatedHall.getAvailableTo());
            
            if (updatedHall.getImage() != null) {
                existingHall.setImage(updatedHall.getImage());
            }

            EventHallEntity savedHall = eventHallRepo.save(existingHall);
            return ResponseEntity.ok(savedHall);
        }).orElse(ResponseEntity.notFound().build());
    }
    // Delete an event hall
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEventHall(@PathVariable int id) {
        EventHallEntity existingHall = eventHallRepo.findById(id).orElse(null);
        if (existingHall == null) {
            return ResponseEntity.notFound().build();
        }
        eventHallRepo.delete(existingHall);
        return ResponseEntity.noContent().build();
    }

    // Calculate event hall price based on duration
    @GetMapping("/calculate-price")
    public ResponseEntity<Map<String, Object>> calculatePrice(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam double pricePerHour) {

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        if (start.isAfter(end)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Start date must be before end date"));
        }

        long hours = ChronoUnit.DAYS.between(start, end) * 24; // Assuming full-day booking
        double totalPrice = pricePerHour * hours;

        Map<String, Object> response = new HashMap<>();
        response.put("price", totalPrice);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/equipment")
    public String equipment(
            @RequestParam(required = false, defaultValue = "0") Integer id,
            @RequestParam(required = false) String hallType,
            @RequestParam(required = false, defaultValue = "Main Venue") String location,
            @RequestParam(required = false, defaultValue = "100") double pricePerHour,
            @RequestParam(required = false) String availableFrom,
            @RequestParam(required = false) String availableTo,
            @RequestParam(required = false) Boolean updated,
            @RequestParam(required = false) Integer equipmentId,
            @RequestParam(required = false) Double newPrice,
            Model model,
            HttpSession session) {

        // Handle updates from save
        if (updated != null && updated && equipmentId != null && newPrice != null) {
            try {
                Object equipmentObj = session.getAttribute("selectedEquipment");
                if (equipmentObj instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> equipmentList = (List<Map<String, Object>>) equipmentObj;
                    
                    // Update the specific equipment
                    equipmentList.stream()
                        .filter(e -> equipmentId.equals(e.get("id")))
                        .findFirst()
                        .ifPresent(e -> e.put("basePrice", newPrice));
                    
                    // Save back to session
                    session.setAttribute("selectedEquipment", equipmentList);
                }
            } catch (Exception e) {
                logger.error("Error updating equipment price", e);
            }
        }

        // Add attributes to model
        model.addAttribute("id", id);
        model.addAttribute("hallType", hallType);
        model.addAttribute("location", location);
        model.addAttribute("pricePerHour", pricePerHour);
        model.addAttribute("availableFrom", availableFrom);
        model.addAttribute("availableTo", availableTo);
        
        return "equipment";
    }

    @GetMapping("/equipment/{type}")
    public String equipmentCustomization(
            @PathVariable String type,
            @RequestParam int hallId,
            @RequestParam String hallType,
            @RequestParam String location,
            @RequestParam double pricePerHour,
            @RequestParam String availableFrom,
            @RequestParam String availableTo,
            HttpSession session,
            Model model) {
        
        // Add common attributes to model
        model.addAttribute("hallId", hallId);
        model.addAttribute("hallType", hallType);
        model.addAttribute("location", location);
        model.addAttribute("pricePerHour", pricePerHour);
        model.addAttribute("availableFrom", availableFrom);
        model.addAttribute("availableTo", availableTo);

        // Convert to lowercase for case-insensitive matching
        String normalizedType = type.toLowerCase().replace(" ", "-");
        
        // Route to the appropriate template based on equipment type
        switch(normalizedType) {
            case "flower-decorations":
                return "flower-decorations";
            case "stage-lighting":
                return "stage-lighting";
            case "premium-sound":
                return "premium-sound";
            case "basic-sound":
                return "basic-sound";
            case "catering":
                return "catering";
            case "projector-screen":
                return "projector-screen";
            case "photo-booth":
                return "photo-booth";
            case "dj-services":
                return "dj-services";
            case "laptop-rentals":
                return "laptop-rentals";
            case "buffet-stations":
                return "buffet-stations";
            default:
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment type not found");
        }
    }
    @GetMapping("/flower-decorations")
    public String flowerDecorations(
    		@RequestParam(required = false) Integer id,
            @RequestParam(required = false) String hallType,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double pricePerHour,
            @RequestParam(required = false) String availableFrom,
            @RequestParam(required = false) String availableTo,
            HttpSession session,
            Model model) {
        
        try {
            // Store parameters in session
            Map<String, Object> params = Map.of(
                "hallId", id,
                "hallType", hallType.trim(),
                "location", location,
                "pricePerHour", pricePerHour,
                "availableFrom", LocalDate.parse(availableFrom),
                "availableTo", LocalDate.parse(availableTo)
            );
            session.setAttribute("flowerParams", params);

            // Add to model
            model.addAllAttributes(params);
            
            return "flower-decorations";
            
        } catch (Exception e) {
            logger.error("Error in flower decorations endpoint", e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Invalid request parameters", e);
        }
    }
    @GetMapping("/equipment/lighting")
    public String lightingCustomization(
            @RequestParam Integer hallId,
            @RequestParam String hallType,
            @RequestParam String location,
            @RequestParam double pricePerHour,
            @RequestParam String availableFrom,
            @RequestParam String availableTo,
            @RequestParam(required = false) Double currentPrice,
            Model model) {
        
        // Decode URL parameters if needed
        String decodedHallType = URLDecoder.decode(hallType, StandardCharsets.UTF_8);
        String decodedLocation = URLDecoder.decode(location, StandardCharsets.UTF_8);
        
        model.addAttribute("hallId", hallId);
        model.addAttribute("hallType", decodedHallType);
        model.addAttribute("location", decodedLocation);
        model.addAttribute("pricePerHour", pricePerHour);
        model.addAttribute("availableFrom", availableFrom);
        model.addAttribute("availableTo", availableTo);
        model.addAttribute("currentPrice", currentPrice != null ? currentPrice : 500.0);
        
        return "stage-lighting";
    }
    @GetMapping("/catering-services")
    public String cateringServices(
            @RequestParam Integer hallId,
            @RequestParam String hallType,
            @RequestParam String location,
            @RequestParam double pricePerHour,
            @RequestParam String availableFrom,
            @RequestParam String availableTo,
            @RequestParam(required = false) Boolean updated,
            @RequestParam(required = false) Integer equipmentId,
            @RequestParam(required = false) Double newPrice,
            HttpSession session,
            Model model) {

        // Add all parameters to model
        model.addAttribute("hallId", hallId);
        model.addAttribute("hallType", hallType);
        model.addAttribute("location", location);
        model.addAttribute("pricePerHour", pricePerHour);
        model.addAttribute("availableFrom", availableFrom);
        model.addAttribute("availableTo", availableTo);
        
        // Handle updates from save
        if (updated != null && updated && equipmentId != null && newPrice != null) {
            try {
                String equipmentJson = (String) session.getAttribute("currentEquipment");
                if (equipmentJson != null) {
                    ObjectMapper mapper = new ObjectMapper();
                    Map<String, Object> equipment = mapper.readValue(equipmentJson, 
                        new TypeReference<Map<String, Object>>() {});
                    equipment.put("basePrice", newPrice);
                    session.setAttribute("currentEquipment", mapper.writeValueAsString(equipment));
                }
            } catch (Exception e) {
                logger.error("Error updating equipment price", e);
            }
        }

        return "Catering Services";
    }
    @PostMapping("/save-catering")
    public String saveCatering(
            @RequestParam Integer hallId,
            @RequestParam String hallType,
            @RequestParam String location,
            @RequestParam String menuType,
            @RequestParam Integer peopleCount,
            @RequestParam String vendor,
            HttpSession session) {
        
        // Create catering data object
        Map<String, Object> cateringData = new HashMap<>();
        cateringData.put("hallId", hallId);
        cateringData.put("hallType", hallType);
        cateringData.put("location", location);
        cateringData.put("menuType", menuType);
        cateringData.put("peopleCount", peopleCount);
        cateringData.put("vendor", vendor);
        
        // Calculate price
        int pricePerPerson = menuType.equals("veg") ? 50 : 70;
        cateringData.put("totalPrice", peopleCount * pricePerPerson);
        
        // Save to session
        session.setAttribute("cateringData", cateringData);
        
        return "redirect:/equipment?updated=true&hallId=" + hallId + "&hallType=" + hallType;
    }
    @GetMapping("/equipment/projector")
    public String projectorCustomization(
            @RequestParam int hallId,
            @RequestParam String hallType,
            @RequestParam String location,
            @RequestParam double pricePerHour,
            @RequestParam String availableFrom,
            @RequestParam String availableTo,
            @RequestParam(required = false) Double currentPrice,
            Model model) {
        
        model.addAttribute("hallId", hallId);
        model.addAttribute("hallType", hallType);
        model.addAttribute("location", location);
        model.addAttribute("pricePerHour", pricePerHour);
        model.addAttribute("availableFrom", availableFrom);
        model.addAttribute("availableTo", availableTo);
        model.addAttribute("currentPrice", currentPrice != null ? currentPrice : 0.0);
        
        return "projector-screen";
    }

    @PostMapping("/save-projector")
    public ResponseEntity<Map<String, Object>> saveProjector(
            @RequestBody Map<String, Object> payload,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validate required fields
            if (!payload.containsKey("screenSize") || !payload.containsKey("hallId")) {
                throw new IllegalArgumentException("Missing required fields");
            }

            int screenSize = Integer.parseInt(payload.get("screenSize").toString());
            double basePrice = calculateProjectorPrice(screenSize);
            double vendorFee = 200.0;
            double totalPrice = basePrice + vendorFee;

            // Create equipment object with all necessary details
            Map<String, Object> equipment = new HashMap<>();
            equipment.put("id", 6);
            equipment.put("name", "Projector & Screen");
            equipment.put("description", "HD projector with " + screenSize + "\" screen");
            equipment.put("basePrice", totalPrice);
            equipment.put("screenSize", screenSize);
            equipment.put("vendorFee", vendorFee);
            equipment.put("image", "https://th.bing.com/th/id/OIP.v4IsLAUbtjOa9Vwokw7fTwHaHa?w=1000&h=1000&rs=1&pid=ImgDetMain");
            equipment.put("detailsPage", "projector");

            // Save to session
            List<Map<String, Object>> selectedEquipment = getOrCreateSelectedEquipment(session);
            
            // Remove existing projector if present
            selectedEquipment.removeIf(item -> item.get("id").equals(6));
            selectedEquipment.add(equipment);
            session.setAttribute("selectedEquipment", selectedEquipment);

            // Prepare response with all equipment details
            response.put("success", true);
            response.put("message", "Projector saved successfully");
            response.put("equipment", equipment);
            response.put("redirectUrl", buildRedirectUrl(payload, totalPrice));
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error saving projector", e);
            response.put("success", false);
            response.put("message", "Error saving projector: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private List<Map<String, Object>> getOrCreateSelectedEquipment(HttpSession session) {
        List<Map<String, Object>> selectedEquipment = new ArrayList<>();
        Object sessionEquipment = session.getAttribute("selectedEquipment");
        
        if (sessionEquipment instanceof List) {
            selectedEquipment = new ArrayList<>((List<Map<String, Object>>) sessionEquipment);
        }
        return selectedEquipment;
    }

    private String buildRedirectUrl(Map<String, Object> payload, double totalPrice) {
        return UriComponentsBuilder.fromPath("/event-halls/equipment")
                .queryParam("id", payload.get("hallId"))
                .queryParam("hallType", payload.get("hallType"))
                .queryParam("location", payload.get("location"))
                .queryParam("pricePerHour", payload.get("pricePerHour"))
                .queryParam("availableFrom", payload.get("availableFrom"))
                .queryParam("availableTo", payload.get("availableTo"))
                .queryParam("updated", true)
                .queryParam("equipmentId", 6)
                .queryParam("newPrice", totalPrice)
                .toUriString();
    }
    private double calculateProjectorPrice(int screenSize) {
        // Price based on screen size
        if (screenSize <= 100) return 500.0;
        if (screenSize <= 150) return 800.0;
        if (screenSize <= 200) return 1200.0;
        return 1500.0; // For screens larger than 200"
    }
    @GetMapping("/flower-decorations.html")
    public RedirectView handleLegacyFlowerDecorations(
            @RequestParam MultiValueMap<String, String> allParams) {
        
        UriComponentsBuilder builder = UriComponentsBuilder
            .fromPath("/flower-decorations")
            .queryParams(allParams);
        
        return new RedirectView(builder.toUriString());
    }
    @GetMapping("/equipment-customization/{equipmentType}")
    public String equipmentCustomization(
            @PathVariable String equipmentType,
            @RequestParam int hallId,
            @RequestParam String hallType,
            @RequestParam String location,
            @RequestParam double pricePerHour,
            @RequestParam String availableFrom,
            @RequestParam String availableTo,
            HttpSession session) {
        
        // Store parameters in session
        Map<String, Object> params = new HashMap<>();
        params.put("hallId", hallId);
        params.put("hallType", hallType);
        params.put("location", location);
        params.put("pricePerHour", pricePerHour);
        params.put("availableFrom", availableFrom);
        params.put("availableTo", availableTo);
        session.setAttribute("customizationParams", params);

        // Route to appropriate template based on equipment type
        switch(equipmentType.toLowerCase()) {
            case "flower-decorations":
                return "flower-decorations";
            case "premium-sound":
                return "premium-sound-customization";
            case "basic-sound":
                return "basic-sound-customization";
            case "Stage Lighting":
                return "basic-sound-customization";
            default:
                throw new IllegalArgumentException("Unknown equipment type: " + equipmentType);
        }
    }
    @PostMapping("/set-equipment")
    public ResponseEntity<String> setEquipment(
            @RequestBody Map<String, Object> requestData,
            HttpSession session) {
        
        try {
            // Extract data from request
            Map<String, Object> equipment = (Map<String, Object>) requestData.get("equipment");
            Integer hallId = (Integer) requestData.get("hallId");
            String hallType = (String) requestData.get("hallType");
            
            // Store in session
            ObjectMapper mapper = new ObjectMapper();
            String equipmentJson = mapper.writeValueAsString(equipment);
            session.setAttribute("currentEquipment", equipmentJson);
            
            return ResponseEntity.ok("Equipment saved successfully");
        } catch (Exception e) {
            logger.error("Error saving equipment", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving equipment");
        }
    }
    @GetMapping("/equipment/photo-booth")
    public String photoBoothCustomization(
            @RequestParam int hallId,
            @RequestParam String hallType,
            @RequestParam String location,
            @RequestParam double pricePerHour,
            @RequestParam String availableFrom,
            @RequestParam String availableTo,
            @RequestParam(required = false) Double currentPrice,
            Model model) {
        
        model.addAllAttributes(Map.of(
            "hallId", hallId,
            "hallType", hallType,
            "location", location,
            "pricePerHour", pricePerHour,
            "availableFrom", availableFrom,
            "availableTo", availableTo,
            "currentPrice", currentPrice != null ? currentPrice : 800.0
        ));
        return "photo-booth";
    }

    @GetMapping("/equipment/dj-services")
    public String djServicesCustomization(
            @RequestParam int hallId,
            @RequestParam String hallType,
            @RequestParam String location,
            @RequestParam double pricePerHour,
            @RequestParam String availableFrom,
            @RequestParam String availableTo,
            @RequestParam(required = false) Double currentPrice,
            Model model) {
        
        model.addAllAttributes(Map.of(
            "hallId", hallId,
            "hallType", hallType,
            "location", location,
            "pricePerHour", pricePerHour,
            "availableFrom", availableFrom,
            "availableTo", availableTo,
            "currentPrice", currentPrice != null ? currentPrice : 2000.0
        ));
        return "dj-services";
    }

    @GetMapping("/equipment/laptop-rentals")
    public String laptopRentalsCustomization(
            @RequestParam int hallId,
            @RequestParam String hallType,
            @RequestParam String location,
            @RequestParam double pricePerHour,
            @RequestParam String availableFrom,
            @RequestParam String availableTo,
            @RequestParam(required = false) Double currentPrice,
            Model model) {
        
        model.addAllAttributes(Map.of(
            "hallId", hallId,
            "hallType", hallType,
            "location", location,
            "pricePerHour", pricePerHour,
            "availableFrom", availableFrom,
            "availableTo", availableTo,
            "currentPrice", currentPrice != null ? currentPrice : 5000.0
        ));
        return "laptop-rentals";
    }

    @PostMapping("/save-equipment")
    public ResponseEntity<Map<String, Object>> saveEquipment(
            @RequestBody Map<String, Object> payload,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (!payload.containsKey("equipment")) {
                throw new IllegalArgumentException("Equipment data is required");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> equipment = (Map<String, Object>) payload.get("equipment");
            
            List<Map<String, Object>> selectedEquipment = new ArrayList<>();
            Object sessionEquipment = session.getAttribute("selectedEquipment");
            
            if (sessionEquipment instanceof List) {
                selectedEquipment = new ArrayList<>((List<Map<String, Object>>) sessionEquipment);
            }
            
            // Remove existing entry with same ID
            selectedEquipment.removeIf(item -> item.get("id").equals(equipment.get("id")));
            selectedEquipment.add(equipment);

            session.setAttribute("selectedEquipment", selectedEquipment);

            response.put("success", true);
            response.put("message", "Equipment saved successfully");
            response.put("updatedPrice", equipment.get("basePrice"));
            response.put("equipmentId", equipment.get("id"));
            
            UriComponentsBuilder redirectBuilder = UriComponentsBuilder.fromPath("/event-halls/equipment")
                .queryParam("id", payload.get("hallId"))
                .queryParam("hallType", payload.get("hallType"))
                .queryParam("location", payload.get("location"))
                .queryParam("pricePerHour", payload.get("pricePerHour"))
                .queryParam("availableFrom", payload.get("availableFrom"))
                .queryParam("availableTo", payload.get("availableTo"))
                .queryParam("updated", true)
                .queryParam("equipmentId", equipment.get("id"))
                .queryParam("newPrice", equipment.get("basePrice"));

            response.put("redirectUrl", redirectBuilder.toUriString());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error saving equipment", e);
            response.put("success", false);
            response.put("message", "Error saving equipment: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    private String determineEventType(double pricePerHour) {
        if (pricePerHour >= 900 && pricePerHour <= 1000) return "premium";
        if (pricePerHour >= 600 && pricePerHour <= 800) return "mid-range";
        if (pricePerHour < 600) return "budget-friendly";
        return "standard";
    }
    @PostMapping("/set-current-equipment")
    public ResponseEntity<String> setCurrentEquipment(
            @RequestParam String equipmentJson,
            @RequestParam(required = false) Integer hallId,
            @RequestParam(required = false) String hallType,
            HttpSession session) {
        
        try {
            // Store equipment in server session
            session.setAttribute("currentEquipment", equipmentJson);
            
            // Parse the equipment to get redirect URL
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> equipment = mapper.readValue(equipmentJson, new TypeReference<Map<String, Object>>() {});
            
            // Determine redirect URL
            String redirectUrl;
            if ("Flower Decorations".equals(equipment.get("name"))) {
                redirectUrl = "/event-halls/equipment/flower-decorations?hallId=" + hallId + "&hallType=" + 
                    URLEncoder.encode(hallType, StandardCharsets.UTF_8);
            } else {
                redirectUrl = "/event-halls/equipment/" + equipment.get("detailsPage") + "?hallId=" + hallId + 
                    "&hallType=" + URLEncoder.encode(hallType, StandardCharsets.UTF_8);
            }
            
            return ResponseEntity.ok(redirectUrl);
        } catch (Exception e) {
            logger.error("Error setting equipment", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing equipment");
        }
    }
 // In EventHallController.java, update the saveEquipment method:
  
 
 // Confirmation page
    @Controller
    public class ConfirmationController {

        @GetMapping("/confirmation")
        public String showConfirmationPage(Model model, HttpSession session) {
            // Retrieve booking data from session
            String bookingDataJson = (String) session.getAttribute("bookingData");
            
            if (bookingDataJson != null) {
                // Parse JSON to object (you might want to create a BookingData class)
                ObjectMapper objectMapper = new ObjectMapper();
                try {
                    Map<String, Object> bookingData = objectMapper.readValue(bookingDataJson, Map.class);
                    model.addAttribute("booking", bookingData);
                } catch (Exception e) {
                    // Handle parsing error
                }
            }
            
            return "confirmation"; // This should match your Thymeleaf template name
        }
    }
    @GetMapping("/payment")
    public String showPaymentPage(Model model, HttpSession session) {
        // Retrieve from session
        String bookingDataJson = (String) session.getAttribute("bookingData");
        
        if (bookingDataJson == null) {
            logger.warn("No booking data found in session");
            return "redirect:/"; // Redirect to home if no data
        }
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> bookingData = mapper.readValue(bookingDataJson, 
                new TypeReference<Map<String, Object>>() {});
            
            // Add debug logging
            logger.info("Processing payment with data: {}", bookingData);
            
            // Calculate values
            String eventType = bookingData.get("eventType").toString();
            double totalCost = Double.parseDouble(bookingData.get("totalCost").toString());
            double discountRate = getDiscountRate(eventType.toLowerCase());
            double discountAmount = totalCost * discountRate;
            
            // Add to model
            model.addAttribute("eventType", eventType);
            model.addAttribute("totalCost", String.format("%.2f", totalCost));
            model.addAttribute("discountPercentage", (int)(discountRate * 100));
            model.addAttribute("discountAmount", String.format("%.2f", discountAmount));
            model.addAttribute("finalAmount", String.format("%.2f", totalCost - discountAmount));
            
            return "payment";
        } catch (Exception e) {
            logger.error("Error processing payment", e);
            return "redirect:/error"; // Create an error page
        }
    }
    @PostMapping("/store-booking")
    @ResponseBody
    public ResponseEntity<String> storeBooking(
            @RequestBody Map<String, Object> bookingData,
            HttpSession session) {
        try {
            logger.info("Storing booking data: {}", bookingData);
            
            // Validate required fields
            if (!bookingData.containsKey("eventType") || !bookingData.containsKey("totalCost")) {
                return ResponseEntity.badRequest().body("Missing required fields");
            }
            
            // Store in session
            ObjectMapper mapper = new ObjectMapper();
            String bookingJson = mapper.writeValueAsString(bookingData);
            session.setAttribute("bookingData", bookingJson);
            
            // Return the full payment URL
            return ResponseEntity.ok("/event-halls/payment");
        } catch (Exception e) {
            logger.error("Error storing booking data", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error storing booking data");
        }
    }
    private double getDiscountRate(String eventType) {
        if (eventType.contains("wedding") || eventType.contains("marriage")) return 0.15;
        if (eventType.contains("birthday") || eventType.contains("family")) return 0.10;
        return 0;
    }
    @GetMapping("/bookings")
    public String myBookingsPage(Model model, HttpSession session) {
        // Check if the user is logged in
        RegisterEntity user = (RegisterEntity) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login"; // Redirect to login if not logged in
        }

        // Fetch the user's bookings
        List<BookingEntity> bookings = bookingRepo.findByUserId(user.getId());
        model.addAttribute("bookings", bookings);

        return "bookings"; // Maps to bookings.html in the templates folder
    }
    @GetMapping("/test-template")
    public String testTemplate() {
        return "premium-sound"; // Should show basic template
    }

    @GetMapping("/test-session")
    public String testSession(HttpSession session) {
        session.setAttribute("testData", "{\"name\":\"Test\",\"price\":100}");
        return "Session test data set";
    }
    @GetMapping("favicon.ico")
    public ResponseEntity<Void> favicon() {
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/process-payment")
    public ResponseEntity<Map<String, Object>> processPayment(
            @RequestBody PaymentRequest paymentRequest,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Delegate to service layer
            PaymentEntity payment = paymentService.processPayment(paymentRequest);
            
            // Build response
            response.put("success", true);
            response.put("message", "Payment processed successfully");
            response.put("paymentId", payment.getId());
            response.put("transactionId", payment.getTransactionId());
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Payment processing failed", e);
            response.put("success", false);
            response.put("message", "Payment processing failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

