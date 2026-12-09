# TASSEATS

Boutique alimentaire mono-vendeur pour la France, en français et anglais.

## Architecture
- `backend/` : Java 21, Spring Boot, PostgreSQL, Flyway.
- `frontend/` : workspace Angular 20, boutique et administration.
- Paiement prévu : Stripe Checkout hébergé, confirmation par webhook signé, montants calculés côté serveur.
- Médias : stockage compatible S3 prévu.

## État
Socle initial en développement, non destiné à la production. Aucun paiement réel activé.

## Sécurité
Ne jamais committer de secrets. Les routes privées doivent être protégées côté serveur. Les informations alimentaires, allergènes et conditions de vente doivent être validées avant publication.
