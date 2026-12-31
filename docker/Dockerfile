########################################
# Database
########################################
FROM postgres:19 AS database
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