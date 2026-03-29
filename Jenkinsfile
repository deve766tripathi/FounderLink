pipeline {
    agent any

    environment {
        ACR_LOGIN_SERVER = 'founderlinkacr12345-grdecehge7hzb8g9.azurecr.io'
        ACR_CREDENTIALS = 'acr-creds'
        IMAGE_TAG = "${BUILD_NUMBER}"
        SERVICES = 'auth-service startup-service user-service investment-service team-service messaging-service notification-service api-gateway config-server eureka-server'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build Jars') {
            steps {
                sh '''
                    set -e
                    for service in $SERVICES; do
                      echo "Building $service"
                      cd "$WORKSPACE/$service"
                      chmod +x mvnw
                      ./mvnw clean package -DskipTests
                    done
                '''
            }
        }

        stage('Docker Login') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: env.ACR_CREDENTIALS,
                    usernameVariable: 'ACR_USER',
                    passwordVariable: 'ACR_PASS'
                )]) {
                    sh '''
                        set -e
                        echo "$ACR_PASS" | docker login "$ACR_LOGIN_SERVER" -u "$ACR_USER" --password-stdin
                    '''
                }
            }
        }

        stage('Build Images') {
            steps {
                sh '''
                    set -e
                    for service in $SERVICES; do
                      echo "Building Docker image for $service"
                      docker build -t "$ACR_LOGIN_SERVER/$service:$IMAGE_TAG" "$WORKSPACE/$service"
                      docker tag "$ACR_LOGIN_SERVER/$service:$IMAGE_TAG" "$ACR_LOGIN_SERVER/$service:latest"
                    done
                '''
            }
        }

        stage('Push Images') {
            steps {
                sh '''
                    set -e
                    for service in $SERVICES; do
                      echo "Pushing Docker image for $service"
                      docker push "$ACR_LOGIN_SERVER/$service:$IMAGE_TAG"
                      docker push "$ACR_LOGIN_SERVER/$service:latest"
                    done
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout "$ACR_LOGIN_SERVER" || true'
        }
        success {
            echo 'Build and push to ACR completed successfully.'
        }
        failure {
            echo 'Pipeline failed. Check the failed stage logs.'
        }
    }
}
