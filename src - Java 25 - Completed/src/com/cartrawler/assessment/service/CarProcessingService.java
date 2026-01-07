package com.cartrawler.assessment.service;

import com.cartrawler.assessment.car.CarResult;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CarProcessingService {
    
    private static final Set<String> CORPORATE_SUPPLIERS;
    
    static {
        Set<String> suppliers = new HashSet<>();
        suppliers.add("AVIS");
        suppliers.add("BUDGET");
        suppliers.add("ENTERPRISE");
        suppliers.add("FIREFLY");
        suppliers.add("HERTZ");
        suppliers.add("SIXT");
        suppliers.add("THRIFTY");
        CORPORATE_SUPPLIERS = suppliers;
    }
    
    public List<CarResult> processCars(Collection<CarResult> cars, boolean removeExpensiveFullFull) {
        List<CarResult> carList = new ArrayList<>(cars);
        Set<CarResult> uniqueCars = new LinkedHashSet<>(carList);
        List<CarResult> result = new ArrayList<>(uniqueCars);
        
        if (removeExpensiveFullFull) {
            result = removeExpensiveFullFullCars(result);
        }
        
        result.sort(createCarComparator());
        
        return result;
    }
    
    private List<CarResult> removeExpensiveFullFullCars(List<CarResult> cars) {
        List<CarResult> filtered = new ArrayList<>();
        
        List<CarResult> nonFullFullCars = cars.stream()
            .filter(car -> car.getFuelPolicy() != CarResult.FuelPolicy.FULLFULL)
            .collect(Collectors.toList());
        filtered.addAll(nonFullFullCars);
        
        for (boolean isCorporate : new boolean[]{true, false}) {
            for (SippCategory category : SippCategory.values()) {
                List<CarResult> fullFullGroup = cars.stream()
                    .filter(car -> isCorporate(car) == isCorporate)
                    .filter(car -> getSippCategory(car) == category)
                    .filter(car -> car.getFuelPolicy() == CarResult.FuelPolicy.FULLFULL)
                    .collect(Collectors.toList());
                
                if (!fullFullGroup.isEmpty()) {
                    List<Double> sortedPrices = fullFullGroup.stream()
                        .mapToDouble(CarResult::getRentalCost)
                        .sorted()
                        .boxed()
                        .collect(Collectors.toList());
                    
                    double median = calculateMedian(sortedPrices);
                    
                    fullFullGroup.stream()
                        .filter(car -> car.getRentalCost() <= median)
                        .forEach(filtered::add);
                }
            }
        }
        
        return filtered;
    }
    
    private double calculateMedian(List<Double> sortedPrices) {
        if (sortedPrices.isEmpty()) {
            return 0.0;
        }
        int size = sortedPrices.size();
        if (size % 2 == 0) {
            int mid = size / 2;
            return (sortedPrices.get(mid - 1) + sortedPrices.get(mid)) / 2.0;
        } else {
            return sortedPrices.get(size / 2);
        }
    }
    
    private Comparator<CarResult> createCarComparator() {
        return Comparator
            .comparing((CarResult car) -> !isCorporate(car))
            .thenComparing(car -> getSippCategory(car).ordinal())
            .thenComparingDouble(CarResult::getRentalCost);
    }
    
    private boolean isCorporate(CarResult car) {
        return CORPORATE_SUPPLIERS.contains(car.getSupplierName());
    }
    
    private SippCategory getSippCategory(CarResult car) {
        String sipp = car.getSippCode();
        if (sipp == null || sipp.isEmpty()) {
            return SippCategory.OTHER;
        }
        char firstChar = sipp.charAt(0);
        switch (firstChar) {
            case 'M':
                return SippCategory.MINI;
            case 'E':
                return SippCategory.ECONOMY;
            case 'C':
                return SippCategory.COMPACT;
            default:
                return SippCategory.OTHER;
        }
    }
}

