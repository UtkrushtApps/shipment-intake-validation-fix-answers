package com.example.task.service;

import com.example.task.model.Shipment;
import com.example.task.repository.ShipmentRepository;
import com.example.task.repository.ShipmentRepository.RawShipmentRow;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShipmentService {

    private final ShipmentRepository repository;

    public ShipmentService(String jdbcUrl, String user, String password) {
        this(new ShipmentRepository(jdbcUrl, user, password));
    }

    public ShipmentService(ShipmentRepository repository) {
        this.repository = repository;
    }

    public List<Shipment> loadAndPriceValidShipments() {
        List<Shipment> priced = new ArrayList<>();
        for (RawShipmentRow row : repository.findAll()) {
            row.toShipment().ifPresent(priced::add);
        }
        return priced;
    }

    public Optional<Shipment> findByTrackingCode(String trackingCode) {
        return repository.findByTrackingCode(trackingCode);
    }
}
