
pipeline {

    agent any

    options {
        timestamps()
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Downloading source code from GitHub'
                checkout scm
            }
        }

        stage('Build and Test') {
            steps {
                bat 'mvn -B clean test'
            }
        }

        stage('Package') {
            steps {
                bat 'mvn -B package -DskipTests'
            }
        }

        stage('Deploy') {
            steps {
                powershell '''
                    $app = "target\\java-jenkins-cicd-1.0.0.jar"
                    $deployDir = "C:\\DevOps\\deploy"

                    New-Item -ItemType Directory -Force -Path $deployDir | Out-Null

                    $pidFile = Join-Path $deployDir "app.pid"

                    if (Test-Path $pidFile) {
                        $oldPid = Get-Content $pidFile
                        Stop-Process -Id $oldPid -Force -ErrorAction SilentlyContinue
                        Remove-Item $pidFile -Force
                    }

                    Copy-Item $app (Join-Path $deployDir "app.jar") -Force

                    $process = Start-Process java `
                        -ArgumentList '-jar', (Join-Path $deployDir 'app.jar') `
                        -WorkingDirectory $deployDir `
                        -PassThru -WindowStyle Hidden

                    Set-Content $pidFile $process.Id

                    Start-Sleep -Seconds 5

                    Invoke-WebRequest http://localhost:8081
                '''
            }
        }

    }

    post {
        success {
            echo 'SUCCESS: Application deployed successfully!'
        }

        failure {
            echo 'FAILURE: Please check Jenkins console output.'
        }
    }
}
