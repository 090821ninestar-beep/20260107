# Build Stage
FROM gradle:8.5.0-jdk17 AS build
WORKDIR /home/gradle/src
COPY --chown=gradle:gradle . .
RUN gradle build --no-daemon -x test

# Run Stage
FROM amazoncorretto:17-alpine
WORKDIR /app
# Install AWS CLI and jq for secret injection
RUN apk add --no-cache aws-cli jq

COPY --from=build /home/gradle/src/build/libs/*.jar app.jar
COPY entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh

EXPOSE 3000

ENTRYPOINT ["/app/entrypoint.sh", "java", "-Dspring.sql.init.mode=always", "-Dspring.sql.init.data-locations=classpath:sample_data.sql", "-Dspring.jpa.defer-datasource-initialization=true", "-jar", "app.jar"]