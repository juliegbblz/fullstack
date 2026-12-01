-- Cours 3 « Éprouver » : volume représentatif de données.
-- Chargé uniquement avec le profil "mesure" (voir application-mesure.yaml).
-- 10 000 films, 2 000 acteurs, 5 acteurs par film (50 000 liens).
INSERT INTO film (titre, realisateur, date_sortie, genre)
SELECT 'Film ' || n,
       'Realisateur ' || (n % 500),
       DATE '1950-01-01' + (n % 27000),
       (ARRAY['ROMANCE','HORREUR','FANTASY','THRILLER','DRAME','COMEDIE','SCIENCE_FICTION','ACTION'])[1 + n % 8]
FROM generate_series(1, 10000) AS n;

INSERT INTO acteur (nom)
SELECT 'Acteur ' || n FROM generate_series(1, 2000) AS n;

INSERT INTO film_acteur (id_film, id_acteur)
SELECT f.id, 3 + ((f.id * 7 + k * 13) % 2000)
FROM film f CROSS JOIN generate_series(1, 5) AS k
WHERE f.id > 2;
