pipeline {
    agent {
        label 'windows'
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Mengambil source code Pelanggan Service'
                checkout scm
            }
        }

        stage('Environment Check') {
            steps {
                bat 'java -version'
                bat 'git --version'
                bat 'docker --version'
            }
        }

        stage('Build') {
            steps {
                echo 'Build Pelanggan Service'
                bat 'mvnw.cmd clean compile'
            }
        }

        stage('Test') {
            steps {
                echo 'Testing Pelanggan Service'
                bat 'mvnw.cmd test'
            }
        }

        stage('Package') {
            steps {
                echo 'Membuat file JAR'
                bat 'mvnw.cmd package -DskipTests'
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Membuat Docker Image Pelanggan Service'
                bat 'docker build -t abl-cicd/pelanggan-service:latest .'
            }
        }

        stage('Docker Image Verification') {
            steps {
                echo 'Memeriksa Docker Image Pelanggan Service'
                bat 'docker image inspect abl-cicd/pelanggan-service:latest --format "{{.Id}}"'
            }
        }
    }

    post {
        success {
            echo 'Pelanggan Service CI and Docker Build SUCCESS!'
        }

        failure {
            echo 'Pelanggan Service Pipeline FAILED!'
        }

        always {
            echo 'Pelanggan Service Pipeline Finished.'
        }
    }
}