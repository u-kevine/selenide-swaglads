FROM maven:3.9.9-eclipse-temurin-17

WORKDIR /app

COPY pom.xml .
RUN mvn -B org.apache.maven.plugins:maven-dependency-plugin:3.8.1:go-offline \
 && mvn -B org.apache.maven.plugins:maven-dependency-plugin:3.8.1:get \
      -Dartifact=org.aspectj:aspectjweaver:1.9.22.1

COPY src ./src

RUN mvn -B test-compile

ENV HEADLESS=true

ENTRYPOINT ["mvn", "-B"]
CMD ["test"]