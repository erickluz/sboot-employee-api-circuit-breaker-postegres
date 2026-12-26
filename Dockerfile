FROM maven:3.9.16-amazoncorretto-21 AS build
WORKDIR /api-docker
COPY pom.xml .
COPY src ./src
RUN mvn -B -ntp -DskipTests package

FROM amazoncorretto:21-alpine
ENV PORT=8082 TZ=America/Sao_Paulo
WORKDIR /usr/src/app
COPY --from=build /api-docker/target/*.war /usr/src/app/ms-employee-api.war

EXPOSE ${PORT}
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-jar", "/usr/src/app/ms-employee-api.war"]
