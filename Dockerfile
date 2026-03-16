FROM eclipse-temurin:21

WORKDIR /build

COPY build/libs/CurrencyRatesVirtual1-0.0.1-SNAPSHOT.jar /build/app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]