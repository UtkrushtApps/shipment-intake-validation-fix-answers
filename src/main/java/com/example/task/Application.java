package com.example.task;

import com.example.task.exception.InvalidShipmentException;
import com.example.task.model.Shipment;
import com.example.task.service.ShipmentService;

import java.util.List;
import java.util.Optional;

public class Application {

    private static final String JDBC_URL = "jdbc:postgresql://127.0.0.1:5432/routeforge_shipments";
    private static final String DB_USER = "routeforge";
    private static final String DB_PASSWORD = "routeforge_pass";

    public static void main(String[] args) {
        ShipmentService service = new ShipmentService(JDBC_URL, DB_USER, DB_PASSWORD);

        List<Shipment> priced = service.loadAndPriceValidShipments();
        System.out.println("Priced shipments: " + priced.size());
        for (Shipment shipment : priced) {
            System.out.println(shipment.getTrackingCode()
                    + " -> fee " + shipment.calculateFee());
        }

        Optional<Shipment> found = service.findByTrackingCode("RF-1001");
        found.ifPresent(s -> System.out.println("Looked up: " + s.getTrackingCode()));

        Optional<Shipment> missing = service.findByTrackingCode("RF-DOES-NOT-EXIST");
        System.out.println("Missing lookup empty: " + missing.isEmpty());

        try {
            Shipment manual = new Shipment("RF-MANUAL", -3.0, "DC-ATL-01");
            System.out.println("Manual fee: " + manual.calculateFee());
        } catch (InvalidShipmentException ex) {
            System.out.println("Rejected manual shipment: " + ex.getMessage());
        }
    }
}
