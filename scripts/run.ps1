param([ValidateSet('run','test','build')][string]$Task = 'run')
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $projectRoot
try {
    # Use an existing JDK. Nothing is installed system-wide or added permanently to PATH.
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\javac.exe'))) {
        $env:Path = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:Path
    }
    $compiler = Get-Command javac.exe -ErrorAction SilentlyContinue
    if (-not $compiler) { throw 'A JDK is required. Install JDK 17 or 21, enable its PATH/JAVA_HOME options, then reopen this launcher.' }
    $env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent $compiler.Source)
    # Re-read java.home to resolve shim/symlink installations when possible.
    $javaProbe = New-Object System.Diagnostics.Process
    $javaProbe.StartInfo.FileName = Join-Path (Split-Path -Parent $compiler.Source) 'java.exe'
    $javaProbe.StartInfo.Arguments = '-XshowSettings:properties -version'
    $javaProbe.StartInfo.UseShellExecute = $false
    $javaProbe.StartInfo.CreateNoWindow = $true
    $javaProbe.StartInfo.RedirectStandardError = $true
    [void]$javaProbe.Start()
    $properties = $javaProbe.StandardError.ReadToEnd()
    $javaProbe.WaitForExit()
    $javaProbe.Dispose()
    if ($properties -match '(?m)^\s*java.home\s*=\s*(.+)$') {
        $detected = $Matches[1].Trim()
        if (Test-Path (Join-Path $detected 'bin\javac.exe')) { $env:JAVA_HOME = $detected }
    }
    if ($properties -notmatch '(?m)^\s*java.specification.version\s*=\s*(\d+)') { throw 'Could not determine your Java version. Check JAVA_HOME.' }
    if ([int]$Matches[1] -lt 17) { throw 'This project needs JDK 17 or newer. JDK 17 or 21 is recommended.' }
    $mavenVersion = '3.9.9'
    $toolFolder = Join-Path $projectRoot '.tools'
    $mavenHome = Join-Path $toolFolder "apache-maven-$mavenVersion"
    $maven = Join-Path $mavenHome 'bin\mvn.cmd'
    if (-not (Test-Path $maven)) {
        Write-Host 'First run: downloading a portable Maven build tool...' -ForegroundColor Cyan
        New-Item -ItemType Directory -Path $toolFolder -Force | Out-Null
        $archive = Join-Path $toolFolder 'maven.zip'
        $url = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$mavenVersion/apache-maven-$mavenVersion-bin.zip"
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Invoke-WebRequest -Uri $url -OutFile $archive -UseBasicParsing
        $expectedHash = '8beac8d11ef208f1e2a8df0682b9448a9a363d2ad13ca74af43705549e72e74c9378823bf689287801cbbfc2f6ea9596201d19ccacfdfb682ee8a2ff4c4418ba'
        if ((Get-FileHash $archive -Algorithm SHA512).Hash.ToLowerInvariant() -ne $expectedHash) {
            Remove-Item $archive -Force
            throw 'The Maven download failed its integrity check. Please try again.'
        }
        Expand-Archive -LiteralPath $archive -DestinationPath $toolFolder -Force
        Remove-Item $archive -Force
    }
    Write-Host "Melody: $Task (first build downloads JavaFX dependencies)" -ForegroundColor Cyan
    switch ($Task) {
        'run' { & $maven '-q' 'compile' 'javafx:run' }
        'test' { & $maven 'test' }
        'build' { & $maven 'package' }
    }
    exit $LASTEXITCODE
} catch {
    Write-Host ''
    Write-Host $_.Exception.Message -ForegroundColor Red
    Write-Host 'See README.md for setup and troubleshooting.'
    exit 1
}
