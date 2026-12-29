FROM jenkins/jenkins:lts-jdk17

USER root

# Copia Docker CLI oficial (compatível com o socket do host)
COPY --from=docker:27-cli /usr/local/bin/docker /usr/local/bin/docker

# Consolida métricas dos relatórios JUnit XML
RUN apt-get update \
    && apt-get install -y --no-install-recommends python3 \
    && rm -rf /var/lib/apt/lists/*

# Plugins pré-instalado
RUN jenkins-plugin-cli --plugins \
    workflow-aggregator \
    git \
    junit \
    slack \
    timestamper
