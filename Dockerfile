
# Etapa 1: Construção da aplicação
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Etapa 2: Execução da aplicação
FROM eclipse-temurin:21-jre

WORKDIR /app

# Cria um usuário sem privilégios administrativos
RUN groupadd --system app && \
    useradd --system --gid app --home-dir /app app

COPY --from=build --chown=app:app /app/target/*.jar app.jar

# Executa a aplicação como usuário não-root
USER app

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
