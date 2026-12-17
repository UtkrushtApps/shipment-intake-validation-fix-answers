CREATE TABLE IF NOT EXISTS shipments (
    id SERIAL PRIMARY KEY,
    tracking_code VARCHAR(40) NOT NULL,
    weight_kg NUMERIC(10, 2) NOT NULL,
    destination VARCHAR(80)
);

INSERT INTO shipments (tracking_code, weight_kg, destination) VALUES
    ('RF-1001', 12.50, 'DC-ATL-01'),
    ('RF-1002', 240.00, 'DC-DFW-02'),
    ('RF-1003', 5.75, 'DC-ORD-03'),
    ('RF-1004', 0.00, 'DC-LAX-04'),
    ('RF-1005', -8.00, 'DC-SEA-05'),
    ('RF-1006', 33.20, ''),
    ('RF-1007', 18.00, '   '),
    ('RF-1008', 97.40, 'DC-PHX-06');
