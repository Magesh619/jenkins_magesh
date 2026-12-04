
pipeline {

    agent any

    options {
        timestamps()
    }

    triggers {
        pollSCM('* * * * *')
    }

    environment {
        MAVEN_HOME = 'C:\\tools\\apache-maven\\apache-maven-3.10.2'
        APP_NAME = 'java-jenkins-cicd-1.0.0.jar'
        DEPLOY_DIR = 'C:\\DevOps\\deploy'
        APP_PORT = '8081'
    }

    stages {

        stage('Check Tools') {
            steps {
                echo 'Checking Java and Maven installation'

                bat 'java -version'

                bat '"%MAVEN_HOME%\\bin\\mvn.cmd" -version'
            }
        }

        stage('Build and Test') {
            steps {
                echo 'Building Java application and running tests'

                bat '"%MAVEN_HOME%\\bin\\mvn.cmd" -B clean test'
            }
        }

        stage('Package') {
            steps {
                echo 'Creating executable JAR file'

                bat '"%MAVEN_HOME%\\bin\\mvn.cmd" -B package -DskipTests'

                archiveArtifacts artifacts: 'target/*.jar',
                                 fingerprint: true
            }
        }

        stage('Deploy') {
            steps {
                echo 'Deploying Java application on Windows'

                powershell '''
                    $app = "target\\$env:APP_NAME"
                    $deployDir = $env:DEPLOY_DIR
                    $pidFile = Join-Path $deployDir "app.pid"
                    $jarFile = Join-Path $deployDir "app.jar"

                    New-Item -ItemType Directory -Force -Path $deployDir | Out-Null

                    if (Test-Path $pidFile) {
                        $oldPid = Get-Content $pidFile

                        Stop-Process -Id ([int]$oldPid) `
                            -Force -ErrorAction SilentlyContinue

                        Remove-Item $pidFile -Force
                    }

                    Copy-Item $app $jarFile -Force

                    $process = Start-Process java `
                        -ArgumentList '-jar', $jarFile `
                        -WorkingDirectory $deployDir `
                        -PassThru -WindowStyle Hidden

                    Set-Content $pidFile $process.Id

                    Start-Sleep -Seconds 5

                    if ($process.HasExited) {
                        throw "Java application failed to start"
                    }

                    $response = Invoke-WebRequest `
                        -Uri "http://localhost:$env:APP_PORT" `
                        -UseBasicParsing

                    if ($response.StatusCode -ne 200) {
                        throw "Application health check failed"
                    }

                    Write-Host "Application deployed successfully!"
                    Write-Host $response.Content
                '''
            }
        }
    }

    post {

        success {
            echo 'SUCCESS: CI/CD pipeline completed!'
            echo 'Java application deployed successfully.'
        }

        failure {
            echo 'FAILURE: CI/CD pipeline failed.'
            echo 'Please check Console Output.'
        }

        always {
            echo 'Jenkins pipeline execution completed.'
        }
    }
}
