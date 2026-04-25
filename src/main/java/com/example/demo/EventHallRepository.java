package com.example.demo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EventHallRepository extends JpaRepository<EventHallEntity, Integer> {
	 List<EventHallEntity> findByPricePerHourBetween(double minPrice, double maxPrice);
	    List<EventHallEntity> findByPricePerHourLessThan(double price);
	    
	    // You can also add other custom queries as needed
	    List<EventHallEntity> findByHallTypeContainingIgnoreCase(String hallType);
	    List<EventHallEntity> findByLocationContainingIgnoreCase(String location);
}
