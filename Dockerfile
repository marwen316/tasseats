FROM node:22-bookworm-slim AS frontend
WORKDIR /app
COPY frontend/ .
RUN npm install && npm run build
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app
COPY backend/ .
COPY --from=frontend /app/dist/storefront/browser/ src/main/resources/static/
RUN mvn -B package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /app/target/*.jar app.jar
USER 10001
ENTRYPOINT ["java","-XX:MaxRAMPercentage=65","-jar","app.jar"]
