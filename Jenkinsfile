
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

            # Copy new JAR
            Copy-Item $sourceJar $jarFile -Force

            # Start Java application in background
            $java = (Get-Command java.exe).Source

            $process = Start-Process -FilePath $java `
                -ArgumentList '-jar', $jarFile `
                -WorkingDirectory $deployDir `
                -WindowStyle Hidden `
                -PassThru

            Set-Content $pidFile $process.Id

            Start-Sleep -Seconds 5

            if ($process.HasExited) {
                throw "Application failed to start"
            }

            # Verify website
            $response = Invoke-WebRequest `
                -Uri "http://localhost:$env:APP_PORT" `
                -UseBasicParsing `
                -TimeoutSec 10

            Write-Host "Deployment successful!"
            Write-Host $response.Content
        '''
    }
}
