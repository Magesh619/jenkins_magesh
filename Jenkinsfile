
pipeline {
    agent any

    environment {
        MAVEN = 'C:\\tools\\apache-maven\\apache-maven-3.10.2\\bin\\mvn.cmd'
        DEPLOY = 'C:\\DevOps\\deploy'
    }

    stages {

        stage('Build') {
            steps {
                bat '"%MAVEN%" clean package'
            }
        }

        stage('Deploy') {
            steps {
                powershell '''
                    $deploy = $env:DEPLOY
                    $jar = "$deploy\\app.jar"
                    $source = "$env:WORKSPACE\\target\\java-jenkins-cicd-1.0.0.jar"

                    New-Item -ItemType Directory -Force $deploy | Out-Null

                    # Stop old application
                    if (Test-Path "$deploy\\app.pid") {
                        $oldPid = Get-Content "$deploy\\app.pid"
                        Stop-Process -Id ([int]$oldPid) -Force -ErrorAction SilentlyContinue
                    }

                    # Copy new application
                    Copy-Item $source $jar -Force

                    # Start application in background
                    $java = (Get-Command java.exe).Source

                    $process = Start-Process -FilePath $java `
                        -ArgumentList '-jar', $jar `
                        -WorkingDirectory $deploy `
                        -WindowStyle Hidden `
                        -PassThru

                    Set-Content "$deploy\\app.pid" $process.Id

                    Start-Sleep -Seconds 5

                    if ($process.HasExited) {
                        throw "Java application failed to start"
                    }

                    # Check website
                    Invoke-WebRequest http://localhost:8081 -UseBasicParsing

                    Write-Host "Website deployed successfully!"
                '''
            }
        }
    }

    post {
        success {
            echo 'BUILD AND DEPLOY SUCCESS!'
        }

        failure {
            echo 'PIPELINE FAILED - CHECK CONSOLE OUTPUT'
        }
    }
}
