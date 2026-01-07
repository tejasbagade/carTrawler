package com.cartrawler.assessment.service;

import com.cartrawler.assessment.car.CarResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class CarProcessingServiceTest {
    
    private CarProcessingService service;
    
    @BeforeEach
    void setUp() {
        service = new CarProcessingService();
    }
    
    @Test
    void testRemoveDuplicates() {
        Set<CarResult> cars = new HashSet<>();
        // Add duplicate cars (same description, supplier, sipp, fuel policy)
        cars.add(new CarResult("Volkswagen Polo", "AVIS", "EDMR", 50.0, CarResult.FuelPolicy.FULLFULL));
        cars.add(new CarResult("Volkswagen Polo", "AVIS", "EDMR", 50.0, CarResult.FuelPolicy.FULLFULL));
        cars.add(new CarResult("Volkswagen Polo", "AVIS", "EDMR", 60.0, CarResult.FuelPolicy.FULLFULL)); // Different price, still duplicate
        
        List<CarResult> result = service.processCars(cars, false);
        
        // Should have only one unique car
        assertEquals(1, result.size());
    }
    
    @Test
    void testCorporateCarsAppearFirst() {
        Set<CarResult> cars = new HashSet<>();
        cars.add(new CarResult("Car1", "GOLDCAR", "CDMR", 50.0, CarResult.FuelPolicy.FULLFULL)); // Non-corporate
        cars.add(new CarResult("Car2", "AVIS", "CDMR", 100.0, CarResult.FuelPolicy.FULLFULL)); // Corporate
        
        List<CarResult> result = service.processCars(cars, false);
        
        // Corporate car should appear first
        assertEquals("AVIS", result.get(0).getSupplierName());
        assertEquals("GOLDCAR", result.get(1).getSupplierName());
    }
    
    @Test
    void testSortingBySippCategory() {
        Set<CarResult> cars = new HashSet<>();
        cars.add(new CarResult("Car1", "AVIS", "CDMR", 50.0, CarResult.FuelPolicy.FULLFULL)); // Compact
        cars.add(new CarResult("Car2", "AVIS", "MDMR", 50.0, CarResult.FuelPolicy.FULLFULL)); // Mini
        cars.add(new CarResult("Car3", "AVIS", "EDMR", 50.0, CarResult.FuelPolicy.FULLFULL)); // Economy
        
        List<CarResult> result = service.processCars(cars, false);
        
        // Order should be: Mini, Economy, Compact
        assertEquals("MDMR", result.get(0).getSippCode());
        assertEquals("EDMR", result.get(1).getSippCode());
        assertEquals("CDMR", result.get(2).getSippCode());
    }
    
    @Test
    void testSortingByPrice() {
        Set<CarResult> cars = new HashSet<>();
        cars.add(new CarResult("Car1", "AVIS", "CDMR", 100.0, CarResult.FuelPolicy.FULLFULL));
        cars.add(new CarResult("Car2", "AVIS", "CDMR", 50.0, CarResult.FuelPolicy.FULLFULL));
        cars.add(new CarResult("Car3", "AVIS", "CDMR", 75.0, CarResult.FuelPolicy.FULLFULL));
        
        List<CarResult> result = service.processCars(cars, false);
        
        // Should be sorted by price: 50.0, 75.0, 100.0
        assertEquals(50.0, result.get(0).getRentalCost(), 0.01);
        assertEquals(75.0, result.get(1).getRentalCost(), 0.01);
        assertEquals(100.0, result.get(2).getRentalCost(), 0.01);
    }
    
    @Test
    void testFullSortingOrder() {
        Set<CarResult> cars = new HashSet<>();
        // Non-corporate, Mini, price 50
        cars.add(new CarResult("Car1", "GOLDCAR", "MDMR", 50.0, CarResult.FuelPolicy.FULLFULL));
        // Corporate, Economy, price 30
        cars.add(new CarResult("Car2", "AVIS", "EDMR", 30.0, CarResult.FuelPolicy.FULLFULL));
        // Corporate, Mini, price 40
        cars.add(new CarResult("Car3", "AVIS", "MDMR", 40.0, CarResult.FuelPolicy.FULLFULL));
        
        List<CarResult> result = service.processCars(cars, false);
        
        // First: Corporate Mini 40
        assertEquals("AVIS", result.get(0).getSupplierName());
        assertEquals("MDMR", result.get(0).getSippCode());
        assertEquals(40.0, result.get(0).getRentalCost(), 0.01);
        
        // Second: Corporate Economy 30
        assertEquals("AVIS", result.get(1).getSupplierName());
        assertEquals("EDMR", result.get(1).getSippCode());
        assertEquals(30.0, result.get(1).getRentalCost(), 0.01);
        
        // Third: Non-corporate Mini 50
        assertEquals("GOLDCAR", result.get(2).getSupplierName());
    }
}

