DELETE FROM vehicle_model;
DELETE FROM vehicle_brand;

INSERT INTO vehicle_brand (name) VALUES
('Mercedes-Benz'), ('BMW'), ('Audi'), ('Toyota'), ('Honda'), 
('Ford'), ('Chevrolet'), ('Nissan'), ('Volkswagen'), ('Hyundai'),
('Volvo'), ('Scania'), ('MAN'), ('Iveco'), ('Renault'), 
('Peugeot'), ('Skoda'), ('Fiat'), ('Mazda'), ('Kia');

INSERT INTO vehicle_model (name, brand_id) VALUES
-- Mercedes-Benz (1)
('Actros', 1), ('Atego', 1), ('Sprinter', 1),
-- BMW (2)
('X5', 2), ('M4', 2), ('iX', 2),
-- Audi (3)
('Q7', 3), ('e-tron GT', 3), ('RS6', 3),
-- Toyota (4)
('Hilux', 4), ('Proace', 4), ('RAV4', 4),
-- Honda (5)
('CR-V', 5), ('Civic Type R', 5), ('HR-V', 5),
-- Ford (6)
('Transit', 6), ('Ranger', 6), ('F-150 Lightning', 6),
-- Chevrolet (7)
('Express', 7), ('Colorado', 7), ('Tahoe', 7),
-- Nissan (8)
('NV400', 8), ('Navara', 8), ('Ariya', 8),
-- Volkswagen (9)
('Crafter', 9), ('Transporter', 9), ('ID. Buzz', 9),
-- Hyundai (10)
('H350', 10), ('Ioniq 5', 10), ('Santa Fe', 10),
-- Volvo (11)
('FH16', 11), ('FM', 11), ('XC90', 11),
-- Scania (12)
('R500', 12), ('P-Series', 12), ('G-Series', 12),
-- MAN (13)
('TGX', 13), ('TGM', 13), ('TGE', 13),
-- Iveco (14)
('S-Way', 14), ('Eurocargo', 14), ('Daily', 14),
-- Renault (15)
('Master', 15), ('Kangoo', 15), ('Trafic', 15),
-- Peugeot (16)
('Boxer', 16), ('Expert', 16), ('Partner', 16),
-- Skoda (17)
('Enyaq', 17), ('Kodiaq', 17), ('Superb', 17),
-- Fiat (18)
('Ducato', 18), ('Scudo', 18), ('Talento', 18),
-- Mazda (19)
('CX-60', 19), ('MX-30', 19), ('BT-50', 19),
-- Kia (20)
('EV9', 20), ('Bongo', 20), ('Sorento', 20);