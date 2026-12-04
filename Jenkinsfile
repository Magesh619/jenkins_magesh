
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

        stage('Build and Test') {
            steps {
                echo 'Building Java application and running JUnit tests'
                bat '"%MAVEN%" clean package'
            }
        }

        stage('Deploy') {
            steps {
                powershell '''
                    $ErrorActionPreference = "Stop"

                    $deploy = $env:DEPLOY
                    $jar = Join-Path $deploy "app.jar"
                    $pidFile = Join-Path $deploy "app.pid"
                    $appLog = Join-Path $deploy "app.log"
                    $errorLog = Join-Path $deploy "error.log"

                    New-Item -ItemType Directory -Force $deploy | Out-Null

                    # Find and stop only the previous copy of this application
                    $oldApps = Get-CimInstance Win32_Process |
                        Where-Object {
                            ($_.Name -eq "java.exe" -or $_.Name -eq "javaw.exe") -and
                            $_.CommandLine -and
                            $_.CommandLine.IndexOf(
                                $jar,
                                [System.StringComparison]::OrdinalIgnoreCase
                            ) -ge 0
                        }

                    foreach ($oldApp in $oldApps) {
                        Write-Host "Stopping previous application PID: $($oldApp.ProcessId)"
                        Stop-Process -Id $oldApp.ProcessId -Force
                    }

                    Start-Sleep -Seconds 2

                    # Confirm port 8081 is available
                    $listeners = Get-NetTCPConnection `
                        -LocalPort ([int]$env:APP_PORT) `
                        -State Listen `
                        -ErrorAction SilentlyContinue

                    if ($listeners) {
                        $busyPids = $listeners.OwningProcess -join ", "
                        throw "Port 8081 is already occupied by PID: $busyPids"
                    }

                    # Copy newly built JAR
                    $source = Join-Path $env:WORKSPACE "target\\java-jenkins-cicd-1.0.0.jar"

                    if (!(Test-Path $source)) {
                        throw "Built JAR not found: $source"
                    }

                    Copy-Item $source $jar -Force

                    # Find Java and Javaw executables
                    $java = (Get-Command java.exe -ErrorAction Stop).Source
                    $javaw = Join-Path (Split-Path $java) "javaw.exe"

                    if (!(Test-Path $javaw)) {
                        throw "javaw.exe not found: $javaw"
                    }

                    # Clear previous logs
                    Remove-Item $appLog, $errorLog -Force -ErrorAction SilentlyContinue

                    # Launch application without a console window
                    $process = Start-Process `
                        -FilePath $javaw `
                        -ArgumentList "-jar `"$jar`"" `
                        -WorkingDirectory $deploy `
                        -WindowStyle Hidden `
                        -RedirectStandardOutput $appLog `
                        -RedirectStandardError $errorLog `
                        -PassThru

                    Set-Content $pidFile $process.Id

                    Write-Host "Java application started. PID: $($process.Id)"

                    # Wait for website to become available
                    $healthy = $false

                    for ($i = 1; $i -le 15; $i++) {

                        Start-Sleep -Seconds 2
                        $process.Refresh()

                        if ($process.HasExited) {
                            Write-Host "Application error log:"
                            Get-Content $errorLog -ErrorAction SilentlyContinue

                            throw "Java application exited unexpectedly"
                        }

                        try {
                            $response = Invoke-WebRequest `
                                -Uri "http://localhost:$env:APP_PORT" `
                                -UseBasicParsing `
                                -TimeoutSec 3

                            if ($response.StatusCode -eq 200) {
                                $healthy = $true
                                Write-Host "Website HTTP Status: 200"
                                break
                            }
                        }
                        catch {
                            Write-Host "Waiting for application... attempt $i"
                        }
                    }

                    if (!$healthy) {
                        throw "Website health check failed on port 8081"
                    }

                    Write-Host "Java application deployed successfully!"
                    Write-Host "Deployment stage completed."

                    # Explicitly finish the PowerShell process
                    exit 0
                '''
            }
        }
    }

    post {
        success {
            echo 'BUILD AND DEPLOYMENT SUCCESSFUL!'
        }

        failure {
            echo 'PIPELINE FAILED - CHECK CONSOLE OUTPUT AND ERROR LOGS'
        }

        always {
            echo 'Jenkins pipeline execution completed.'
        }
    }
}
