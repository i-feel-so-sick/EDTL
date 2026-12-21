# syntax=docker/dockerfile:1

FROM eclipse-temurin:21-jdk-noble AS kernel
WORKDIR /src/xtext
COPY xtext/ ./
RUN chmod +x gradlew \
    && ./gradlew --no-daemon --console=plain :su.nsk.iae.edtl.tests:test :su.nsk.iae.edtl.ide:shadowJar \
    && mkdir -p /out \
    && cp su.nsk.iae.edtl.ide/build/libs/edtl-language-server.jar /out/

FROM eclipse-temurin:21-jre-jammy AS java-runtime

FROM node:24-bookworm AS web
ENV JAVA_HOME=/opt/java/openjdk
ENV PATH=/opt/java/openjdk/bin:$PATH
COPY --from=java-runtime /opt/java/openjdk /opt/java/openjdk

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        build-essential python3 pkg-config libx11-dev libxkbfile-dev libsecret-1-dev \
        libfontconfig1 libfreetype6 git ca-certificates \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app/web-ide/browser-app
COPY web-ide/browser-app/package.json ./
RUN npm install --no-audit --no-fund \
    && npm run build

WORKDIR /app/plugins/edtl-language
COPY web-ide/edtl-extension/ ./
RUN npm test \
    && npm install --omit=dev --no-audit --no-fund
COPY --from=kernel /out/edtl-language-server.jar ./server/edtl-language-server.jar

RUN mkdir -p /workspace \
    && chown -R node:node /app /workspace
USER node
ENV HOME=/home/node
ENV THEIA_DEFAULT_PLUGINS=local-dir:/app/plugins
EXPOSE 3000
VOLUME ["/workspace"]
WORKDIR /app/web-ide/browser-app
ENTRYPOINT ["npm", "start", "--", "/workspace", "--hostname", "0.0.0.0", "--port", "3000"]
