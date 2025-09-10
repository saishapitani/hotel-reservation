-- 4 room types
INSERT INTO room_type (code, name) VALUES
  ('DOUBLE_DOUBLE','Double Double'),
  ('QUEEN','Queen'),
  ('KING','King'),
  ('SUITE','Suite')
ON CONFLICT (code) DO NOTHING;

-- hotels
INSERT INTO hotel (name, city, state, zipcode) VALUES
  ('SpringHill Suites','Ashburn','VA','20147'),
  ('Fairfiled Inn','Ashburn','VA','20147'),
  ('Courtyard','Ashburn','VA','20147'),
  ('Marriott','Ashburn','VA','20147'),
  ('SpringHill Suites','Herndon','VA','20166'),
  ('Fairfiled Inn','Herndon','VA','20166'),
  ('Courtyard','Herndon','VA','20166'),
  ('Marriott','Herndon','VA','20166'),
  ('SpringHill Suites','Reston','VA','20173'),
  ('Fairfiled Inn','Reston','VA','20173'),
  ('Courtyard','Reston','VA','20173'),
  ('Marriott','Reston','VA','20173')
ON CONFLICT DO NOTHING;

-- helper ids
WITH rt AS (
  SELECT name, id FROM room_type
), h AS (
  SELECT name, city, state, zipcode, id FROM hotel
)
-- base prices per hotel x room_type (total_rooms = 10)
INSERT INTO hotel_room (hotel_id, room_type_id, base_price, total_rooms)
SELECT h.id,
       rt.id,
       prices.price,
       10
FROM (
  VALUES
  -- Ashburn 20147
  ('SpringHill Suites','Ashburn','VA','20147','Double Double',129.00),
  ('SpringHill Suites','Ashburn','VA','20147','Queen',139.00),
  ('SpringHill Suites','Ashburn','VA','20147','King',149.00),
  ('SpringHill Suites','Ashburn','VA','20147','Suite',159.00),

  ('Fairfiled Inn','Ashburn','VA','20147','Double Double',139.00),
  ('Fairfiled Inn','Ashburn','VA','20147','Queen',149.00),
  ('Fairfiled Inn','Ashburn','VA','20147','King',159.00),
  ('Fairfiled Inn','Ashburn','VA','20147','Suite',169.00),

  ('Courtyard','Ashburn','VA','20147','Double Double',149.00),
  ('Courtyard','Ashburn','VA','20147','Queen',159.00),
  ('Courtyard','Ashburn','VA','20147','King',169.00),
  ('Courtyard','Ashburn','VA','20147','Suite',179.00),

  ('Marriott','Ashburn','VA','20147','Double Double',159.00),
  ('Marriott','Ashburn','VA','20147','Queen',169.00),
  ('Marriott','Ashburn','VA','20147','King',179.00),
  ('Marriott','Ashburn','VA','20147','Suite',189.00),

  -- Herndon 20166 (same as Ashburn)
  ('SpringHill Suites','Herndon','VA','20166','Double Double',129.00),
  ('SpringHill Suites','Herndon','VA','20166','Queen',139.00),
  ('SpringHill Suites','Herndon','VA','20166','King',149.00),
  ('SpringHill Suites','Herndon','VA','20166','Suite',159.00),

  ('Fairfiled Inn','Herndon','VA','20166','Double Double',139.00),
  ('Fairfiled Inn','Herndon','VA','20166','Queen',149.00),
  ('Fairfiled Inn','Herndon','VA','20166','King',159.00),
  ('Fairfiled Inn','Herndon','VA','20166','Suite',169.00),

  ('Courtyard','Herndon','VA','20166','Double Double',149.00),
  ('Courtyard','Herndon','VA','20166','Queen',159.00),
  ('Courtyard','Herndon','VA','20166','King',169.00),
  ('Courtyard','Herndon','VA','20166','Suite',179.00),

  ('Marriott','Herndon','VA','20166','Double Double',159.00),
  ('Marriott','Herndon','VA','20166','Queen',169.00),
  ('Marriott','Herndon','VA','20166','King',179.00),
  ('Marriott','Herndon','VA','20166','Suite',189.00),

  -- Reston 20173 (same as Ashburn)
  ('SpringHill Suites','Reston','VA','20173','Double Double',129.00),
  ('SpringHill Suites','Reston','VA','20173','Queen',139.00),
  ('SpringHill Suites','Reston','VA','20173','King',149.00),
  ('SpringHill Suites','Reston','VA','20173','Suite',159.00),

  ('Fairfiled Inn','Reston','VA','20173','Double Double',139.00),
  ('Fairfiled Inn','Reston','VA','20173','Queen',149.00),
  ('Fairfiled Inn','Reston','VA','20173','King',159.00),
  ('Fairfiled Inn','Reston','VA','20173','Suite',169.00),

  ('Courtyard','Reston','VA','20173','Double Double',149.00),
  ('Courtyard','Reston','VA','20173','Queen',159.00),
  ('Courtyard','Reston','VA','20173','King',169.00),
  ('Courtyard','Reston','VA','20173','Suite',179.00),

  ('Marriott','Reston','VA','20173','Double Double',159.00),
  ('Marriott','Reston','VA','20173','Queen',169.00),
  ('Marriott','Reston','VA','20173','King',179.00),
  ('Marriott','Reston','VA','20173','Suite',189.00)
) AS prices(hotel_name, city, state, zipcode, room_type_name, price)
JOIN h  ON h.name=prices.hotel_name AND h.city=prices.city AND h.state=prices.state AND h.zipcode=prices.zipcode
JOIN rt ON rt.name=prices.room_type_name
ON CONFLICT (hotel_id, room_type_id) DO UPDATE SET base_price = EXCLUDED.base_price;
