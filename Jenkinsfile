pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Build, tests and coverage') {
            steps {
                sh 'mvn -B -ntp clean verify'
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/site/jacoco/**, target/*.jar',
                    allowEmptyArchive: true,
                    fingerprint: true
        }
    }
}
