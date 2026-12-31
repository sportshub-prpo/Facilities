FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build

COPY pom.xml .
COPY facilities-api/pom.xml facilities-api/
COPY facilities-services/pom.xml facilities-services/
COPY facilities-persistence/pom.xml facilities-persistence/

COPY facilities-api/src facilities-api/src
COPY facilities-services/src facilities-services/src
COPY facilities-persistence/src facilities-persistence/src


RUN mvn -B package -DskipTests


FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /build/facilities-api/target/quarkus-app/lib/ lib/
COPY --from=build /build/facilities-api/target/quarkus-app/*.jar ./
COPY --from=build /build/facilities-api/target/quarkus-app/app/ app/
COPY --from=build /build/facilities-api/target/quarkus-app/quarkus/ quarkus/

USER 1000

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]