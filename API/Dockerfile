# Usa una imagen base con la versión de Java que estás usando (Java 21)
# maven:3.9.5-eclipse-temurin-21 es ideal para construir y compilar
FROM maven:3.9.5-eclipse-temurin-21 AS build

# Establece el directorio de trabajo dentro del contenedor
WORKDIR /app

# Copia el archivo de configuración de Maven (pom.xml) primero para aprovechar el cache de Docker
COPY pom.xml .

# Descarga las dependencias, si cambian, se invalida el cache de aquí en adelante
RUN mvn dependency:go-offline

# Copia el código fuente de tu aplicación
COPY src ./src

# Empaqueta la aplicación en un archivo JAR ejecutable
RUN mvn package -DskipTests

# --------------------------------------------------------------------------------
# ETAPA DE EJECUCIÓN (Usamos una imagen más ligera para el despliegue final)
# --------------------------------------------------------------------------------

# Usa una imagen base JDK 21 solo para ejecutar (más pequeña y segura)
FROM eclipse-temurin:21-jdk-alpine

# Expone el puerto donde se ejecutará tu API (el 8081 por defecto de Spring Boot)
EXPOSE 8081

# Establece el directorio de trabajo
WORKDIR /app

# Copia el JAR ejecutable de la etapa de construcción anterior a la etapa de ejecución
COPY --from=build /app/target/*.jar app.jar

# Comando para ejecutar la aplicación cuando se inicia el contenedor
# Usa un argumento para asegurar que no hay problemas de memoria al iniciar
ENTRYPOINT ["java", "-jar", "app.jar"]