package com.cartrawler.assessment.car;

public class CarResult {
    private final String description;
    private final String supplierName;
    private final String sippCode;
    private final double rentalCost;
    private final FuelPolicy fuelPolicy;
    
	public enum FuelPolicy {
        FULLFULL,
        FULLEMPTY};
    
    public CarResult(String description, String supplierName, String sipp, double cost, FuelPolicy fuelPolicy) {
        this.description = description;
        this.supplierName = supplierName;
        this.sippCode = sipp;
        this.rentalCost = cost;
        this.fuelPolicy = fuelPolicy;
    }
    
    public String getDescription() {
        return this.description;        
    }
    
    public String getSupplierName() {
        return this.supplierName;        
    }
    
    public String getSippCode() {
        return this.sippCode;        
    }
    
    public double getRentalCost() {
        return this.rentalCost;        
    }
    
    public FuelPolicy getFuelPolicy() {
        return this.fuelPolicy;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        CarResult that = (CarResult) o;
        
        if (!description.equals(that.description)) return false;
        if (!supplierName.equals(that.supplierName)) return false;
        if (!sippCode.equals(that.sippCode)) return false;
        return fuelPolicy == that.fuelPolicy;
    }
    
    @Override
    public int hashCode() {
        int result = description.hashCode();
        result = 31 * result + supplierName.hashCode();
        result = 31 * result + sippCode.hashCode();
        result = 31 * result + fuelPolicy.hashCode();
        return result;
    }
    
    @Override
    public String toString() {
        return this.supplierName + " : " +
            this.description + " : " +
            this.sippCode + " : " +
            this.rentalCost + " : " +
            this.fuelPolicy;
    }
}
