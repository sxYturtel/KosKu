# Tahap 1: build file WAR pakai Maven + JDK 21
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests clean package

# Tahap 2: jalankan WAR di Apache Tomcat 10.1 (Jakarta Servlet 6)
FROM tomcat:10.1-jdk21-temurin

# Hapus aplikasi bawaan Tomcat lalu ekstrak KosKu langsung ke ROOT ("/")
RUN rm -rf /usr/local/tomcat/webapps/* \
    && mkdir -p /usr/local/tomcat/webapps/ROOT /data
COPY --from=builder /app/target/KosKu.war /tmp/ROOT.war
RUN cd /usr/local/tomcat/webapps/ROOT && jar -xf /tmp/ROOT.war && rm -f /tmp/ROOT.war

# Izinkan user non-root (UID 1000, syarat keamanan Hugging Face Spaces) menulis log, work JSP, conf, & /data
RUN chmod -R a+rwX /usr/local/tomcat /data

# Default port 7860 untuk Hugging Face Spaces (tetap otomatis mengikuti env PORT di platform lain)
ENV PORT=7860
ENV KOSKU_DATA_DIR=/data
ENV TZ=Asia/Jakarta
ENV CATALINA_OPTS="-Duser.timezone=Asia/Jakarta -Xms256m -Xmx1024m"

USER 1000
EXPOSE 7860

CMD ["sh", "-c", "sed -i -E \"s/Connector port=\\\"[0-9]+\\\"/Connector port=\\\"${PORT:-7860}\\\"/\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
