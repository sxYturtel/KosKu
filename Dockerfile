# Tahap 1: build file WAR pakai Maven + JDK 21
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests clean package

# Tahap 2: jalankan WAR di Apache Tomcat 10.1 (Jakarta Servlet 6)
FROM tomcat:10.1-jdk21-temurin

# Hapus aplikasi bawaan Tomcat lalu pasang KosKu di root path ("/")
RUN rm -rf /usr/local/tomcat/webapps/* && mkdir -p /data
COPY --from=builder /app/target/KosKu.war /usr/local/tomcat/webapps/ROOT.war

# Folder sementara untuk file export laporan .txt
# Set DB_URL, DB_USER, DB_PASS di dashboard hosting (Render/Railway/VPS) ke MySQL Cloud
ENV KOSKU_DATA_DIR=/data
ENV TZ=Asia/Jakarta
ENV CATALINA_OPTS="-Duser.timezone=Asia/Jakarta"

EXPOSE 8080

# Otomatis mengikuti env PORT dari platform cloud (Render, Railway, Fly.io, dll.)
CMD ["sh", "-c", "sed -i -E \"s/Connector port=\\\"[0-9]+\\\"/Connector port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
