#!/bin/bash
# Creates one database per microservice inside the single shared Postgres
# container. Each service still "owns" its own database - they are never
# queried cross-database - this just keeps the docker-compose footprint
# small enough for a laptop instead of running four separate Postgres
# containers.
set -e

for DB in authdb moviedb bookingdb paymentdb; do
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
    SELECT 'CREATE DATABASE $DB' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = '$DB')\gexec
EOSQL
done
