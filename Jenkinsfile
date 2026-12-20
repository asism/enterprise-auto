
pipeline {
    agent {
        kubernetes {
            yaml '''
apiVersion: v1
kind: Pod
spec:
  serviceAccountName: jenkins-ci-cd
  containers:
    - name: maven
          image: maven:3.9.9-eclipse-temurin-17
          command: ["cat"]
          tty: true

          resources:
            requests:
              cpu: "500m"
              memory: "1Gi"
              ephemeral-storage: "2Gi"
            limits:
              cpu: "2"
              memory: "3Gi"
              ephemeral-storage: "6Gi"
    - name: gcloud
      image: gcr.io/google.com/cloudsdktool/google-cloud-cli:stable
      command: ["cat"]
      tty: true
'''
        }
    }

    environment {
        PROJECT_ID = 'auto-framework-project'
        REGION = 'asia-south1'
        CLUSTER_NAME = 'qa-gke-cluster'
        IMAGE_REPO = 'asia-south1-docker.pkg.dev/auto-framework-project/qa-automation'
        APP_NAME = 'enterprise-auto'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Verify GCP Authentication') {
            steps {
                container('gcloud') {
                    sh '''
                        gcloud auth list
                        gcloud config set project $PROJECT_ID
                        gcloud auth print-access-token > /dev/null
                        echo "GCP authentication successful"
                    '''
                }
            }
        }

        stage('Maven Build') {
            steps {
                container('maven') {
                    sh 'mvn clean compile'
                }
            }
        }

        stage('Unit and API Tests') {
            steps {
                container('maven') {
                    sh 'mvn test'
                }
            }
        }

        stage('Build and Push Docker Image') {
            steps {
                container('gcloud') {
                    sh '''
                        gcloud builds submit \
                          --tag $IMAGE_REPO/$APP_NAME:$BUILD_NUMBER \
                          .
                    '''
                }
            }
        }

        stage('Deploy to GKE') {
            steps {
                container('gcloud') {
                    sh '''
                        gcloud components install kubectl --quiet

                        gcloud container clusters get-credentials \
                          $CLUSTER_NAME \
                          --region $REGION \
                          --project $PROJECT_ID

                        kubectl apply -f k8s/deployment.yaml
                        kubectl apply -f k8s/service.yaml

                        kubectl set image deployment/$APP_NAME \
                          $APP_NAME=$IMAGE_REPO/$APP_NAME:$BUILD_NUMBER \
                          -n default

                        kubectl rollout status deployment/$APP_NAME \
                          -n default --timeout=180s
                    '''
                }
            }
        }

        stage('Deployment Verification') {
            steps {
                container('gcloud') {
                    sh '''
                        kubectl get pods -l app=$APP_NAME
                        kubectl get service $APP_NAME-service
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'CI/CD pipeline completed successfully!'
        }
        failure {
            echo 'CI/CD pipeline failed. Check Jenkins console logs.'
        }
        always {
            echo 'Pipeline execution completed.'
        }
    }
}
