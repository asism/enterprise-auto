FROM mcr.microsoft.com/playwright/java:v1.50.0-noble
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
COPY testng.xml .
RUN mvn -B -q -DskipTests test
CMD ["mvn", "-B", "clean", "test"]
