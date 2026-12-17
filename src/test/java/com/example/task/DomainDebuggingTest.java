package com.example.task;

import com.example.task.exception.InvalidShipmentException;
import com.example.task.model.Shipment;
import com.example.task.repository.ShipmentRepository;
import com.example.task.repository.ShipmentRepository.RawShipmentRow;
import com.example.task.service.ShipmentService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DomainDebuggingTest {

    private static final String VALID_DEST = "DC-ATL-01";

    @Test
    void validShipmentBuildsAndPrices() {
        Shipment shipment = new Shipment("RF-OK", 10.0, VALID_DEST);
        assertNotNull(shipment);
        assertTrue(shipment.calculateFee() > 0);
    }

    @Test
    void zeroWeightIsRejected() {
        assertThrows(InvalidShipmentException.class,
                () -> new Shipment("RF-ZERO", 0.0, VALID_DEST));
    }

    @Test
    void negativeWeightIsRejected() {
        assertThrows(InvalidShipmentException.class,
                () -> new Shipment("RF-NEG", -1.0, VALID_DEST));
    }

    @Test
    void blankDestinationIsRejected() {
        assertThrows(InvalidShipmentException.class,
                () -> new Shipment("RF-BLANK", 10.0, "   "));
    }

    @Test
    void rejectionMessageIsConsistentAcrossBadInputs() {
        InvalidShipmentException fromWeight = assertThrows(InvalidShipmentException.class,
                () -> new Shipment("RF-W", 0.0, VALID_DEST));
        InvalidShipmentException fromDest = assertThrows(InvalidShipmentException.class,
                () -> new Shipment("RF-D", 10.0, ""));
        assertEquals(fromWeight.getMessage(), fromDest.getMessage());
    }

    @Test
    void settersAlsoRejectBadValues() {
        Shipment shipment = new Shipment("RF-SET", 10.0, VALID_DEST);
        assertThrows(InvalidShipmentException.class, () -> shipment.setWeightKg(0.0));
        assertThrows(InvalidShipmentException.class, () -> shipment.setDestination(" "));
    }

    @Test
    void serviceSkipsBadRowsAndReturnsOnlyValidOnes() {
        StubRepository repo = new StubRepository();
        ShipmentService service = new ShipmentService(repo);
        List<Shipment> priced = service.loadAndPriceValidShipments();
        assertTrue(priced.size() >= 2);
        for (Shipment shipment : priced) {
            assertNotNull(shipment);
            assertTrue(shipment.calculateFee() > 0);
        }
    }

    @Test
    void missingLookupReturnsEmpty() {
        StubRepository repo = new StubRepository();
        ShipmentService service = new ShipmentService(repo);
        Optional<Shipment> result = service.findByTrackingCode("RF-DOES-NOT-EXIST");
        assertTrue(result.isEmpty());
    }

    static class StubRepository extends ShipmentRepository {
        StubRepository() {
            super("unused", "unused", "unused");
        }

        @Override
        public List<RawShipmentRow> findAll() {
            return List.of(
                    new RawShipmentRow("RF-A", 12.5, VALID_DEST),
                    new RawShipmentRow("RF-B", 5.0, "DC-DFW-02"),
                    new RawShipmentRow("RF-C", 0.0, VALID_DEST),
                    new RawShipmentRow("RF-D", 8.0, "")
            );
        }

        @Override
        public Optional<Shipment> findByTrackingCode(String trackingCode) {
            return Optional.empty();
        }
    }
}
