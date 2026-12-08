pipeline {

    agent any

    stages {

        stage('Initialize') {
            steps {
                script {
                    // Générer l'UUID une seule fois et le stocker
                    env.BUILDVERSION = UUID.randomUUID().toString()
                    env.DOCKER_IMAGE_TAG = "registry.gitlab.com/moisekoye/hackaton:${env.BUILDVERSION}"
                }
            }
        }

        stage('Build image and deploy UAT') {

            environment {
                def BUILDVERSION = "${env.BUILDVERSION}"
                def DOCKER_IMAGE_TAG = "${env.DOCKER_IMAGE_TAG}"
            }

            when {
                branch 'dev'
            }

            steps {
               script {
                          withCredentials([usernamePassword(credentialsId: 'gitlab-credentials', usernameVariable: 'GITLAB_USERNAME', passwordVariable: 'GITLAB_TOKEN')]) {
                          sh '''
                            git clone https://${GITLAB_USERNAME}:${GITLAB_TOKEN}@gitlab.com/moisekoye/hackaton
                            cd hackaton
                            mvn -ntp package -Pprod -DskipTests -nsu com.google.cloud.tools:jib-maven-plugin:3.4.4:build -Djib.to.image=${DOCKER_IMAGE_TAG}-dev -Djib.to.auth.username=${GITLAB_USERNAME} -Djib.to.auth.password=${GITLAB_TOKEN}

                            git checkout -f helm-dev
                            sed -i "/image.tag/{n;s/.*/                  value: ${BUILDVERSION}-dev/}" helm/inondalert/templates/backend.yaml
                            git add helm/inondalert/templates/backend.yaml
                            git commit -m "Updating docker image for:
                            Branch  : $CI_COMMIT_BRANCH
                            Author  : $CI_COMMIT_AUTHOR
                            Time    : $CI_COMMIT_TIMESTAMP
                            Message : $CI_COMMIT_MESSAGE
                            Change  : https://gitlab.com/moisekoye/hackaton/-/commit/${BUILDVERSION}"
                            git push https://${GITLAB_USERNAME}:${GITLAB_TOKEN}@gitlab.com/moisekoye/hackaton.git
                           '''
                          }
                }
            }
        }

    }

    post {
        always {
            // Clean up workspace
            sh'''
                docker system prune -a -f
                rm -rf hackaton
            '''
            cleanWs()
        }
         success {

                  echo 'Pipeline completed successfully!'
              }
         failure {

              echo 'Pipeline failed!'
          }
    }
}