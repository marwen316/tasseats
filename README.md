# TASSEATS

Boutique alimentaire mono-vendeur France, FR/EN.

## Local backend
Java 21, Maven, Docker. Set DB_PASSWORD in your shell, run `docker compose up -d`, then `cd backend && mvn spring-boot:run`. GET http://localhost:8080/api/products returns active products (initially empty).

Angular storefront/admin, authentication, Stripe Checkout and S3 are planned, not implemented. No real payments. Never commit secrets.
