// Autor: Michel Lavanere Sampaio (@devlavanere)
// Pipeline CI/CD - ZG-Hero K4-T5 (Jenkins): Testes unitários automatizados dos 5 microsserviços Linketinder

pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '15'))
    }

    parameters {
        choice(
            name: 'MICROSERVICO',
            choices: [
                'TODOS',
                'ms-cadastro',
                'ms-competencias',
                'ms-vagas',
                'ms-curtidas',
                'ms-email'
            ],
            description: 'Selecione um microsserviço específico (Cenário 1) ou TODOS para rodar a suíte completa.'
        )
        booleanParam(
            name: 'ENVIAR_SLACK',
            defaultValue: true,
            description: 'Enviar o relatório automático de cada microsserviço para o canal #testes_unitarios no Slack.'
        )
    }

    environment {
        CI_NETWORK    = "linketinder-ci-${env.BUILD_NUMBER}"
        PG_CONTAINER  = "linketinder-ci-pg-${env.BUILD_NUMBER}"
        GRADLE_CACHE  = 'linketinder-gradle-cache'
        SLACK_CHANNEL = 'C0D0PN4RE2X'
        DB_NAME       = 'linketinder_micronaut'
        DB_USER       = 'postgres'
        DB_PASSWORD   = 'linketinder_pass'
    }

    stages {
        stage('Preparar Ambiente de Testes (PostgreSQL)') {
            steps {
                sh '''
                    set -e
                    rm -rf test-results
                    mkdir -p test-results

                    docker network create "${CI_NETWORK}"
                    docker run -d --name "${PG_CONTAINER}" \
                        --network "${CI_NETWORK}" \
                        -e POSTGRES_DB="${DB_NAME}" \
                        -e POSTGRES_USER="${DB_USER}" \
                        -e POSTGRES_PASSWORD="${DB_PASSWORD}" \
                        postgres:16-alpine

                    echo "Aguardando PostgreSQL de testes ficar pronto..."
                    for i in $(seq 1 30); do
                        if docker exec -e PGPASSWORD="${DB_PASSWORD}" "${PG_CONTAINER}" psql -h 127.0.0.1 -U "${DB_USER}" -d "${DB_NAME}" -c "SELECT 1" >/dev/null 2>&1; then
                            break
                        fi
                        sleep 1
                    done
                    docker exec -e PGPASSWORD="${DB_PASSWORD}" "${PG_CONTAINER}" psql -h 127.0.0.1 -U "${DB_USER}" -d "${DB_NAME}" -c "SELECT 1" >/dev/null || {
                        docker logs "${PG_CONTAINER}" || true
                        exit 1
                    }

                    if [ -f database/init.sql ]; then
                        docker cp database/init.sql "${PG_CONTAINER}:/tmp/init.sql"
                        docker exec -e PGPASSWORD="${DB_PASSWORD}" "${PG_CONTAINER}" psql -h 127.0.0.1 -U "${DB_USER}" -d "${DB_NAME}" -v ON_ERROR_STOP=1 -f /tmp/init.sql >/dev/null
                        echo "Schema inicial aplicado a partir de database/init.sql."
                    fi
                '''
            }
        }

        stage('Executar Testes Unitários nos Containers Docker') {
            steps {
                script {
                    def todosOsMs = [
                        'ms-cadastro',
                        'ms-competencias',
                        'ms-vagas',
                        'ms-curtidas',
                        'ms-email'
                    ]
                    def selecionados = (params.MICROSERVICO == 'TODOS') ? todosOsMs : [params.MICROSERVICO]
                    def algumFalhou = false

                    for (String ms : selecionados) {
                        echo "======================================================"
                        echo "Iniciando testes unitários para: ${ms}"
                        echo "======================================================"

                        def dataHora = sh(
                            script: "TZ='America/Fortaleza' date '+%d/%m/%Y %H:%M:%S'",
                            returnStdout: true
                        ).trim()

                        def inicioMs = System.currentTimeMillis()
                        def exitCode = 0

                        withEnv([
                            "MS_NAME=${ms}",
                            "TEST_CONTAINER=linketinder-test-${ms}-${env.BUILD_NUMBER}"
                        ]) {
                            // 1. Constrói a imagem do estágio builder do Dockerfile do MS
                            sh '''
                                set -e
                                docker build --target builder -t "linketinder/${MS_NAME}:test" "./${MS_NAME}"
                            '''

                            // 2. Executa os testes unitários dentro do container Docker do MS
                            exitCode = sh(
                                returnStatus: true,
                                script: '''
                                    set +e
                                    docker rm -f "${TEST_CONTAINER}" >/dev/null 2>&1 || true

                                    docker run --name "${TEST_CONTAINER}" \
                                        --network "${CI_NETWORK}" \
                                        -v "${GRADLE_CACHE}:/home/gradle/.gradle" \
                                        -e DB_URL="jdbc:postgresql://${PG_CONTAINER}:5432/${DB_NAME}" \
                                        -e DB_USER="${DB_USER}" \
                                        -e DB_PASSWORD="${DB_PASSWORD}" \
                                        -e KAFKA_ENABLED="false" \
                                        "linketinder/${MS_NAME}:test" \
                                        gradle test --rerun-tasks --no-daemon --console=plain
                                    TEST_EXIT=$?

                                    mkdir -p "test-results/${MS_NAME}"
                                    docker cp "${TEST_CONTAINER}:/app/build/test-results/test/." "test-results/${MS_NAME}/" 2>/dev/null || true
                                    docker rm -f "${TEST_CONTAINER}" >/dev/null 2>&1 || true

                                    exit ${TEST_EXIT}
                                '''
                            )
                        }

                        def duracaoTotalSeg = String.format('%.2f', (System.currentTimeMillis() - inicioMs) / 1000.0)

                        // 3. Coleta métricas diretamente dos XMLs JUnit gerados pelo Spock
                        def metricasRaw = sh(
                            returnStdout: true,
                            script: """
python3 - << 'PYEOF'
import glob, xml.etree.ElementTree as ET

files = glob.glob('test-results/${ms}/TEST-*.xml')
total = failures = errors = skipped = 0
xml_time = 0.0

for f in files:
    try:
        root = ET.parse(f).getroot()
        total += int(root.attrib.get('tests', 0))
        failures += int(root.attrib.get('failures', 0))
        errors += int(root.attrib.get('errors', 0))
        skipped += int(root.attrib.get('skipped', 0))
        xml_time += float(root.attrib.get('time', 0.0))
    except Exception:
        pass

print(f"{total}|{failures + errors}|{skipped}|{xml_time:.2f}")
PYEOF
                            """
                        ).trim()

                        def partes = metricasRaw.split('\\|')
                        def totalTestes = partes[0].toInteger()
                        def totalFalhas = partes[1].toInteger()
                        def totalPulados = partes[2].toInteger()
                        def tempoTestesSeg = partes[3]
                        def passou = (exitCode == 0 && totalFalhas == 0 && totalTestes > 0)

                        if (!passou) {
                            algumFalhou = true
                        }

                        def statusLabel = passou ? 'SUCESSO' : 'FALHA'
                        def slackColor  = passou ? 'good' : 'danger'
                        def emoji       = passou ? ':white_check_mark:' : ':x:'

                        def resumo = """${emoji} *Relatório de Testes Unitários — Linketinder*
*Microsserviço:* `${ms}`
*Status:* ${statusLabel}
*Data/Hora:* ${dataHora} (BRT)
*Tempo de Execução:* ${duracaoTotalSeg}s (suíte Spock: ${tempoTestesSeg}s)
*Número de Testes:* ${totalTestes} (ignorados: ${totalPulados})
*Número de Falhas:* ${totalFalhas}
*Build Jenkins:* #${env.BUILD_NUMBER} — ${env.BUILD_URL}"""

                        echo resumo

                        // 4. Envia o relatório para o canal #testes_unitarios via Slack Notification Plugin
                        if (params.ENVIAR_SLACK) {
                            slackSend(
                                channel: env.SLACK_CHANNEL,
                                color: slackColor,
                                message: resumo
                            )
                        }
                    }

                    // 5. Publica os relatórios JUnit consolidados no painel do Jenkins
                    junit allowEmptyResults: true, testResults: 'test-results/**/TEST-*.xml'

                    if (algumFalhou) {
                        error('Um ou mais microsserviços apresentaram falhas nos testes unitários. Verifique os relatórios JUnit e o canal #testes_unitarios.')
                    }
                }
            }
        }
    }

    post {
        always {
            sh '''
                docker rm -f "${PG_CONTAINER}" >/dev/null 2>&1 || true
                docker network rm "${CI_NETWORK}" >/dev/null 2>&1 || true
            '''
        }
    }
}
