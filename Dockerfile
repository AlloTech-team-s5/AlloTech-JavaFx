# =====================================================================
#  AlloTech - Dockerfile (Livrable conteneur Docker)
#  Compile le projet Maven avec Temurin JDK 25 et prepare l'execution JavaFX
# =====================================================================
FROM eclipse-temurin:25-jdk AS builder

RUN apt-get update && apt-get install -y --no-install-recommends \
    maven \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true

COPY src ./src
COPY database ./database
COPY config.example.properties .

RUN mvn -B compile test-compile

FROM eclipse-temurin:25-jdk

RUN apt-get update && apt-get install -y --no-install-recommends \
    maven \
    libgtk-3-0 \
    libgl1 \
    libxrender1 \
    libxtst6 \
    libxi6 \
    libxxf86vm1 \
    fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=builder /root/.m2 /root/.m2
COPY --from=builder /app /app

RUN mkdir -p /app/uploads

ENV DISPLAY=:0
CMD ["mvn", "javafx:run"]
