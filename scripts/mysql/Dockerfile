FROM mysql:8.0

COPY create-sod-databases.sql /docker-entrypoint-initdb.d/01-create-sod-databases.sql
COPY init-sample-data.sql /docker-entrypoint-initdb.d/02-init-sample-data.sql