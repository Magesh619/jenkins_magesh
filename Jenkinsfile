
pipeline {
    agent any

    options {
        timestamps()
    }

    triggers {
        pollSCM('H/2 * * * *')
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
                bat 'java -version'
                bat '"%MAVEN_HOME%\\bin\\mvn.cmd" -version'
            }
        }

        stage('Build and Test') {
            steps {
                bat '"%MAVEN_HOME%\\bin\\mvn.cmd" -B clean test'
            }
        }

        stage('Package') {
            steps {
                bat '"%MAVEN_HOME%\\bin\\mvn.cmd" -B package -DskipTests'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('Deploy') {
            steps {
                powershell '''
                    $deployDir = $env:DEPLOY_DIR
                    $jarFile = Join-Path $deployDir "app.jar"
                    $pidFile = Join-Path $deployDir "app.pid"
                    $sourceJar = Join-Path $env:WORKSPACE "target\\$env:APP_NAME"

                    New-Item -ItemType Directory -Force -Path $deployDir | Out-Null

                    # Stop previous application
                    if (Test-Path $pidFile) {
                        $oldPid = Get-Content $pidFile
                        Stop-Process -Id ([int]$oldPid) -Force -ErrorAction SilentlyContinue
                        Remove-Item $pidFile -Force
                    }

                    # Copy latest JAR
                    Copy-Item $sourceJar $jarFile -Force

                    # Start Java application in background
                    $java = (Get-Command java.exe).Source

                    $process = Start-Process `
                        -FilePath $java `
                        -ArgumentList "-jar `"$jarFile`"" `
                        -WorkingDirectory $deployDir `
                        -WindowStyle Hidden `
                        -PassThru

                    Set-Content $pidFile $process.Id

                    # Wait for application startup
                    Start-Sleep -Seconds 5

                    if ($process.HasExited) {
                        throw "Java application failed to start"
                    }

                    # Website health check
                    $response = Invoke-WebRequest `
                        -Uri "http://localhost:$env:APP_PORT" `
                        -UseBasicParsing

                    Write-Host "Application deployed in background successfully!"
                    Write-Host $response.Content
                '''
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: Application deployed successfully!'
        }

        failure {
            echo 'FAILURE: Check Jenkins Console Output.'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}
