-- connect to postgresql as user postgres

-- import ’FSAD2024 Records’ database
\i records.sql

-- list tables
\dt

-- View contents of each table
-- artist table
SELECT * FROM artist;

-- genre table
SELECT * FROM genre;

-- record table
SELECT * FROM record;

-- recordcopy table
SELECT * FROM recordcopy;

-- recordshop table
SELECT * FROM recordshop;