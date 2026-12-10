pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 45, unit: 'MINUTES')
    }

    // NOTE: ARTIFACT_URL must NOT be declared in an environment {} block: values from that block
    // cannot be overwritten later with env.ARTIFACT_URL = ..., so Deploy would always receive ''.
    // It is taken from the Jenkins item environment (Detail Website Delcom) or computed in Publish.

    stages {
        stage('1. Checkout') {
            steps {
                checkout scm
            }
        }

        stage('2. Build & Test') {
            steps {
                sh '''
                    set -eu
                    chmod +x mvnw
                    MAVEN_REPO="${WORKSPACE:-$PWD}/.m2/repository"
                    mkdir -p "$MAVEN_REPO"
                    ./mvnw -B -Dmaven.repo.local="$MAVEN_REPO" clean verify -Pproduction
                '''
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                    archiveArtifacts allowEmptyArchive: true, artifacts: 'target/site/jacoco/**'
                }
            }
        }

        stage('3. Trivy') {
            steps {
                sh '''
                    set -eu

                    # Install Trivy into the job workspace; no root/sudo permission is required.
                    TRIVY_DIR="$WORKSPACE/.tools/trivy"
                    TRIVY_CACHE="$WORKSPACE/.cache/trivy"
                    INSTALL_SCRIPT="$WORKSPACE/.tools/install-trivy.sh"

                    mkdir -p "$TRIVY_DIR" "$TRIVY_CACHE"
                    curl --fail --silent --show-error --location \\
                      https://raw.githubusercontent.com/aquasecurity/trivy/main/contrib/install.sh \\
                      --output "$INSTALL_SCRIPT"
                    sh "$INSTALL_SCRIPT" -b "$TRIVY_DIR"

                    "$TRIVY_DIR/trivy" --version

                    "$TRIVY_DIR/trivy" fs \\
                      --cache-dir "$TRIVY_CACHE" \\
                      --scanners vuln \\
                      --severity HIGH,CRITICAL \\
                      --exit-code 1 \\
                      --skip-dirs client/node_modules \\
                      --skip-dirs node_modules \\
                      --skip-dirs target .
                '''
            }
        }

        stage('4. SonarQube Analysis') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh 'sonar-scanner -Dproject.settings=sonar-project.properties'
                }
            }
        }

        stage('5. Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('6. Package') {
            steps {
                sh '''
                    rm -f app.jar latest-app.zip
                    cp target/ifs25059-proyek-pbo2026-springboot-competia-1.0.0.jar app.jar
                    # "jar" ships with the JDK, so the agent does not need the zip utility.
                    jar --create --no-manifest --file latest-app.zip app.jar
                '''
            }
        }

        stage('7. Publish') {
            steps {
                archiveArtifacts artifacts: 'latest-app.zip,app.jar', fingerprint: true
                script {
                    if (!env.ARTIFACT_URL?.trim()) {
                        env.ARTIFACT_URL = "${env.BUILD_URL}artifact/latest-app.zip"
                    }
                }
                echo "Artifact published: ${env.ARTIFACT_URL}"
            }
        }

        stage('8. Deploy') {
            steps {
                sh '''
                    set -eu
                    : "${URL_REDEPLOY:?Isi URL_REDEPLOY pada environment Jenkins dari Detail Website Delcom}"
                    : "${URL_PROGRESS:?Isi URL_PROGRESS pada environment Jenkins dari Detail Website Delcom}"
                    : "${DEPLOY_TOKEN:?Isi DEPLOY_TOKEN pada environment Jenkins dari Detail Website Delcom}"
                    : "${WEBSITE_ID:?Isi WEBSITE_ID pada environment Jenkins dari Detail Website Delcom}"
                    : "${ARTIFACT_URL:?Artifact URL belum dibuat}"

                    curl --fail --silent --show-error \\
                      --request POST "$URL_REDEPLOY" \\
                      --header "Authorization: Bearer $DEPLOY_TOKEN" \\
                      --header 'Content-Type: application/json' \\
                      --data "{\"websiteId\":\"$WEBSITE_ID\",\"artifactUrl\":\"$ARTIFACT_URL\"}"

                    attempt=0
                    while [ "$attempt" -lt 30 ]; do
                      progress=$(curl --fail --silent --show-error \\
                        --header "Authorization: Bearer $DEPLOY_TOKEN" "$URL_PROGRESS")
                      echo "$progress"
                      printf '%s' "$progress" | grep -Eiq '"(status|state)"[[:space:]]*:[[:space:]]*"(SUCCESS|COMPLETED|DONE)"' && exit 0
                      printf '%s' "$progress" | grep -Eiq '"(status|state)"[[:space:]]*:[[:space:]]*"(FAILED|ERROR)"' && exit 1
                      attempt=$((attempt + 1))
                      sleep 10
                    done
                    echo 'Deploy belum menyelesaikan status dalam batas polling.' >&2
                    exit 1
                '''
            }
        }
    }
}