-- Run once after installing PostgreSQL 17 (as the postgres superuser):
--   & "C:\Program Files\PostgreSQL\17\bin\psql.exe" -U postgres -f C:\common-backend\db\init.sql
-- (ASCII only on purpose: the Windows console can mangle non-ASCII in psql scripts.)

CREATE ROLE ldhproject WITH LOGIN PASSWORD 'ldhproject';

CREATE DATABASE ldhproject OWNER ldhproject ENCODING 'UTF8';

GRANT ALL PRIVILEGES ON DATABASE ldhproject TO ldhproject;

\connect ldhproject

GRANT ALL ON SCHEMA public TO ldhproject;

-- The todos table itself is created by the application on startup
-- (spring.sql.init -> backend/src/main/resources/db/schema.sql).
