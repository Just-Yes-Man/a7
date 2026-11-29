pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        skipStagesAfterUnstable()
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B -ntp -DskipTests clean package'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B -ntp verify'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/TEST-*.xml',
                            allowEmptyResults: true
                }
            }
        }

        stage('Deliver') {
            steps {
                sh 'mvn -B -ntp exec:java -Dexec.mainClass=com.example.psp.Main'
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/site/jacoco/**, target/*.jar',
                    allowEmptyArchive: true,
                    fingerprint: true
        }
    }
}
