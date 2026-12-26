pipeline {
    agent any

    tools {
        maven 'Maven3'
        jdk 'JDK11'
    }

    environment {
        DOCKER_IMAGE = "k69814749/teedy:${env.BUILD_NUMBER}"
        K8S_DEPLOYMENT = "teedy"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Maven Build') {
            steps {
                sh 'mvn -B -ntp clean install -DskipTests'
            }
        }

        stage('PMD Code Check') {
            steps {
                sh 'mvn -B -ntp pmd:pmd'
            }
        }

        stage('Run Tests') {
            steps {
                sh 'mvn -B -ntp test'
            }
        }

        stage('Generate Test Report') {
            steps {
                sh 'mvn -B -ntp surefire-report:report -DskipTests'
            }
        }

        stage('Generate JavaDoc') {
            steps {
                sh 'mvn -B -ntp javadoc:jar -DskipTests'
            }
        }

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts artifacts: '**/target/*.jar, **/target/*.war, **/target/reports/**/*.html, **/target/site/**/*', allowEmptyArchive: true, fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t $DOCKER_IMAGE .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials', usernameVariable: 'DOCKERHUB_USER', passwordVariable: 'DOCKERHUB_TOKEN')]) {
                    sh '''
                        echo "$DOCKERHUB_TOKEN" | docker login -u "$DOCKERHUB_USER" --password-stdin
                        docker push $DOCKER_IMAGE
                    '''
                }
            }
        }

        stage('Docker Run') {
            steps {
                sh '''
                    docker rm -f teedy || true
                    docker run -d --name teedy -p 8888:8080 $DOCKER_IMAGE
                '''
            }
        }

        stage('Kubernetes Deploy') {
            when {
                expression { fileExists('k8s/teedy-deployment.yaml') }
            }
            steps {
                sh '''
                    kubectl apply -f k8s/teedy-deployment.yaml
                    kubectl apply -f k8s/teedy-service.yaml
                    kubectl rollout status deployment/$K8S_DEPLOYMENT --timeout=180s
                    kubectl get pods,svc
                '''
            }
        }
    }

    post {
        always {
            junit '**/target/surefire-reports/*.xml', allowEmptyResults: true
        }
        success {
            publishHTML(target: [
                allowMissing: true,
                alwaysLinkToLastBuild: true,
                keepAll: true,
                reportDir: 'docs-web/target/reports',
                reportFiles: 'surefire.html',
                reportName: 'Surefire Test Report'
            ])
        }
    }
}
