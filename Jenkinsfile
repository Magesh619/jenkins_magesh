
pipeline {
    agent any

    options {
        timestamps()
    }

    environment {
        MAVEN = 'C:\\tools\\apache-maven\\apache-maven-3.10.2\\bin\\mvn.cmd'
        DEPLOY = 'C:\\DevOps\\deploy'
        APP_PORT = '8081'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Downloading source code from GitHub'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Building Java application'
                bat '"%MAVEN%" clean package'
            }
        }

        stage('Test') {
            steps {
                echo 'Running JUnit tests'
                bat '"%MAVEN%" test'
            }
        }

        stage('Deploy') {
            steps {
                powershell '''
                    $ErrorActionPreference = "Stop"

                    $deploy = $env:DEPLOY
                    $jar = "$deploy\\app.jar"
                    $source = "$env:WORKSPACE\\target\\java-jenkins-cicd-1.0.0.jar"

                    New-Item -ItemType Directory -Force $deploy | Out-Null

                    # Stop previous application if its PID is recorded
                    $pidFile = "$deploy\\app.pid"

                    if (Test-Path $pidFile) {
                        $oldPid = Get-Content $pidFile

                        if ($oldPid -match '^\\d+$') {
                            $oldProcess = Get-Process -Id ([int]$oldPid) -ErrorAction SilentlyContinue

                            if ($oldProcess -and $oldProcess.ProcessName -eq "java") {
                                Stop-Process -Id ([int]$oldPid) -Force
                                Start-Sleep -Seconds 2
                            }
                        }

                        Remove-Item $pidFile -Force
                    }

                    # Copy the newly built JAR
                    Copy-Item $source $jar -Force

                    # Find Java executable
                    $java = (Get-Command java.exe).Source

                    # Start application in background and capture logs
                    $process = Start-Process `
                        -FilePath $java `
                        -ArgumentList "-jar `"$jar`"" `
                        -WorkingDirectory $deploy `
                        -RedirectStandardOutput "$deploy\\app.log" `
                        -RedirectStandardError "$deploy\\error.log" `
                        -PassThru

                    Set-Content $pidFile $process.Id

                    Start-Sleep -Seconds 5

                    # Check whether Java is still running
                    $process.Refresh()

                    if ($process.HasExited) {
                        Write-Host "Application startup failed"
                        Write-Host "Java error log:"
                        Get-Content "$deploy\\error.log" -ErrorAction SilentlyContinue
                        Write-Host "Application output:"
                        Get-Content "$deploy\\app.log" -ErrorAction SilentlyContinue
                        throw "Java application stopped unexpectedly"
                    }

                    # Check website response
                    try {
                        $response = Invoke-WebRequest `
                            -Uri "http://localhost:$env:APP_PORT" `
                            -UseBasicParsing `
                            -TimeoutSec 10

                        Write-Host "Website HTTP Status: $($response.StatusCode)"
                    }
                    catch {
                        Write-Host "Website health check failed"
                        throw
                    }

                    Write-Host "Java application deployed successfully!"
                '''
            }
        }
    }

    post {
        success {
            echo 'BUILD AND DEPLOYMENT SUCCESSFUL!'
        }

        failure {
            echo 'PIPELINE FAILED. CHECK CONSOLE OUTPUT AND DEPLOY LOGS.'
        }

        always {
            echo 'Jenkins pipeline execution completed.'
        }
    }
}
