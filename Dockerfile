FROM maven:3.9.9-eclipse-temurin-17

WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline dependency:get \
      -Dartifact=org.aspectj:aspectjweaver:1.9.22.1 || true

COPY src ./src

ENV HEADLESS=true

ENTRYPOINT ["mvn", "-B"]
CMD ["test"]