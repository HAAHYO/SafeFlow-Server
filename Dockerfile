# 저장소만으로 빌드한다 (Render 는 저장소를 받아 이 파일로 빌드하고, CD 도 같은 파일로 이미지를 만든다).
# 테스트는 CI 의 ./gradlew check 가 맡고, 여기서는 jar 만 만든다.
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /src
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon -q > /dev/null
COPY src/main src/main
RUN ./gradlew bootJar --no-daemon --console=plain
# CDS 아카이브는 펼친 jar(app.jar + lib/)에서만 만들 수 있다
RUN java -Djarmode=tools -jar build/libs/app.jar extract --destination /extracted

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /extracted/ ./
# 0.1 CPU 에서 기동이 수 분 걸려 콜드 스타트를 줄이려고 CDS 아카이브를 미리 만든다(실행과 같은 JRE·옵션·클래스패스여야 쓰인다).
# 빌드 중에는 DB 가 없으므로 이 학습 실행에서만 DB 에 닿는 초기화를 끄고, 컨텍스트가 뜨면 바로 종료한다(spring.context.exit).
# 힙은 런타임(512 MB 의 60%)과 같게 고정한다. 빌드 호스트 메모리를 따르면 큰 호스트에서 compressed oops 가 꺼진 아카이브가 만들어져 런타임이 조용히 버린다.
# JWT 키는 학습 실행용 임의 값이며 명령행 인자라 이미지에 남지 않는다
RUN java -XX:ArchiveClassesAtExit=/app/app.jsa -Xmx307m -XX:+UseSerialGC -Dspring.context.exit=onRefresh -jar /app/app.jar \
      --spring.profiles.active=prod \
      --spring.flyway.enabled=false \
      --spring.jpa.hibernate.ddl-auto=none \
      --spring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
      --spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect \
      --fds.jwt.secret="$(head -c 32 /dev/urandom | base64)" \
      --logging.level.root=warn \
    && test -s /app/app.jsa
USER app
EXPOSE 8080
# Render free 인스턴스(512 MB, 0.1 CPU)에 맞춘다: 힙을 컨테이너 메모리의 60% 로, GC 스레드를 하나로.
# 아카이브가 맞지 않으면 JVM 은 기본 로그 설정에선 아무 표시 없이 CDS 없이 뜬다(CD 스모크는 -Xshare:on 으로 이를 실패로 잡는다)
ENTRYPOINT ["java", "-XX:SharedArchiveFile=/app/app.jsa", "-XX:MaxRAMPercentage=60", "-XX:+UseSerialGC", "-jar", "/app/app.jar"]
