########################################
# Database
########################################
FROM postgres:19
COPY database/init/01-init.sql /docker-entrypoint-initdb.d/01-init.sql
USER postgres


########################################
# Backend
########################################
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY backend/target/*.war app.war
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.war"]

########################################
# Frontend
########################################