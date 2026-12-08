pipeline {

    agent any

    stages {

        stage('Initialize') {
            steps {
                script {
                    // Générer l'UUID une seule fois et le stocker
                    env.BUILDVERSION = UUID.randomUUID().toString()
                    env.DOCKER_IMAGE_TAG = "ghcr.io/futurafric-ia/pointeuse-osep:${env.BUILDVERSION}"
                }
            }
        }

        stage('Build image and deploy UAT') {

            when {
                branch 'dev'
            }

            steps {
                withCredentials([usernamePassword(credentialsId: 'github-credentials', usernameVariable: 'GH_USERNAME', passwordVariable: 'GH_TOKEN')]) {
                    sh '''
                        git clone -b dev https://${GH_USERNAME}:${GH_TOKEN}@github.com/futurafric-ia/pointeuse-osep.git
                        cd pointeuse-osep

                        # Infos du commit source
                        COMMIT_SHA=$(git rev-parse HEAD)
                        COMMIT_AUTHOR=$(git log -1 --pretty=%an)
                        COMMIT_TIME=$(git log -1 --pretty=%cI)
                        COMMIT_MESSAGE=$(git log -1 --pretty=%s)

                        mvn -ntp -nsu package -Pprod -DskipTests com.google.cloud.tools:jib-maven-plugin:3.4.4:build \
                            -Djib.to.image=${DOCKER_IMAGE_TAG}-dev \
                            -Djib.to.auth.username=${GH_USERNAME} \
                            -Djib.to.auth.password=${GH_TOKEN}

                        git checkout -f helm-dev
                        sed -i "/image.tag/{n;s/.*/                  value: ${BUILDVERSION}-dev/}" helm/pointeuse/templates/backend.yaml

                        git config user.name "Jenkins"
                        git config user.email "jenkins@futurafric.local"
                        git add helm/pointeuse/templates/backend.yaml
                        git commit -m "Updating docker image" -m "Branch  : dev
Author  : ${COMMIT_AUTHOR}
Time    : ${COMMIT_TIME}
Message : ${COMMIT_MESSAGE}
Change  : https://github.com/futurafric-ia/pointeuse-osep/commit/${COMMIT_SHA}"
                        git push origin helm-dev
                    '''
                }
            }
        }
    }

    post {
        always {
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