package com.example.demo;

import java.sql.Date;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;

@Document(collection = "bookings")
public class BookingEntity {
	@Id
    private String id;  // Unique identifier for each booking

    private String userId;  // The ID of the user who made the booking
    private String roomId;  // The ID of the room being booked (this could be a reference to a room)
    private String roomType; // Type of room (e.g., Deluxe, Standard, Suite)
    private String city; // City where the room is located
    private Date startDate; // Booking start date
    private Date endDate; // Booking end date
    private Double amount; // The total amount for the booking
    private String status; // Status of the booking (e.g., confirmed, pending, canceled)

    // Constructor
    public BookingEntity(String userId, String roomId, String roomType, String city, 
                         Date startDate, Date endDate, Double amount, String status) {
        this.userId = userId;
        this.roomId = roomId;
        this.roomType = roomType;
        this.city = city;
        this.startDate = startDate;
        this.endDate = endDate;
        this.amount = amount;
        this.status = status;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
