INSERT INTO country (name) VALUES
('Albania'),
('Austria'),
('Belgium'),
('Bosnia and Herzegovina'),
('Bulgaria'),
('Croatia'),
('Cyprus'),
('Czech Republic'),
('Denmark'),
('Estonia'),
('Finland'),
('France'),
('Germany'),
('Greece'),
('Hungary'),
('Iceland'),
('Ireland'),
('Italy'),
('Latvia'),
('Lithuania'),
('Luxembourg'),
('Malta'),
('Montenegro'),
('Netherlands'),
('North Macedonia'),
('Norway'),
('Poland'),
('Portugal'),
('Romania'),
('Serbia'),
('Slovakia'),
('Slovenia'),
('Spain'),
('Sweden'),
('Switzerland'),
('Ukraine'),
('United Kingdom');

INSERT INTO city (name, country_id) VALUES
('Tirana', (SELECT id FROM country WHERE name = 'Albania')),
('Durrës', (SELECT id FROM country WHERE name = 'Albania')),

('Vienna', (SELECT id FROM country WHERE name = 'Austria')),
('Graz', (SELECT id FROM country WHERE name = 'Austria')),
('Salzburg', (SELECT id FROM country WHERE name = 'Austria')),
('Innsbruck', (SELECT id FROM country WHERE name = 'Austria')),

('Brussels', (SELECT id FROM country WHERE name = 'Belgium')),
('Antwerp', (SELECT id FROM country WHERE name = 'Belgium')),
('Ghent', (SELECT id FROM country WHERE name = 'Belgium')),
('Bruges', (SELECT id FROM country WHERE name = 'Belgium')),

('Sarajevo', (SELECT id FROM country WHERE name = 'Bosnia and Herzegovina')),
('Banja Luka', (SELECT id FROM country WHERE name = 'Bosnia and Herzegovina')),

('Sofia', (SELECT id FROM country WHERE name = 'Bulgaria')),
('Plovdiv', (SELECT id FROM country WHERE name = 'Bulgaria')),
('Varna', (SELECT id FROM country WHERE name = 'Bulgaria')),

('Zagreb', (SELECT id FROM country WHERE name = 'Croatia')),
('Split', (SELECT id FROM country WHERE name = 'Croatia')),
('Dubrovnik', (SELECT id FROM country WHERE name = 'Croatia')),
('Rijeka', (SELECT id FROM country WHERE name = 'Croatia')),

('Nicosia', (SELECT id FROM country WHERE name = 'Cyprus')),
('Limassol', (SELECT id FROM country WHERE name = 'Cyprus')),

('Prague', (SELECT id FROM country WHERE name = 'Czech Republic')),
('Brno', (SELECT id FROM country WHERE name = 'Czech Republic')),
('Ostrava', (SELECT id FROM country WHERE name = 'Czech Republic')),

('Copenhagen', (SELECT id FROM country WHERE name = 'Denmark')),
('Aarhus', (SELECT id FROM country WHERE name = 'Denmark')),
('Odense', (SELECT id FROM country WHERE name = 'Denmark')),

('Tallinn', (SELECT id FROM country WHERE name = 'Estonia')),
('Tartu', (SELECT id FROM country WHERE name = 'Estonia')),

('Helsinki', (SELECT id FROM country WHERE name = 'Finland')),
('Espoo', (SELECT id FROM country WHERE name = 'Finland')),
('Tampere', (SELECT id FROM country WHERE name = 'Finland')),
('Turku', (SELECT id FROM country WHERE name = 'Finland')),

('Paris', (SELECT id FROM country WHERE name = 'France')),
('Marseille', (SELECT id FROM country WHERE name = 'France')),
('Lyon', (SELECT id FROM country WHERE name = 'France')),
('Toulouse', (SELECT id FROM country WHERE name = 'France')),
('Nice', (SELECT id FROM country WHERE name = 'France')),
('Nantes', (SELECT id FROM country WHERE name = 'France')),
('Bordeaux', (SELECT id FROM country WHERE name = 'France')),
('Lille', (SELECT id FROM country WHERE name = 'France')),

('Berlin', (SELECT id FROM country WHERE name = 'Germany')),
('Hamburg', (SELECT id FROM country WHERE name = 'Germany')),
('Munich', (SELECT id FROM country WHERE name = 'Germany')),
('Cologne', (SELECT id FROM country WHERE name = 'Germany')),
('Frankfurt', (SELECT id FROM country WHERE name = 'Germany')),
('Stuttgart', (SELECT id FROM country WHERE name = 'Germany')),
('Düsseldorf', (SELECT id FROM country WHERE name = 'Germany')),
('Dortmund', (SELECT id FROM country WHERE name = 'Germany')),
('Leipzig', (SELECT id FROM country WHERE name = 'Germany')),
('Dresden', (SELECT id FROM country WHERE name = 'Germany')),

('Athens', (SELECT id FROM country WHERE name = 'Greece')),
('Thessaloniki', (SELECT id FROM country WHERE name = 'Greece')),
('Patras', (SELECT id FROM country WHERE name = 'Greece')),
('Heraklion', (SELECT id FROM country WHERE name = 'Greece')),

('Budapest', (SELECT id FROM country WHERE name = 'Hungary')),
('Debrecen', (SELECT id FROM country WHERE name = 'Hungary')),
('Szeged', (SELECT id FROM country WHERE name = 'Hungary')),

('Reykjavik', (SELECT id FROM country WHERE name = 'Iceland')),

('Dublin', (SELECT id FROM country WHERE name = 'Ireland')),
('Cork', (SELECT id FROM country WHERE name = 'Ireland')),
('Galway', (SELECT id FROM country WHERE name = 'Ireland')),
('Limerick', (SELECT id FROM country WHERE name = 'Ireland')),

('Rome', (SELECT id FROM country WHERE name = 'Italy')),
('Milan', (SELECT id FROM country WHERE name = 'Italy')),
('Naples', (SELECT id FROM country WHERE name = 'Italy')),
('Turin', (SELECT id FROM country WHERE name = 'Italy')),
('Florence', (SELECT id FROM country WHERE name = 'Italy')),
('Venice', (SELECT id FROM country WHERE name = 'Italy')),
('Bologna', (SELECT id FROM country WHERE name = 'Italy')),
('Genoa', (SELECT id FROM country WHERE name = 'Italy')),

('Riga', (SELECT id FROM country WHERE name = 'Latvia')),
('Daugavpils', (SELECT id FROM country WHERE name = 'Latvia')),

('Vilnius', (SELECT id FROM country WHERE name = 'Lithuania')),
('Kaunas', (SELECT id FROM country WHERE name = 'Lithuania')),

('Luxembourg City', (SELECT id FROM country WHERE name = 'Luxembourg')),

('Valletta', (SELECT id FROM country WHERE name = 'Malta')),

('Podgorica', (SELECT id FROM country WHERE name = 'Montenegro')),

('Amsterdam', (SELECT id FROM country WHERE name = 'Netherlands')),
('Rotterdam', (SELECT id FROM country WHERE name = 'Netherlands')),
('The Hague', (SELECT id FROM country WHERE name = 'Netherlands')),
('Utrecht', (SELECT id FROM country WHERE name = 'Netherlands')),
('Eindhoven', (SELECT id FROM country WHERE name = 'Netherlands')),

('Skopje', (SELECT id FROM country WHERE name = 'North Macedonia')),

('Oslo', (SELECT id FROM country WHERE name = 'Norway')),
('Bergen', (SELECT id FROM country WHERE name = 'Norway')),
('Trondheim', (SELECT id FROM country WHERE name = 'Norway')),
('Stavanger', (SELECT id FROM country WHERE name = 'Norway')),

('Warsaw', (SELECT id FROM country WHERE name = 'Poland')),
('Kraków', (SELECT id FROM country WHERE name = 'Poland')),
('Wrocław', (SELECT id FROM country WHERE name = 'Poland')),
('Poznań', (SELECT id FROM country WHERE name = 'Poland')),
('Gdańsk', (SELECT id FROM country WHERE name = 'Poland')),

('Lisbon', (SELECT id FROM country WHERE name = 'Portugal')),
('Porto', (SELECT id FROM country WHERE name = 'Portugal')),
('Braga', (SELECT id FROM country WHERE name = 'Portugal')),

('Bucharest', (SELECT id FROM country WHERE name = 'Romania')),
('Cluj-Napoca', (SELECT id FROM country WHERE name = 'Romania')),
('Timișoara', (SELECT id FROM country WHERE name = 'Romania')),
('Iași', (SELECT id FROM country WHERE name = 'Romania')),

('Belgrade', (SELECT id FROM country WHERE name = 'Serbia')),
('Novi Sad', (SELECT id FROM country WHERE name = 'Serbia')),
('Niš', (SELECT id FROM country WHERE name = 'Serbia')),

('Bratislava', (SELECT id FROM country WHERE name = 'Slovakia')),
('Košice', (SELECT id FROM country WHERE name = 'Slovakia')),

('Ljubljana', (SELECT id FROM country WHERE name = 'Slovenia')),
('Maribor', (SELECT id FROM country WHERE name = 'Slovenia')),

('Madrid', (SELECT id FROM country WHERE name = 'Spain')),
('Barcelona', (SELECT id FROM country WHERE name = 'Spain')),
('Valencia', (SELECT id FROM country WHERE name = 'Spain')),
('Seville', (SELECT id FROM country WHERE name = 'Spain')),
('Zaragoza', (SELECT id FROM country WHERE name = 'Spain')),
('Málaga', (SELECT id FROM country WHERE name = 'Spain')),
('Bilbao', (SELECT id FROM country WHERE name = 'Spain')),

('Stockholm', (SELECT id FROM country WHERE name = 'Sweden')),
('Gothenburg', (SELECT id FROM country WHERE name = 'Sweden')),
('Malmö', (SELECT id FROM country WHERE name = 'Sweden')),
('Uppsala', (SELECT id FROM country WHERE name = 'Sweden')),

('Zurich', (SELECT id FROM country WHERE name = 'Switzerland')),
('Geneva', (SELECT id FROM country WHERE name = 'Switzerland')),
('Basel', (SELECT id FROM country WHERE name = 'Switzerland')),
('Bern', (SELECT id FROM country WHERE name = 'Switzerland')),
('Lausanne', (SELECT id FROM country WHERE name = 'Switzerland')),

('Kyiv', (SELECT id FROM country WHERE name = 'Ukraine')),
('Kharkiv', (SELECT id FROM country WHERE name = 'Ukraine')),
('Odesa', (SELECT id FROM country WHERE name = 'Ukraine')),
('Dnipro', (SELECT id FROM country WHERE name = 'Ukraine')),
('Lviv', (SELECT id FROM country WHERE name = 'Ukraine')),

('London', (SELECT id FROM country WHERE name = 'United Kingdom')),
('Birmingham', (SELECT id FROM country WHERE name = 'United Kingdom')),
('Manchester', (SELECT id FROM country WHERE name = 'United Kingdom')),
('Glasgow', (SELECT id FROM country WHERE name = 'United Kingdom')),
('Edinburgh', (SELECT id FROM country WHERE name = 'United Kingdom')),
('Liverpool', (SELECT id FROM country WHERE name = 'United Kingdom')),
('Leeds', (SELECT id FROM country WHERE name = 'United Kingdom')),
('Bristol', (SELECT id FROM country WHERE name = 'United Kingdom')),
('Cardiff', (SELECT id FROM country WHERE name = 'United Kingdom')),
('Belfast', (SELECT id FROM country WHERE name = 'United Kingdom'));

SELECT 
    c.name as country, 
    COUNT(ci.id) as city_count 
FROM country c 
LEFT JOIN city ci ON c.id = ci.country_id 
GROUP BY c.name 
ORDER BY c.name;