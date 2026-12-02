# 社区互助平台 · 开发环境自检
# 用法：在仓库根目录执行
#   powershell -File docs\团队协作\环境自检.ps1
# 如果提示“禁止运行脚本”，右键该文件 → 使用 PowerShell 运行，或找组长协助。

$script:pass = 0
$script:fail = 0

function Test-Tool {
    param([string]$Name, [string]$Command, [string]$VersionArg, [string]$Hint)
    $cmd = Get-Command $Command -ErrorAction SilentlyContinue
    if ($cmd) {
        try {
            $version = (& $Command $VersionArg 2>&1 | Select-Object -First 1)
            Write-Host "[通过] $Name：$version" -ForegroundColor Green
            $script:pass++
        } catch {
            Write-Host "[通过] $Name：已安装（版本读取失败）" -ForegroundColor Green
            $script:pass++
        }
    } else {
        Write-Host "[缺少] $Name：$Hint" -ForegroundColor Yellow
        $script:fail++
    }
}

Write-Host "=== 社区互助平台环境自检 ===" -ForegroundColor Cyan

Test-Tool -Name "Git" -Command "git" -VersionArg "--version" -Hint "安装 Git：https://git-scm.com/download/win（或用 GitHub Desktop）"
Test-Tool -Name "Java" -Command "java" -VersionArg "-version" -Hint "安装 JDK 17（Temurin）：https://adoptium.net/"
Test-Tool -Name "Maven" -Command "mvn" -VersionArg "-v" -Hint "安装 Maven 3.6+：https://maven.apache.org/download.cgi"
Test-Tool -Name "MySQL 客户端" -Command "mysql" -VersionArg "--version" -Hint "安装 MySQL 8，并把 bin 目录加入 PATH"

# JAVA_HOME
if ($env:JAVA_HOME) {
    Write-Host "[通过] JAVA_HOME：$env:JAVA_HOME" -ForegroundColor Green
    $script:pass++
} else {
    Write-Host "[提示] JAVA_HOME 未设置；如果 IDEA 能编译可以先不管，Tomcat 启动前建议设置" -ForegroundColor Yellow
}

# Tomcat
$tomcatCandidates = @()
if ($env:CATALINA_HOME) { $tomcatCandidates += $env:CATALINA_HOME }
$tomcatCandidates += @(
    "C:\apache-tomcat-9.0.124",
    "D:\javalearn\tomcat\apache-tomcat-9.0.124",
    "C:\Program Files\Apache Software Foundation\Tomcat 9.0"
)
$tomcat = $tomcatCandidates | Where-Object { $_ -and (Test-Path (Join-Path $_ "bin\catalina.bat")) } | Select-Object -First 1
if ($tomcat) {
    Write-Host "[通过] Tomcat：$tomcat" -ForegroundColor Green
    $script:pass++
} else {
    Write-Host "[缺少] Tomcat 9：下载 https://tomcat.apache.org/download-90.cgi 并解压" -ForegroundColor Yellow
    $script:fail++
}

# 仓库文件检查
$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$dbExample = Join-Path $repoRoot "src\main\resources\db.properties.example"
$dbLocal = Join-Path $repoRoot "src\main\resources\db.properties"
if (Test-Path $dbLocal) {
    Write-Host "[通过] db.properties：已存在（注意不要提交）" -ForegroundColor Green
    $script:pass++
} elseif (Test-Path $dbExample) {
    Write-Host "[提示] 还没有 db.properties：复制 db.properties.example 并填写 MySQL 密码" -ForegroundColor Yellow
} else {
    Write-Host "[提示] 没找到 db.properties.example，确认当前目录是不是仓库根目录" -ForegroundColor Yellow
}

# 端口 8082
$port = Get-NetTCPConnection -LocalPort 8082 -State Listen -ErrorAction SilentlyContinue
if ($port) {
    Write-Host "[提示] 8082 已被占用；如果登录页能打开就没事，否则换个端口" -ForegroundColor Yellow
} else {
    Write-Host "[通过] 8082 端口空闲" -ForegroundColor Green
    $script:pass++
}

Write-Host ""
Write-Host "结果：通过 $script:pass 项，缺失/提示 $script:fail 项" -ForegroundColor Cyan
if ($script:fail -gt 0) {
    Write-Host "把上面的输出截图发给组长，按提示安装后再跑一次。" -ForegroundColor Yellow
    exit 1
} else {
    Write-Host "环境看起来没问题，可以按《组员上手指南》继续建库、打包、部署。" -ForegroundColor Green
    exit 0
}
