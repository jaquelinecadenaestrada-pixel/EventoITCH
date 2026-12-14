# Etapa 1: Compilar con Maven
FROM maven:3.9.4-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: Crear la imagen ligera para ejecutar
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Copiamos el .jar generado
COPY --from=build /app/target/*.jar app.jar
# Creamos la carpeta para los archivos subidos
RUN mkdir -p /app/uploads
# Exponemos el puerto
EXPOSE 8080
# Comando de ejecución
ENTRYPOINT ["java", "-jar", "app.jar"]