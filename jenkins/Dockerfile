FROM jenkins/jenkins:lts-jdk17

USER root

# Copia apenas o Docker CLI oficial (leve e compatível com o socket do host)
COPY --from=docker:27-cli /usr/local/bin/docker /usr/local/bin/docker

# Python 3 mínimo para consolidar métricas dos relatórios JUnit XML
RUN apt-get update \
    && apt-get install -y --no-install-recommends python3 \
    && rm -rf /var/lib/apt/lists/*

# Pré-instala os plugins necessários para a K4-T5
RUN jenkins-plugin-cli --plugins \
    workflow-aggregator \
    git \
    junit \
    slack \
    timestamper
