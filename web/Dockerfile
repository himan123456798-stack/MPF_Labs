FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY core core
COPY persistence persistence
COPY web web
RUN mvn -B -ntp clean package -pl web -am -DskipTests \
    && set -- web/target/*.jar \
    && test "$#" -eq 1 \
    && test -f "$1" \
    && cp "$1" /app/app.jar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
