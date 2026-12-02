# Этап 1. Сборка WAR
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY . .

RUN mvn -B clean package -DskipTests


# Этап 2. Запуск Tomcat
FROM tomcat:10.1-jdk21-temurin-noble

ENV PORT=10000

RUN sed -i 's/port="8080"/port="10000"/' \
    "$CATALINA_HOME/conf/server.xml"

COPY --from=build /app/target/*.war \
    $CATALINA_HOME/webapps/ROOT.war

EXPOSE 10000

CMD ["catalina.sh", "run"]
