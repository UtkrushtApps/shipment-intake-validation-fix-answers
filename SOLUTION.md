# Solution Steps

1. Make the Shipment weight and destination fields private so callers cannot bypass validation by assigning to them directly.

2. Have the Shipment constructor call the validated setters instead of assigning weight and destination directly.

3. Reject non-positive or non-finite weights and null, empty, or whitespace-only destinations with InvalidShipmentException. Use one shared message for all invalid shipment values.

4. Change RawShipmentRow.toShipment() to return Optional<Shipment>: return a populated Optional for valid rows and Optional.empty() when model validation rejects a row.

5. Update ShipmentService.loadAndPriceValidShipments() to add only present converted shipments, ensuring invalid rows never introduce null elements or later NullPointerExceptions.

6. Rewrite ShipmentRepository.findByTrackingCode() with nested try-with-resources blocks for Connection, PreparedStatement, and ResultSet so all resources close for successful, missing, and exceptional lookup paths.

7. Keep the existing fee formula unchanged so valid shipments still calculate a base fee of 5.00 plus 1.25 per kilogram.

8. Run `mvn test` to compile the project and execute the JUnit validation and repository-service behavior tests.

