
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests


FROM tomcat:9.0-jdk17-temurin


RUN rm -rf /usr/local/tomcat/webapps/*


COPY src/main/webapp/WEB-INF/lib/postgresql-42.7.4.jar /usr/local/tomcat/lib/

COPY --from=build /app/target/ROOT.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080


CMD ["sh", "-c", "printf '\\nDB_URL=%s\\nDB_USER=%s\\nDB_PASS=%s\\n' \"$DB_URL\" \"$DB_USER\" \"$DB_PASS\" >> /usr/local/tomcat/conf/catalina.properties && exec catalina.sh run"]
