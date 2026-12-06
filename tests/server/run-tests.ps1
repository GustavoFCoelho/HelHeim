<#
.SYNOPSIS
    Bateria de teste da tarefa M1-T1 num servidor dedicado real (Minecraft 1.21.1 +
    NeoForge 21.1.268), com o JAR de produção do mod em mods/, mais a conferência dos
    recursos do cliente (camada de renderização) no JAR construído.

.DESCRIPTION
    D2: valida nos recursos do JAR a camada de renderização da Pira de Retorno.
    Fase 1 (primeiro processo): A2 e A3 até o desligamento - A atravessa, coloca o bloco
    marcador, fica em Helheim; o servidor é desligado e salvo.
    Fase 2 (processo novo, mundo recarregado do disco): A3, A4, D1 (clique na pira com a mão
    ocupada, no fluxo do cliente), D3 (cliques duplicados e desconexão antes da travessia), A5,
    L1 (dois jogadores ao mesmo tempo em Helheim), A6, A7 e os cenários adicionais de risco.

    Cada fase só termina porque o próprio servidor é desligado. O script confere que o
    processo saiu de verdade antes de iniciar o seguinte e registra PIDs, horários e
    arquivos em disco como evidência do reinício.

.EXAMPLE
    .\run-tests.ps1
    .\run-tests.ps1 -SkipBuild -SkipInstall
#>
[CmdletBinding()]
param(
    [string]$ServerDir = (Join-Path $PSScriptRoot '..\..\testenv\server-m1t1'),
    [string]$NeoForgeVersion = '21.1.268',
    [switch]$SkipBuild,
    [switch]$SkipInstall
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'TestServer.ps1')

$repo = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$modVersion = ((Get-Content (Join-Path $repo 'gradle.properties')) | Where-Object { $_ -match '^mod_version=' }) -replace '^mod_version=', ''
$modJarName = "helheim-1.21.1-$modVersion.jar"
$harnessJarName = "helheim-testharness-1.21.1-$modVersion.jar"
$ServerDir = [System.IO.Path]::GetFullPath($ServerDir)
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$resultsRoot = Join-Path $repo "testenv\results\$stamp"
New-Item -ItemType Directory -Force $resultsRoot | Out-Null

function Step([string]$message) { Write-Host "`n==> $message" -ForegroundColor Cyan }

# ------------------------------------------------------------------ A1: build
$builtJar = Join-Path $repo "build\libs\$modJarName"
if (-not $SkipBuild) {
    Step "A1: build limpo (gradlew clean :testharness:clean build :testharness:build)"
    $buildLog = Join-Path $resultsRoot 'gradle-build.log'
    Push-Location $repo
    try {
        & .\gradlew.bat clean ':testharness:clean' build ':testharness:build' '-x' ':testharness:check' --no-daemon --console=plain *> $buildLog
        $buildExit = $LASTEXITCODE
    } finally {
        Pop-Location
    }
    if ($buildExit -ne 0 -or -not (Test-Path $builtJar)) {
        Get-Content $buildLog -Tail 40
        throw "build falhou (exit $buildExit); veja $buildLog"
    }
    Get-Content $buildLog | Select-String -Pattern 'BUILD SUCCESSFUL' | ForEach-Object { "    $($_.Line.Trim())" }
}
if (-not (Test-Path $builtJar)) { throw "JAR do mod nao encontrado: $builtJar" }
$jarHash = (Get-FileHash $builtJar -Algorithm SHA256).Hash.ToLower()
Step "A1: JAR versionado"
"    $builtJar"
"    tamanho $((Get-Item $builtJar).Length) bytes; sha256 $jarHash"

# ---------------------------------------- D2: camada de renderizacao nos recursos do JAR
# A bateria nao abre cliente grafico. A camada (solid, cutout...) e decidida no cliente a partir dos
# recursos; o validador aplica a regra do NeoForge aos arquivos reais do JAR construido.
$python = (Get-Command python -ErrorAction SilentlyContinue).Source
if (-not $python) { $python = 'C:\Python313\python.exe' }
$vanillaDir = Join-Path $repo 'testenv\ref\vanilla-1.21.1'
$vanillaJar = Join-Path $vanillaDir 'client-1.21.1.jar'
if (-not (Test-Path $vanillaJar)) {
    Step "Baixando o cliente vanilla 1.21.1 (referencia para a cadeia de modelos)"
    New-Item -ItemType Directory -Force $vanillaDir | Out-Null
    $manifest = Invoke-RestMethod 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json' -TimeoutSec 60
    $release = $manifest.versions | Where-Object { $_.id -eq '1.21.1' }
    $meta = Invoke-RestMethod $release.url -TimeoutSec 60
    Invoke-WebRequest $meta.downloads.client.url -OutFile $vanillaJar -TimeoutSec 600
    $clientSha = (Get-FileHash $vanillaJar -Algorithm SHA1).Hash.ToLower()
    if ($clientSha -ne $meta.downloads.client.sha1) {
        Remove-Item $vanillaJar -Force -Confirm:$false
        throw "SHA-1 do cliente vanilla diverge: esperado $($meta.downloads.client.sha1), obtido $clientSha"
    }
}
Step "D2: camada de renderizacao da Pira de Retorno nos recursos do JAR"
$d2 = & $python -I (Join-Path $repo 'tests\assets\validate_assets.py') $builtJar $vanillaJar --expect helheim:return_brazier=minecraft:cutout 2>&1 | ForEach-Object { "$_" }
$d2Code = $LASTEXITCODE
$d2 | Set-Content -Encoding UTF8 (Join-Path $resultsRoot 'd2-render-type.txt')
$d2 | ForEach-Object { "    $_" }
if ($d2Code -ne 0) { throw "D2 reprovado nos recursos do JAR; veja $resultsRoot\d2-render-type.txt" }

# Controle negativo do validador: um JAR com o blockstate da Rodada 1 (o modelo do vanilla
# referenciado direto, sem camada declarada) precisa ser reprovado. Se passasse, o validador
# não estaria enxergando o defeito.
$controlDir = Join-Path $resultsRoot 'control-round1-assets'
New-Item -ItemType Directory -Force "$controlDir\src\assets\helheim\blockstates" | Out-Null
[System.IO.File]::WriteAllText("$controlDir\src\assets\helheim\blockstates\return_brazier.json",
    '{"variants":{"":{"model":"minecraft:block/soul_campfire"}}}', (New-Object System.Text.ASCIIEncoding))
Add-Type -AssemblyName System.IO.Compression.FileSystem
$controlJar = "$controlDir\control.jar"
[System.IO.Compression.ZipFile]::CreateFromDirectory("$controlDir\src", $controlJar, [System.IO.Compression.CompressionLevel]::Optimal, $false)
$control = & $python -I (Join-Path $repo 'tests\assets\validate_assets.py') $controlJar $vanillaJar --expect helheim:return_brazier=minecraft:cutout 2>&1 | ForEach-Object { "$_" }
$controlCode = $LASTEXITCODE
$control | Set-Content -Encoding UTF8 (Join-Path $resultsRoot 'd2-negative-control.txt')
Step "D2 (controle negativo): o blockstate como na Rodada 1 e reprovado pelo validador"
$control | Where-Object { $_ -match 'render_type|RESULTADO| - ' } | ForEach-Object { "    $_" }
if ($controlCode -eq 0) { throw "o controle negativo do D2 passou: o validador nao distingue a camada de renderizacao" }

# --------------------------------------------------------- servidor dedicado
$installerDir = Join-Path $repo 'testenv\installer'
$installer = Join-Path $installerDir "neoforge-$NeoForgeVersion-installer.jar"
$winArgs = Join-Path $ServerDir "libraries\net\neoforged\neoforge\$NeoForgeVersion\win_args.txt"
if (-not $SkipInstall -and -not (Test-Path $winArgs)) {
    Step "Instalando o servidor NeoForge $NeoForgeVersion em $ServerDir"
    New-Item -ItemType Directory -Force $installerDir, $ServerDir | Out-Null
    $baseUrl = "https://maven.neoforged.net/releases/net/neoforged/neoforge/$NeoForgeVersion/neoforge-$NeoForgeVersion-installer.jar"
    if (-not (Test-Path $installer)) { Invoke-WebRequest $baseUrl -OutFile $installer -TimeoutSec 600 }
    $sha = (Invoke-WebRequest "$baseUrl.sha1" -TimeoutSec 60).Content
    if ($sha -is [byte[]]) { $sha = [System.Text.Encoding]::UTF8.GetString($sha) }
    $sha = $sha.Trim()
    $actual = (Get-FileHash $installer -Algorithm SHA1).Hash.ToLower()
    if ($actual -ne $sha) { throw "SHA-1 do instalador diverge: esperado $sha, obtido $actual" }
    Push-Location $installerDir
    try {
        & java -jar $installer --install-server $ServerDir *> (Join-Path $resultsRoot 'neoforge-install.log')
    } finally {
        Pop-Location
    }
    if ($LASTEXITCODE -ne 0 -or -not (Test-Path $winArgs)) { throw "instalacao do servidor falhou" }
}
if (-not (Test-Path $winArgs)) { throw "servidor NeoForge $NeoForgeVersion nao instalado em $ServerDir" }
$neoforgeJar = Get-ChildItem (Join-Path $ServerDir "libraries\net\neoforged\neoforge\$NeoForgeVersion") -Filter 'neoforge-*-server.jar' | Select-Object -First 1
"    servidor: $ServerDir"
"    NeoForge $($neoforgeJar.Name); Minecraft 1.21.1; Java $((& java -version 2>&1 | Select-Object -First 1) -replace '.*\"([^\"]+)\".*', '$1')"

# ------------------------------------------------ mundo novo e configuracao
Step "Mundo de teste novo em $ServerDir\world (seed fixa 'helheim-m1t1')"
foreach ($gone in @('world', 'world_nether', 'world_the_end', 'crash-reports', 'hxt', 'usercache.json', 'banned-players.json', 'banned-ips.json', 'ops.json', 'whitelist.json')) {
    $path = Join-Path $ServerDir $gone
    if (Test-Path $path) { Remove-Item -Recurse -Force $path -Confirm:$false }
}
$logsDir = Join-Path $ServerDir 'logs'
if (Test-Path $logsDir) { Remove-Item -Recurse -Force $logsDir -Confirm:$false }
$modsDir = Join-Path $ServerDir 'mods'
New-Item -ItemType Directory -Force $modsDir, (Join-Path $ServerDir 'hxt') | Out-Null
Get-ChildItem $modsDir -Filter '*.jar' | Remove-Item -Force -Confirm:$false
Copy-Item $builtJar (Join-Path $modsDir $modJarName)
Copy-Item (Join-Path $repo "testharness\build\libs\$harnessJarName") (Join-Path $modsDir $harnessJarName)
"    mods/: $((Get-ChildItem $modsDir -Filter '*.jar' | ForEach-Object Name) -join ', ')"

$ascii = New-Object System.Text.ASCIIEncoding
# EULA do Minecraft aceito apenas para este servidor de teste local (necessário para subir o servidor).
[System.IO.File]::WriteAllText((Join-Path $ServerDir 'eula.txt'), "# Aceito para o servidor de teste local do projeto Helheim.`neula=true`n", $ascii)
$properties = @(
    '# Servidor de teste local do projeto Helheim (M1-T1). Nao e um servidor de producao.',
    'level-name=world', 'level-seed=helheim-m1t1', 'gamemode=survival', 'difficulty=normal', 'hardcore=false',
    'pvp=false', 'online-mode=false', 'enforce-secure-profile=false', 'server-port=25599', 'max-players=5',
    'view-distance=6', 'simulation-distance=6', 'spawn-protection=0', 'generate-structures=false',
    'enable-command-block=true', 'sync-chunk-writes=true', 'enable-rcon=false', 'enable-query=false',
    'motd=Helheim M1-T1 teste'
) -join "`n"
[System.IO.File]::WriteAllText((Join-Path $ServerDir 'server.properties'), $properties + "`n", $ascii)

# ------------------------------------------------------------------- fases
$phases = @()
function Invoke-Phase([int]$number, [string]$title) {
    Step "Fase $number (processo novo do servidor): $title"
    [System.IO.File]::WriteAllText((Join-Path $ServerDir "hxt\phase.txt"), "$number`n", $ascii)
    $consoleLog = Join-Path $resultsRoot "phase-$number-console.log"
    $handle = Start-TestServer -ServerDir $ServerDir -LogPath $consoleLog
    Write-Host "    PID do processo: $($handle.Pid); iniciado as $($handle.Started.ToString('HH:mm:ss.fff'))"
    $exited = Wait-TestServerExit -Handle $handle -TimeoutSec 900
    if (-not $exited) {
        "    TEMPO ESGOTADO: encerrando a forca o PID $($handle.Pid)"
        try { $handle.Process.Kill() } catch { }
        Start-Sleep -Seconds 3
    }
    $exitCode = if ($handle.Process.HasExited) { $handle.Process.ExitCode } else { 'n/a' }
    $ended = Get-Date
    Write-Host "    processo encerrado: $exited; codigo de saida $exitCode; as $($ended.ToString('HH:mm:ss.fff')) (duracao $([int]($ended - $handle.Started).TotalSeconds) s)"
    $handle.Process.Dispose()

    $latest = Join-Path $logsDir 'latest.log'
    if (Test-Path $latest) { Copy-Item $latest (Join-Path $resultsRoot "phase-$number-server.log") -Force }
    $resultsFile = Join-Path $ServerDir "hxt\phase-$number-results.txt"
    $passed = $false
    if (Test-Path $resultsFile) {
        Copy-Item $resultsFile (Join-Path $resultsRoot "phase-$number-results.txt") -Force
        $passed = [bool](Select-String -Path $resultsFile -Pattern '^SCENARIO PASSED$' -Quiet)
    }
    $script:phases += [pscustomobject]@{ Phase = $number; Pid = $handle.Pid; Started = $handle.Started; Ended = $ended; ExitCode = $exitCode; Exited = $exited; Passed = $passed }
    return $passed
}

$phase1 = Invoke-Phase 1 'A2 e A3 - travessia, bloco marcador, salvar e encerrar o servidor com A ainda em Helheim'
if (-not $phase1) {
    Step "Fase 1 REPROVADA; confira $resultsRoot\phase-1-results.txt"
    Get-Content (Join-Path $resultsRoot 'phase-1-results.txt') -ErrorAction SilentlyContinue
    exit 1
}

Step "Comprovacao do reinicio real: o processo da fase 1 ja nao existe mais"
$world = Join-Path $ServerDir 'world'
$playerData = Join-Path $world ('playerdata\' + ((& C:\Python313\python.exe -I -c "import hashlib,uuid;print(uuid.UUID(bytes=hashlib.md5(b'OfflinePlayer:Hx_JogadorA').digest(), version=3))").Trim()) + '.dat')
foreach ($file in @($playerData, (Join-Path $world 'DIMENSIONS\helheim\helheim\region\r.0.0.mca'), (Join-Path $world 'DIMENSIONS\helheim\helheim\data\helheim_shelter.dat'))) {
    if (Test-Path $file) { "    em disco: $file ($((Get-Item $file).Length) bytes, gravado $((Get-Item $file).LastWriteTime.ToString('HH:mm:ss.fff')))" }
    else { "    AUSENTE: $file" }
}
# $python ja foi definido na etapa D2
"    conteudo do playerdata de A gravado na fase 1 (lido direto do arquivo, sem o servidor):"
& $python -I (Join-Path $PSScriptRoot 'nbt_dump.py') player --dir (Join-Path $world 'playerdata') --name 'Hx_JogadorA' | ForEach-Object { "        $_" }
& $python -I (Join-Path $PSScriptRoot 'nbt_dump.py') file (Join-Path $world 'DIMENSIONS\helheim\helheim\data\helheim_shelter.dat') | ForEach-Object { "        $_" }
"    bloco do chunk de Helheim gravado na fase 1 (lido do arquivo de regiao r.0.0.mca, sem o servidor):"
$region = Join-Path $world 'DIMENSIONS\helheim\helheim\region\r.0.0.mca'
$onDisk = & $python -I (Join-Path $PSScriptRoot 'region_dump.py') $region --chunk 0 0 --show 8,63,6 9,63,13 8,62,9 --cut y=63 x=8 --box 3,3,15,15 8,60,15,68 --legend
$onDisk | Set-Content -Encoding UTF8 (Join-Path $resultsRoot 'phase-1-helheim-chunk-on-disk.txt')
$onDisk | Select-Object -First 7 | ForEach-Object { "        $_" }
"        (cortes e contagem de blocos salvos em phase-1-helheim-chunk-on-disk.txt)"

$phase2 = Invoke-Phase 2 'A3 (apos reiniciar), A4, A5, A6 e A7'
Step "Comprovacao do reinicio real: PIDs e horarios dos dois processos"
foreach ($p in $phases) { "    fase $($p.Phase): PID $($p.Pid), de $($p.Started.ToString('HH:mm:ss.fff')) a $($p.Ended.ToString('HH:mm:ss.fff')), exit $($p.ExitCode)" }

# ---------------------------------------------------------------- resumo
Step "Resultados"
foreach ($number in 1, 2) {
    $file = Join-Path $resultsRoot "phase-$number-results.txt"
    if (Test-Path $file) { Get-Content $file -Encoding UTF8 | ForEach-Object { if ($_ -match '^\[FAIL\]|^SCENARIO FAILED') { Write-Host "    $_" -ForegroundColor Red } else { "    $_" } } }
    else { "    fase $number sem relatorio" }
}
"`n    pasta dos resultados: $resultsRoot"

$ok = ($phase1 -and $phase2) -and (($phases | Where-Object { -not $_.Exited -or $_.ExitCode -ne 0 }).Count -eq 0)
if ($ok) { Write-Host "`nBATERIA APROVADA: D2 nos recursos do JAR e todos os cenarios de servidor (A1-A7, D1, D3, L1 e adicionais) passaram nos dois processos." -ForegroundColor Green; exit 0 }
else { Write-Host "`nBATERIA REPROVADA." -ForegroundColor Red; exit 1 }
