package com.example.task.model;

import com.example.task.exception.InvalidShipmentException;

public class Shipment {

    private static final double BASE_FEE = 5.00;
    private static final double RATE_PER_KG = 1.25;
    private static final String INVALID_SHIPMENT_MESSAGE = "Shipment weight and destination must be valid";

    private final String trackingCode;
    private double weightKg;
    private String destination;

    public Shipment(String trackingCode, double weightKg, String destination) {
        this.trackingCode = trackingCode;
        setWeightKg(weightKg);
        setDestination(destination);
    }

    public String getTrackingCode() {
        return trackingCode;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg <= 0.0) {
            throw invalidShipment();
        }
        this.weightKg = weightKg;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        if (destination == null || destination.trim().isEmpty()) {
            throw invalidShipment();
        }
        this.destination = destination;
    }

    public double calculateFee() {
        return BASE_FEE + (weightKg * RATE_PER_KG);
    }

    private static InvalidShipmentException invalidShipment() {
        return new InvalidShipmentException(INVALID_SHIPMENT_MESSAGE);
    }
}
