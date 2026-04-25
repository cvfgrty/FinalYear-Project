package com.example.demo;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "event_hall")
public class EventHallEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String hallType; // Type of hall (e.g., Wedding Hall, Conference Room)
    private String location; // Location of the event hall
    private int seatingCapacity; // Number of people it can accommodate
    private double pricePerHour; // Rental price per hour

    @Lob
    private byte[] image;  // Image of the event hall

    @Column(nullable = false)
    private Double temperature = 0.0;  // Default temperature setting

    private LocalDate availableFrom; // Hall available from this date
    private LocalDate availableTo;   // Hall available until this date

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getHallType() { return hallType; }
    public void setHallType(String hallType) { this.hallType = hallType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(int seatingCapacity) { this.seatingCapacity = seatingCapacity; }

    public double getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(double pricePerHour) { this.pricePerHour = pricePerHour; }

    public byte[] getImage() { return image; }
    public void setImage(byte[] image) { this.image = image; }

    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }

    public LocalDate getAvailableFrom() { return availableFrom; }
    public void setAvailableFrom(LocalDate availableFrom) { this.availableFrom = availableFrom; }

    public LocalDate getAvailableTo() { return availableTo; }
    public void setAvailableTo(LocalDate availableTo) { this.availableTo = availableTo; }
}
