FROM eclipse-temurin:25-jre

ARG JAR_FILE
ARG APP_PORT

WORKDIR /app
COPY ${JAR_FILE} app.jar

# 小内存默认值；compose 会按服务通过 JAVA_OPTS 覆盖
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms192m -Xmx288m -XX:MaxMetaspaceSize=160m -XX:MetaspaceSize=96m -XX:ReservedCodeCacheSize=48m -XX:MaxDirectMemorySize=64m -Xss512k -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -XX:+UseCompactObjectHeaders -XX:+ExitOnOutOfMemoryError"
EXPOSE ${APP_PORT}

CMD java ${JAVA_OPTS} -Djava.security.egd=file:/dev/./urandom -jar app.jar
