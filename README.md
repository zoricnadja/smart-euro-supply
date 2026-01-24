# SmartEuroSupply

## PostgreSQL

### Connecting pgAdmin to PostgreSQL (Troubleshooting)

If pgAdmin cannot connect to the PostgreSQL container, the issue is usually related to Docker networking.

pgAdmin and PostgreSQL must be on the same Docker network.

The following commands helped resolve the connection issue:

```bash
docker network connect smarteurosupply_app-network pgadmin-smarteurosupply
```

This command manually connects the pgadmin-smarteurosupply container to the same Docker network used by the application and PostgreSQL containers.

To verify that pgAdmin is connected to the correct network, run:

```bash
docker inspect pgadmin-smarteurosupply --format '{{json .NetworkSettings.Networks}}'
```

Make sure that `smarteurosupply_app-network` appears in the output.

---

### Loading Initial Data - Cities and Countries

#### 1. Start the Application

First, ensure your database schema is created by starting the application:

```bash
docker-compose up -d
```

Wait for the application to fully start and create the database tables (check logs with `docker-compose logs -f`).

#### 2. Copy the SQL Script to the Database Container

Copy the `address-data.sql` file to your PostgreSQL container:

```bash
docker cp address-data.sql db-smarteurosupply:/tmp/address-data.sql
```

**Note:** Replace `db-smarteurosupply` with your actual PostgreSQL container name if different. You can find your container name with:

```bash
docker ps
```

#### 3. Execute the SQL Script

Run the script inside the PostgreSQL container:

```bash
docker exec -it db-smarteurosupply psql -U postgres -d db -f /tmp/address-data.sql
```

**Note:** Adjust the following if your setup is different:
- `-U postgres` - replace `postgres` with your database username
- `-d db` - replace `db` with your database name

#### 4. Verify the Data

Check that the data was loaded successfully:

```bash
docker exec -it db-smarteurosupply psql -U postgres -d db -c "SELECT COUNT(*) FROM country;"
```

```bash
docker exec -it db-smarteurosupply psql -U postgres -d db -c "SELECT COUNT(*) FROM city;"
```

You should see:
- 37 countries
- 140+ cities