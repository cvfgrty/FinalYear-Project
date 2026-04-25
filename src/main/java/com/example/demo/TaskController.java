package com.example.demo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class TaskController {
    @Autowired
    RegisterRepo repo;

    

    @Autowired
    ContactRepo contactRepo; // Inject the ContactRepo

    @GetMapping("/home")
    public String home() {
        return "home";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register"; // Maps to register.html
    }

    @PostMapping("/register")
    public String handleRegistration(@Valid @ModelAttribute RegisterEntity registerEntity, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            // If there are validation errors, return to the registration page with error messages
            model.addAttribute("error", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "register";
        }

        // Check if the email is already registered
        if (repo.findByEmail(registerEntity.getEmail()) != null) {
            model.addAttribute("error", "Email is already registered. Please log in.");
            return "register";
        }

        // Save the registration details
        repo.save(registerEntity);
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // This maps to login.html
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String email, @RequestParam String password, Model model, HttpSession session) {
        RegisterEntity user = repo.findByEmailAndPassword(email, password);
        
        if (user != null) {
            session.setAttribute("loggedInUser", user);
            return "redirect:/index";
        } else {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
    }
    @GetMapping("/book")
    public String book() {
        return "login"; // Maps to book.html
    }

    @GetMapping("/event")
    public String bookingPage(Model model) {
        model.addAttribute("availableHalls", null); // Use availableHalls instead of availableRooms
        return "event";
    }

    @GetMapping("/index")
    public String indexPage() {
        return "index"; // Maps to index.html
    }

    // Handle Contact Form Submission
    @PostMapping("/contact")
    @ResponseBody // Return a simple response (e.g., "success")
    public String handleContactForm(@ModelAttribute ContactEntity contactEntity) {
        // Save the contact form data to the database
        contactRepo.save(contactEntity);
        return "success"; // Return a simple response
    }
    @GetMapping("/contacts")
    @ResponseBody // This annotation ensures the response is returned as JSON
    public List<ContactEntity> getAllContacts() {
        return contactRepo.findAll(); // Fetch all contact entries from the database
    }
    @GetMapping("/logout")
    public String handleLogout(HttpSession session) {
        // Invalidate the session to log out the user
        session.invalidate();
        return "redirect:/login";
    }
    @GetMapping("/my-bookings")
    public String myBookingsPage(Model model, HttpSession session) {
        // Check if the user is logged in
        RegisterEntity user = (RegisterEntity) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login"; // Redirect to login if not logged in
        }

        // Fetch the user's bookings (you need to implement this logic)
        // List<BookingEntity> bookings = bookingRepo.findByUserId(user.getId());
        // model.addAttribute("bookings", bookings);

        return "my-bookings"; // Maps to my-bookings.html
    }
}