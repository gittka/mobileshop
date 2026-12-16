#!/bin/sh
# Runs on first postgres initialisation only (empty data volume). Creates the
# one database per microservice. Idempotent: re-running against a populated
# cluster is a no-op because CREATE DATABASE is guarded per database.
#
# The stock postgres image does not understand POSTGRES_MULTIPLE_DATABASES,
# so the databases are provisioned here instead. All services connect as the
# superuser $POSTGRES_USER (created by the image), which can access every db.

set -e

DBS="identity_db user_db store_db catalog_db order_db payment_db messaging_db review_db notification_db admin_db"

for db in $DBS; do
    # A bare "CREATE DATABASE" errors if it already exists; suppress that.
    psql -v ON_ERROR_STOP=0 -U "$POSTGRES_USER" -d "$POSTGRES_DB" \
        -c "CREATE DATABASE $db OWNER $POSTGRES_USER;" \
        || echo "database $db already exists, skipping"
done
