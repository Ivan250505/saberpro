FROM eclipse-temurin:21-jdk
COPY "sgsESP-1" "app.jar"
EXPOSE 8103
ENTRYPOINT ["sh","-c","java -jar app.jar --server.port=$PORT"]
