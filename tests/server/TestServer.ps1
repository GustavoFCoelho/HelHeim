# Controle de processo do servidor de teste Helheim (NeoForge 21.1.268 dedicado).
# Uso: . .\TestServer.ps1  (dot-source) e chame as funcoes abaixo.
#
# Autoria: GLM 5.4 (tarefa M1-T1). Ferramenta de teste; nao faz parte do JAR do mod.

function Start-TestServer {
    param(
        [Parameter(Mandatory)][string]$ServerDir,
        [Parameter(Mandatory)][string]$LogPath
    )
    $java = Join-Path $env:JAVA_HOME 'bin\java.exe'
    if (-not (Test-Path $java)) { $java = (Get-Command java).Source }
    $psi = [System.Diagnostics.ProcessStartInfo]::new()
    $psi.FileName = $java
    $psi.Arguments = '@user_jvm_args.txt @libraries/net/neoforged/neoforge/21.1.268/win_args.txt nogui'
    $psi.WorkingDirectory = $ServerDir
    $psi.UseShellExecute = $false
    $psi.RedirectStandardInput = $true
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true

    $process = [System.Diagnostics.Process]::new()
    $process.StartInfo = $psi
    $null = $process.Start()

    # Saida crua (bytes) para arquivo, sem bloquear o processo: stdout e stderr em arquivos separados.
    $out = [System.IO.File]::Create($LogPath)
    $err = [System.IO.File]::Create(($LogPath -replace '\.log$', '.stderr.log'))
    $copyOut = $process.StandardOutput.BaseStream.CopyToAsync($out)
    $copyErr = $process.StandardError.BaseStream.CopyToAsync($err)

    [pscustomobject]@{
        Process  = $process
        Pid      = $process.Id
        CopyOut  = $copyOut
        CopyErr  = $copyErr
        LogPath  = $LogPath
        Started  = (Get-Date)
    }
}

function Wait-TestServerReady {
    param($Handle, [int]$TimeoutSec = 300)
    $deadline = (Get-Date).AddSeconds($TimeoutSec)
    while ((Get-Date) -lt $deadline) {
        if ($Handle.Process.HasExited) { return $false }
        $latest = Join-Path $Handle.Process.StartInfo.WorkingDirectory 'logs\latest.log'
        if ((Test-Path $latest) -and (Select-String -Path $latest -Pattern 'Done \(\d+\.\d+s\)! For help' -Quiet)) { return $true }
        Start-Sleep -Milliseconds 500
    }
    return $false
}

function Send-TestServerCommand {
    param($Handle, [string]$Command)
    $Handle.Process.StandardInput.WriteLine($Command)
    $Handle.Process.StandardInput.Flush()
}

function Wait-TestServerExit {
    param($Handle, [int]$TimeoutSec = 180)
    $null = $Handle.Process.WaitForExit($TimeoutSec * 1000)
    if (-not $Handle.Process.HasExited) { return $false }
    # Garante que os streams tenham sido copiados por completo antes de ler os logs.
    $null = $Handle.CopyOut.Wait(30000)
    $null = $Handle.CopyErr.Wait(30000)
    return $true
}

function Get-TestServerExitCode {
    param($Handle)
    return $Handle.Process.ExitCode
}
