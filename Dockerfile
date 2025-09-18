FROM eclipse-temurin:24-jre
WORKDIR /app
COPY target/pdf-checker.jar .
WORKDIR /checks
CMD java -jar /app/pdf-checker.jar /checks