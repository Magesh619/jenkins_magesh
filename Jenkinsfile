
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        MAVEN = 'C:\\tools\\apache-maven\\apache-maven-3.10.2\\bin\\mvn.cmd'
        DEPLOY = 'C:\\DevOps\\deploy'
        APP_PORT = '8081'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
                echo 'GitHub source downloaded'
            }
        }

        stage('Build and Test') {
            steps {
                echo 'Building application and running JUnit tests'
                bat '"%MAVEN%" -B clean verify'
            }
        }

        stage('Deploy') {
            steps {
                powershell '''
                    $ErrorActionPreference = "Stop"

                    $deploy = $env:DEPLOY
                    $jar = Join-Path $deploy "app.jar"
                    $pidFile = Join-Path $deploy "app.pid"

                    New-Item -ItemType Directory -Force $deploy | Out-Null

                    # Stop only the previous copy of this application
                    $oldApps = Get-CimInstance Win32_Process |
                        Where-Object {
                            ($_.Name -eq "java.exe" -or $_.Name -eq "javaw.exe") -and
                            $_.CommandLine -and
                            $_.CommandLine.IndexOf(
                                $jar,
                                [System.StringComparison]::OrdinalIgnoreCase
                            ) -ge 0
                        }

                    foreach ($app in $oldApps) {
                        Write-Host "Stopping old application PID: $($app.ProcessId)"
                        Stop-Process -Id $app.ProcessId -Force
                    }

                    Start-Sleep -Seconds 2

                    # Check whether port 8081 is free
                    $listener = Get-NetTCPConnection `
                        -LocalPort ([int]$env:APP_PORT) `
                        -State Listen `
                        -ErrorAction SilentlyContinue

                    if ($listener) {
                        throw "Port 8081 is already in use. PID: $($listener.OwningProcess -join ', ')"
                    }

                    # Copy new JAR
                    $source = Join-Path $env:WORKSPACE "target\\java-jenkins-cicd-1.0.0.jar"

                    if (!(Test-Path $source)) {
                        throw "Build JAR not found: $source"
                    }

                    Copy-Item $source $jar -Force

                    # Find Java installation
                    $java = (Get-Command java.exe -ErrorAction Stop).Source
                    $javaw = Join-Path (Split-Path $java) "javaw.exe"

                    if (!(Test-Path $javaw)) {
                        throw "javaw.exe not found: $javaw"
                    }

                    # Launch Java as an independent Windows process
                    $command = "`"$javaw`" -jar `"$jar`""

                    $result = Invoke-CimMethod `
                        -ClassName Win32_Process `
                        -MethodName Create `
                        -Arguments @{
                            CommandLine = $command
                            CurrentDirectory = $deploy
                        }

                    if ($result.ReturnValue -ne 0) {
                        throw "Windows could not start Java. Return code: $($result.ReturnValue)"
                    }

                    $newPid = $result.ProcessId
                    Set-Content $pidFile $newPid

                    Write-Host "Java application started. PID: $newPid"

                    # Wait for website health check
                    $healthy = $false

                    for ($i = 1; $i -le 20; $i++) {

                        Start-Sleep -Seconds 1

                        $running = Get-CimInstance Win32_Process `
                            -Filter "ProcessId = $newPid" `
                            -ErrorAction SilentlyContinue

                        if (!$running) {
                            throw "Java process stopped unexpectedly. PID: $newPid"
                        }

                        try {
                            $response = Invoke-WebRequest `
                                -Uri "http://localhost:$env:APP_PORT" `
                                -UseBasicParsing `
                                -TimeoutSec 2

                            if ($response.StatusCode -eq 200) {
                                $healthy = $true
                                Write-Host "Website HTTP Status: 200"
                                break
                            }
                        }
                        catch {
                            Write-Host "Waiting for website... attempt $i"
                        }
                    }

                    if (!$healthy) {
                        throw "Application started but website health check failed"
                    }

                    Write-Host "Java application deployed successfully!"
                    Write-Host "Deployment completed."
                '''
            }
        }
    }

    post {
        success {
            echo 'BUILD AND DEPLOYMENT SUCCESSFUL!'
        }

        failure {
            echo 'DEPLOYMENT FAILED - CHECK CONSOLE OUTPUT'
        }

        always {
            echo 'Jenkins pipeline execution completed.'
        }
    }
}
