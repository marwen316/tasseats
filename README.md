# TASSEATS

Boutique alimentaire France FR/EN. Développement en cours, non destiné à la production.

## Local
Java 21, Maven, Node 22, Docker. Définir DB_PASSWORD et ADMIN_PASSWORD dans le shell. Lancer docker compose up -d, puis cd backend && mvn spring-boot:run. Dans un autre terminal cd frontend && npm install && npm start.

Catalogue public GET /api/products. API admin /api/admin/products (HTTP Basic, utilisateur admin, mot de passe via environnement; HTTPS obligatoire hors localhost). Pour les mutations récupérer GET /api/admin/csrf et transmettre le cookie et le token dans l'en-tête indiqué. Aucun compte admin si ADMIN_PASSWORD absent. Authentification provisoire pour développement uniquement.

Interface admin, stockage médias, commandes et Stripe restent à implémenter. Ne jamais committer de secrets.
