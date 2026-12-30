# 1. Compila o projeto.
FROM eclipse-temurin:25-jdk AS compilacao
WORKDIR /projeto
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/
RUN sh ./mvnw -B -ntp -DskipTests package

# 2. Imagem final: só o Java e o programa, sem código-fonte nem ferramentas.
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=compilacao /projeto/target/barberplan-*.jar app.jar
# Usuário sem privilégios de administrador.
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=60", "-jar", "app.jar"]
