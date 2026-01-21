-- Script to populate European countries and cities
-- Run this after your schema is created

-- Insert European countries
INSERT INTO country (name, is_deleted) VALUES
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

INSERT INTO city (name, country_id, is_deleted) VALUES
-- Albania
('Tirana', (SELECT id FROM country WHERE name = 'Albania'), false),
('Durrës', (SELECT id FROM country WHERE name = 'Albania'), false),

-- Austria
('Vienna', (SELECT id FROM country WHERE name = 'Austria'), false),
('Graz', (SELECT id FROM country WHERE name = 'Austria'), false),
('Salzburg', (SELECT id FROM country WHERE name = 'Austria'), false),
('Innsbruck', (SELECT id FROM country WHERE name = 'Austria'), false),

-- Belgium
('Brussels', (SELECT id FROM country WHERE name = 'Belgium'), false),
('Antwerp', (SELECT id FROM country WHERE name = 'Belgium'), false),
('Ghent', (SELECT id FROM country WHERE name = 'Belgium'), false),
('Bruges', (SELECT id FROM country WHERE name = 'Belgium'), false),

-- Bosnia and Herzegovina
('Sarajevo', (SELECT id FROM country WHERE name = 'Bosnia and Herzegovina'), false),
('Banja Luka', (SELECT id FROM country WHERE name = 'Bosnia and Herzegovina'), false),

-- Bulgaria
('Sofia', (SELECT id FROM country WHERE name = 'Bulgaria'), false),
('Plovdiv', (SELECT id FROM country WHERE name = 'Bulgaria'), false),
('Varna', (SELECT id FROM country WHERE name = 'Bulgaria'), false),

-- Croatia
('Zagreb', (SELECT id FROM country WHERE name = 'Croatia'), false),
('Split', (SELECT id FROM country WHERE name = 'Croatia'), false),
('Dubrovnik', (SELECT id FROM country WHERE name = 'Croatia'), false),
('Rijeka', (SELECT id FROM country WHERE name = 'Croatia'), false),

-- Cyprus
('Nicosia', (SELECT id FROM country WHERE name = 'Cyprus'), false),
('Limassol', (SELECT id FROM country WHERE name = 'Cyprus'), false),

-- Czech Republic
('Prague', (SELECT id FROM country WHERE name = 'Czech Republic'), false),
('Brno', (SELECT id FROM country WHERE name = 'Czech Republic'), false),
('Ostrava', (SELECT id FROM country WHERE name = 'Czech Republic'), false),

-- Denmark
('Copenhagen', (SELECT id FROM country WHERE name = 'Denmark'), false),
('Aarhus', (SELECT id FROM country WHERE name = 'Denmark'), false),
('Odense', (SELECT id FROM country WHERE name = 'Denmark'), false),

-- Estonia
('Tallinn', (SELECT id FROM country WHERE name = 'Estonia'), false),
('Tartu', (SELECT id FROM country WHERE name = 'Estonia'), false),

-- Finland
('Helsinki', (SELECT id FROM country WHERE name = 'Finland'), false),
('Espoo', (SELECT id FROM country WHERE name = 'Finland'), false),
('Tampere', (SELECT id FROM country WHERE name = 'Finland'), false),
('Turku', (SELECT id FROM country WHERE name = 'Finland'), false),

-- France
('Paris', (SELECT id FROM country WHERE name = 'France'), false),
('Marseille', (SELECT id FROM country WHERE name = 'France'), false),
('Lyon', (SELECT id FROM country WHERE name = 'France'), false),
('Toulouse', (SELECT id FROM country WHERE name = 'France'), false),
('Nice', (SELECT id FROM country WHERE name = 'France'), false),
('Nantes', (SELECT id FROM country WHERE name = 'France'), false),
('Bordeaux', (SELECT id FROM country WHERE name = 'France'), false),
('Lille', (SELECT id FROM country WHERE name = 'France'), false),

-- Germany
('Berlin', (SELECT id FROM country WHERE name = 'Germany'), false),
('Hamburg', (SELECT id FROM country WHERE name = 'Germany'), false),
('Munich', (SELECT id FROM country WHERE name = 'Germany'), false),
('Cologne', (SELECT id FROM country WHERE name = 'Germany'), false),
('Frankfurt', (SELECT id FROM country WHERE name = 'Germany'), false),
('Stuttgart', (SELECT id FROM country WHERE name = 'Germany'), false),
('Düsseldorf', (SELECT id FROM country WHERE name = 'Germany'), false),
('Dortmund', (SELECT id FROM country WHERE name = 'Germany'), false),
('Leipzig', (SELECT id FROM country WHERE name = 'Germany'), false),
('Dresden', (SELECT id FROM country WHERE name = 'Germany'), false),

-- Greece
('Athens', (SELECT id FROM country WHERE name = 'Greece'), false),
('Thessaloniki', (SELECT id FROM country WHERE name = 'Greece'), false),
('Patras', (SELECT id FROM country WHERE name = 'Greece'), false),
('Heraklion', (SELECT id FROM country WHERE name = 'Greece'), false),

-- Hungary
('Budapest', (SELECT id FROM country WHERE name = 'Hungary'), false),
('Debrecen', (SELECT id FROM country WHERE name = 'Hungary'), false),
('Szeged', (SELECT id FROM country WHERE name = 'Hungary'), false),

-- Iceland
('Reykjavik', (SELECT id FROM country WHERE name = 'Iceland'), false),

-- Ireland
('Dublin', (SELECT id FROM country WHERE name = 'Ireland'), false),
('Cork', (SELECT id FROM country WHERE name = 'Ireland'), false),
('Galway', (SELECT id FROM country WHERE name = 'Ireland'), false),
('Limerick', (SELECT id FROM country WHERE name = 'Ireland'), false),

-- Italy
('Rome', (SELECT id FROM country WHERE name = 'Italy'), false),
('Milan', (SELECT id FROM country WHERE name = 'Italy'), false),
('Naples', (SELECT id FROM country WHERE name = 'Italy'), false),
('Turin', (SELECT id FROM country WHERE name = 'Italy'), false),
('Florence', (SELECT id FROM country WHERE name = 'Italy'), false),
('Venice', (SELECT id FROM country WHERE name = 'Italy'), false),
('Bologna', (SELECT id FROM country WHERE name = 'Italy'), false),
('Genoa', (SELECT id FROM country WHERE name = 'Italy'), false),

-- Latvia
('Riga', (SELECT id FROM country WHERE name = 'Latvia'), false),
('Daugavpils', (SELECT id FROM country WHERE name = 'Latvia'), false),

-- Lithuania
('Vilnius', (SELECT id FROM country WHERE name = 'Lithuania'), false),
('Kaunas', (SELECT id FROM country WHERE name = 'Lithuania'), false),

-- Luxembourg
('Luxembourg City', (SELECT id FROM country WHERE name = 'Luxembourg'), false),

-- Malta
('Valletta', (SELECT id FROM country WHERE name = 'Malta'), false),

-- Montenegro
('Podgorica', (SELECT id FROM country WHERE name = 'Montenegro'), false),

-- Netherlands
('Amsterdam', (SELECT id FROM country WHERE name = 'Netherlands'), false),
('Rotterdam', (SELECT id FROM country WHERE name = 'Netherlands'), false),
('The Hague', (SELECT id FROM country WHERE name = 'Netherlands'), false),
('Utrecht', (SELECT id FROM country WHERE name = 'Netherlands'), false),
('Eindhoven', (SELECT id FROM country WHERE name = 'Netherlands'), false),

-- North Macedonia
('Skopje', (SELECT id FROM country WHERE name = 'North Macedonia'), false),

-- Norway
('Oslo', (SELECT id FROM country WHERE name = 'Norway'), false),
('Bergen', (SELECT id FROM country WHERE name = 'Norway'), false),
('Trondheim', (SELECT id FROM country WHERE name = 'Norway'), false),
('Stavanger', (SELECT id FROM country WHERE name = 'Norway'), false),

-- Poland
('Warsaw', (SELECT id FROM country WHERE name = 'Poland'), false),
('Kraków', (SELECT id FROM country WHERE name = 'Poland'), false),
('Wrocław', (SELECT id FROM country WHERE name = 'Poland'), false),
('Poznań', (SELECT id FROM country WHERE name = 'Poland'), false),
('Gdańsk', (SELECT id FROM country WHERE name = 'Poland'), false),

-- Portugal
('Lisbon', (SELECT id FROM country WHERE name = 'Portugal'), false),
('Porto', (SELECT id FROM country WHERE name = 'Portugal'), false),
('Braga', (SELECT id FROM country WHERE name = 'Portugal'), false),

-- Romania
('Bucharest', (SELECT id FROM country WHERE name = 'Romania'), false),
('Cluj-Napoca', (SELECT id FROM country WHERE name = 'Romania'), false),
('Timișoara', (SELECT id FROM country WHERE name = 'Romania'), false),
('Iași', (SELECT id FROM country WHERE name = 'Romania'), false),

-- Serbia
('Belgrade', (SELECT id FROM country WHERE name = 'Serbia'), false),
('Novi Sad', (SELECT id FROM country WHERE name = 'Serbia'), false),
('Niš', (SELECT id FROM country WHERE name = 'Serbia'), false),

-- Slovakia
('Bratislava', (SELECT id FROM country WHERE name = 'Slovakia'), false),
('Košice', (SELECT id FROM country WHERE name = 'Slovakia'), false),

-- Slovenia
('Ljubljana', (SELECT id FROM country WHERE name = 'Slovenia'), false),
('Maribor', (SELECT id FROM country WHERE name = 'Slovenia'), false),

-- Spain
('Madrid', (SELECT id FROM country WHERE name = 'Spain'), false),
('Barcelona', (SELECT id FROM country WHERE name = 'Spain'), false),
('Valencia', (SELECT id FROM country WHERE name = 'Spain'), false),
('Seville', (SELECT id FROM country WHERE name = 'Spain'), false),
('Zaragoza', (SELECT id FROM country WHERE name = 'Spain'), false),
('Málaga', (SELECT id FROM country WHERE name = 'Spain'), false),
('Bilbao', (SELECT id FROM country WHERE name = 'Spain'), false),

-- Sweden
('Stockholm', (SELECT id FROM country WHERE name = 'Sweden'), false),
('Gothenburg', (SELECT id FROM country WHERE name = 'Sweden'), false),
('Malmö', (SELECT id FROM country WHERE name = 'Sweden'), false),
('Uppsala', (SELECT id FROM country WHERE name = 'Sweden'), false),

-- Switzerland
('Zurich', (SELECT id FROM country WHERE name = 'Switzerland'), false),
('Geneva', (SELECT id FROM country WHERE name = 'Switzerland'), false),
('Basel', (SELECT id FROM country WHERE name = 'Switzerland'), false),
('Bern', (SELECT id FROM country WHERE name = 'Switzerland'), false),
('Lausanne', (SELECT id FROM country WHERE name = 'Switzerland'), false),

-- Ukraine
('Kyiv', (SELECT id FROM country WHERE name = 'Ukraine'), false),
('Kharkiv', (SELECT id FROM country WHERE name = 'Ukraine'), false),
('Odesa', (SELECT id FROM country WHERE name = 'Ukraine'), false),
('Dnipro', (SELECT id FROM country WHERE name = 'Ukraine'), false),
('Lviv', (SELECT id FROM country WHERE name = 'Ukraine'), false),

-- United Kingdom
('London', (SELECT id FROM country WHERE name = 'United Kingdom'), false),
('Birmingham', (SELECT id FROM country WHERE name = 'United Kingdom'), false),
('Manchester', (SELECT id FROM country WHERE name = 'United Kingdom'), false),
('Glasgow', (SELECT id FROM country WHERE name = 'United Kingdom'), false),
('Edinburgh', (SELECT id FROM country WHERE name = 'United Kingdom'), false),
('Liverpool', (SELECT id FROM country WHERE name = 'United Kingdom'), false),
('Leeds', (SELECT id FROM country WHERE name = 'United Kingdom'), false),
('Bristol', (SELECT id FROM country WHERE name = 'United Kingdom'), false),
('Cardiff', (SELECT id FROM country WHERE name = 'United Kingdom'), false),
('Belfast', (SELECT id FROM country WHERE name = 'United Kingdom'), false);

-- Verify the data
SELECT 
    c.name as country, 
    COUNT(ci.id) as city_count 
FROM country c 
LEFT JOIN city ci ON c.id = ci.country_id 
GROUP BY c.name 
ORDER BY c.name;