-- Script to populate European countries and cities
-- Run this after your schema is created

-- Insert European countries
INSERT INTO countries (name, is_deleted) VALUES
('Albania', false),
('Austria', false),
('Belgium', false),
('Bosnia and Herzegovina', false),
('Bulgaria', false),
('Croatia', false),
('Cyprus', false),
('Czech Republic', false),
('Denmark', false),
('Estonia', false),
('Finland', false),
('France', false),
('Germany', false),
('Greece', false),
('Hungary', false),
('Iceland', false),
('Ireland', false),
('Italy', false),
('Latvia', false),
('Lithuania', false),
('Luxembourg', false),
('Malta', false),
('Montenegro', false),
('Netherlands', false),
('North Macedonia', false),
('Norway', false),
('Poland', false),
('Portugal', false),
('Romania', false),
('Serbia', false),
('Slovakia', false),
('Slovenia', false),
('Spain', false),
('Sweden', false),
('Switzerland', false),
('Ukraine', false),
('United Kingdom', false);

-- Insert major cities
-- Format: (city_name, country_id)
-- We'll reference countries by their generated IDs

INSERT INTO cities (name, country_id, is_deleted) VALUES
-- Albania
('Tirana', (SELECT id FROM countries WHERE name = 'Albania'), false),
('Durrës', (SELECT id FROM countries WHERE name = 'Albania'), false),

-- Austria
('Vienna', (SELECT id FROM countries WHERE name = 'Austria'), false),
('Graz', (SELECT id FROM countries WHERE name = 'Austria'), false),
('Salzburg', (SELECT id FROM countries WHERE name = 'Austria'), false),
('Innsbruck', (SELECT id FROM countries WHERE name = 'Austria'), false),

-- Belgium
('Brussels', (SELECT id FROM countries WHERE name = 'Belgium'), false),
('Antwerp', (SELECT id FROM countries WHERE name = 'Belgium'), false),
('Ghent', (SELECT id FROM countries WHERE name = 'Belgium'), false),
('Bruges', (SELECT id FROM countries WHERE name = 'Belgium'), false),

-- Bosnia and Herzegovina
('Sarajevo', (SELECT id FROM countries WHERE name = 'Bosnia and Herzegovina'), false),
('Banja Luka', (SELECT id FROM countries WHERE name = 'Bosnia and Herzegovina'), false),

-- Bulgaria
('Sofia', (SELECT id FROM countries WHERE name = 'Bulgaria'), false),
('Plovdiv', (SELECT id FROM countries WHERE name = 'Bulgaria'), false),
('Varna', (SELECT id FROM countries WHERE name = 'Bulgaria'), false),

-- Croatia
('Zagreb', (SELECT id FROM countries WHERE name = 'Croatia'), false),
('Split', (SELECT id FROM countries WHERE name = 'Croatia'), false),
('Dubrovnik', (SELECT id FROM countries WHERE name = 'Croatia'), false),
('Rijeka', (SELECT id FROM countries WHERE name = 'Croatia'), false),

-- Cyprus
('Nicosia', (SELECT id FROM countries WHERE name = 'Cyprus'), false),
('Limassol', (SELECT id FROM countries WHERE name = 'Cyprus'), false),

-- Czech Republic
('Prague', (SELECT id FROM countries WHERE name = 'Czech Republic'), false),
('Brno', (SELECT id FROM countries WHERE name = 'Czech Republic'), false),
('Ostrava', (SELECT id FROM countries WHERE name = 'Czech Republic'), false),

-- Denmark
('Copenhagen', (SELECT id FROM countries WHERE name = 'Denmark'), false),
('Aarhus', (SELECT id FROM countries WHERE name = 'Denmark'), false),
('Odense', (SELECT id FROM countries WHERE name = 'Denmark'), false),

-- Estonia
('Tallinn', (SELECT id FROM countries WHERE name = 'Estonia'), false),
('Tartu', (SELECT id FROM countries WHERE name = 'Estonia'), false),

-- Finland
('Helsinki', (SELECT id FROM countries WHERE name = 'Finland'), false),
('Espoo', (SELECT id FROM countries WHERE name = 'Finland'), false),
('Tampere', (SELECT id FROM countries WHERE name = 'Finland'), false),
('Turku', (SELECT id FROM countries WHERE name = 'Finland'), false),

-- France
('Paris', (SELECT id FROM countries WHERE name = 'France'), false),
('Marseille', (SELECT id FROM countries WHERE name = 'France'), false),
('Lyon', (SELECT id FROM countries WHERE name = 'France'), false),
('Toulouse', (SELECT id FROM countries WHERE name = 'France'), false),
('Nice', (SELECT id FROM countries WHERE name = 'France'), false),
('Nantes', (SELECT id FROM countries WHERE name = 'France'), false),
('Bordeaux', (SELECT id FROM countries WHERE name = 'France'), false),
('Lille', (SELECT id FROM countries WHERE name = 'France'), false),

-- Germany
('Berlin', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Hamburg', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Munich', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Cologne', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Frankfurt', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Stuttgart', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Düsseldorf', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Dortmund', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Leipzig', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Dresden', (SELECT id FROM countries WHERE name = 'Germany'), false),

-- Greece
('Athens', (SELECT id FROM countries WHERE name = 'Greece'), false),
('Thessaloniki', (SELECT id FROM countries WHERE name = 'Greece'), false),
('Patras', (SELECT id FROM countries WHERE name = 'Greece'), false),
('Heraklion', (SELECT id FROM countries WHERE name = 'Greece'), false),

-- Hungary
('Budapest', (SELECT id FROM countries WHERE name = 'Hungary'), false),
('Debrecen', (SELECT id FROM countries WHERE name = 'Hungary'), false),
('Szeged', (SELECT id FROM countries WHERE name = 'Hungary'), false),

-- Iceland
('Reykjavik', (SELECT id FROM countries WHERE name = 'Iceland'), false),

-- Ireland
('Dublin', (SELECT id FROM countries WHERE name = 'Ireland'), false),
('Cork', (SELECT id FROM countries WHERE name = 'Ireland'), false),
('Galway', (SELECT id FROM countries WHERE name = 'Ireland'), false),
('Limerick', (SELECT id FROM countries WHERE name = 'Ireland'), false),

-- Italy
('Rome', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Milan', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Naples', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Turin', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Florence', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Venice', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Bologna', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Genoa', (SELECT id FROM countries WHERE name = 'Italy'), false),

-- Latvia
('Riga', (SELECT id FROM countries WHERE name = 'Latvia'), false),
('Daugavpils', (SELECT id FROM countries WHERE name = 'Latvia'), false),

-- Lithuania
('Vilnius', (SELECT id FROM countries WHERE name = 'Lithuania'), false),
('Kaunas', (SELECT id FROM countries WHERE name = 'Lithuania'), false),

-- Luxembourg
('Luxembourg City', (SELECT id FROM countries WHERE name = 'Luxembourg'), false),

-- Malta
('Valletta', (SELECT id FROM countries WHERE name = 'Malta'), false),

-- Montenegro
('Podgorica', (SELECT id FROM countries WHERE name = 'Montenegro'), false),

-- Netherlands
('Amsterdam', (SELECT id FROM countries WHERE name = 'Netherlands'), false),
('Rotterdam', (SELECT id FROM countries WHERE name = 'Netherlands'), false),
('The Hague', (SELECT id FROM countries WHERE name = 'Netherlands'), false),
('Utrecht', (SELECT id FROM countries WHERE name = 'Netherlands'), false),
('Eindhoven', (SELECT id FROM countries WHERE name = 'Netherlands'), false),

-- North Macedonia
('Skopje', (SELECT id FROM countries WHERE name = 'North Macedonia'), false),

-- Norway
('Oslo', (SELECT id FROM countries WHERE name = 'Norway'), false),
('Bergen', (SELECT id FROM countries WHERE name = 'Norway'), false),
('Trondheim', (SELECT id FROM countries WHERE name = 'Norway'), false),
('Stavanger', (SELECT id FROM countries WHERE name = 'Norway'), false),

-- Poland
('Warsaw', (SELECT id FROM countries WHERE name = 'Poland'), false),
('Kraków', (SELECT id FROM countries WHERE name = 'Poland'), false),
('Wrocław', (SELECT id FROM countries WHERE name = 'Poland'), false),
('Poznań', (SELECT id FROM countries WHERE name = 'Poland'), false),
('Gdańsk', (SELECT id FROM countries WHERE name = 'Poland'), false),

-- Portugal
('Lisbon', (SELECT id FROM countries WHERE name = 'Portugal'), false),
('Porto', (SELECT id FROM countries WHERE name = 'Portugal'), false),
('Braga', (SELECT id FROM countries WHERE name = 'Portugal'), false),

-- Romania
('Bucharest', (SELECT id FROM countries WHERE name = 'Romania'), false),
('Cluj-Napoca', (SELECT id FROM countries WHERE name = 'Romania'), false),
('Timișoara', (SELECT id FROM countries WHERE name = 'Romania'), false),
('Iași', (SELECT id FROM countries WHERE name = 'Romania'), false),

-- Serbia
('Belgrade', (SELECT id FROM countries WHERE name = 'Serbia'), false),
('Novi Sad', (SELECT id FROM countries WHERE name = 'Serbia'), false),
('Niš', (SELECT id FROM countries WHERE name = 'Serbia'), false),

-- Slovakia
('Bratislava', (SELECT id FROM countries WHERE name = 'Slovakia'), false),
('Košice', (SELECT id FROM countries WHERE name = 'Slovakia'), false),

-- Slovenia
('Ljubljana', (SELECT id FROM countries WHERE name = 'Slovenia'), false),
('Maribor', (SELECT id FROM countries WHERE name = 'Slovenia'), false),

-- Spain
('Madrid', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Barcelona', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Valencia', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Seville', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Zaragoza', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Málaga', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Bilbao', (SELECT id FROM countries WHERE name = 'Spain'), false),

-- Sweden
('Stockholm', (SELECT id FROM countries WHERE name = 'Sweden'), false),
('Gothenburg', (SELECT id FROM countries WHERE name = 'Sweden'), false),
('Malmö', (SELECT id FROM countries WHERE name = 'Sweden'), false),
('Uppsala', (SELECT id FROM countries WHERE name = 'Sweden'), false),

-- Switzerland
('Zurich', (SELECT id FROM countries WHERE name = 'Switzerland'), false),
('Geneva', (SELECT id FROM countries WHERE name = 'Switzerland'), false),
('Basel', (SELECT id FROM countries WHERE name = 'Switzerland'), false),
('Bern', (SELECT id FROM countries WHERE name = 'Switzerland'), false),
('Lausanne', (SELECT id FROM countries WHERE name = 'Switzerland'), false),

-- Ukraine
('Kyiv', (SELECT id FROM countries WHERE name = 'Ukraine'), false),
('Kharkiv', (SELECT id FROM countries WHERE name = 'Ukraine'), false),
('Odesa', (SELECT id FROM countries WHERE name = 'Ukraine'), false),
('Dnipro', (SELECT id FROM countries WHERE name = 'Ukraine'), false),
('Lviv', (SELECT id FROM countries WHERE name = 'Ukraine'), false),

-- United Kingdom
('London', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Birmingham', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Manchester', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Glasgow', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Edinburgh', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Liverpool', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Leeds', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Bristol', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Cardiff', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Belfast', (SELECT id FROM countries WHERE name = 'United Kingdom'), false);

-- Verify the data
SELECT 
    c.name as country, 
    COUNT(ci.id) as city_count 
FROM countries c 
LEFT JOIN cities ci ON c.id = ci.country_id 
GROUP BY c.name 
ORDER BY c.name;