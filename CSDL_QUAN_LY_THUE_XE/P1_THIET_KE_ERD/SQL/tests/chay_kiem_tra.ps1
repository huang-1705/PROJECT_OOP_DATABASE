param([switch]$GiaoDien)
$ErrorActionPreference = 'Stop'
$repoRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../../..'))
$appRoot = Join-Path $repoRoot 'OOP_QUAN_LY_THUE_XE/code'
$sqlRoot = Join-Path $repoRoot 'CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/SQL'
$db = 'QUAN_LY_THUE_XE_VERIFY_HOANG'
$login = 'Hoang_verify_app'
$created = $false
$loginCreated = $false
$configPath = Join-Path $appRoot 'target/database.verify.properties'
function Sql-File([string]$file) {
    & sqlcmd -S localhost -E -C -I -b -f 65001 -d $db -i $file
    if ($LASTEXITCODE -ne 0) { throw "SQL failed: $file" }
}
Push-Location $appRoot
try {
    $targetRoot = [IO.Path]::GetFullPath((Join-Path $appRoot 'target'))
    foreach ($folder in @('classes','test-classes','maven-status')) {
        $compiledPath = [IO.Path]::GetFullPath((Join-Path $targetRoot $folder))
        if (-not $compiledPath.StartsWith($targetRoot+[IO.Path]::DirectorySeparatorChar)) { throw 'Invalid compiler output path' }
        if (Test-Path -LiteralPath $compiledPath) { Remove-Item -LiteralPath $compiledPath -Recurse -Force }
    }
    New-Item -ItemType Directory -Force target | Out-Null
    "IF DB_ID('$db') IS NOT NULL THROW 51099,'Verification database already exists. Do not overwrite it.',1; CREATE DATABASE [$db];" | & sqlcmd -S localhost -E -C -b
    if ($LASTEXITCODE -ne 0) { throw 'Cannot create isolated verification database' }
    $created = $true
    foreach ($file in @('01_xe.sql','03_bieu_gia.sql','08_ho_so_tai_khoan.sql','09_quan_ly_xe_gia.sql','10_dat_thue.sql')) {
        $sql = [IO.File]::ReadAllText((Join-Path $sqlRoot $file)).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
        $path = Join-Path $appRoot 'target/verify-step.sql'
        [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
        Sql-File $path
    }
    $legacy = @'
INSERT dbo.CUSTOMER(FullName,Phone) VALUES(N'Khách lịch sử',N'0900');
DECLARE @customer BIGINT=SCOPE_IDENTITY();
INSERT dbo.LOCATION(LocationName,DetailedAddress,LocationStatus) VALUES(N'Cửa hàng lịch sử',N'Địa chỉ lịch sử','HOAT_DONG');
DECLARE @location BIGINT=SCOPE_IDENTITY();
INSERT dbo.BOOKING(CustomerID,PickupLocationID,ReturnLocationID,PlannedStart,PlannedEnd,RentalMode,Note)
VALUES(@customer,@location,@location,DATEADD(DAY,30,SYSDATETIME()),DATEADD(DAY,31,SYSDATETIME()),'SELF_DRIVE',N'CHECK_LEGACY_PICKUP');
'@
    $path = Join-Path $appRoot 'target/verify-legacy.sql'
    [IO.File]::WriteAllText($path,$legacy,[Text.UTF8Encoding]::new($false))
    Sql-File $path
    $sql = [IO.File]::ReadAllText((Join-Path $sqlRoot 'migrations/07_lua_chon_thanh_toan_coc.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
    $path = Join-Path $appRoot 'target/verify-deposit-method.sql'
    [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
    Sql-File $path
    Sql-File $path
    $sql = [IO.File]::ReadAllText((Join-Path $sqlRoot '14_dia_chi_nhan_xe.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
    $path = Join-Path $appRoot 'target/verify-address.sql'
    [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
    Sql-File $path
    $sql = [IO.File]::ReadAllText((Join-Path $sqlRoot 'tests/du_lieu_ho_so_kiem_thu.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
    $path = Join-Path $appRoot 'target/verify-sample.sql'
    [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
    Sql-File $path
    Sql-File $path
    $sql = [IO.File]::ReadAllText((Join-Path $sqlRoot '16_giao_nhan_quyet_toan.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
    $path = Join-Path $appRoot 'target/verify-handover.sql'
    [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
    Sql-File $path
    $bytes = New-Object byte[] 32
    $sql = [IO.File]::ReadAllText((Join-Path $sqlRoot 'migrations/08_quyet_toan_don_tu_choi.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
    $path = Join-Path $appRoot 'target/verify-rejected-settlement.sql'
    [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
    Sql-File $path
    Sql-File $path
    $sql = [IO.File]::ReadAllText((Join-Path $sqlRoot 'migrations/09_phu_thu_tai_xe_20.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
    $path = Join-Path $appRoot 'target/verify-fixed-driver.sql'
    [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
    Sql-File $path
    Sql-File $path
    [Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
    $secret = [Convert]::ToBase64String($bytes)+'!a7'
    "CREATE LOGIN [$login] WITH PASSWORD=N'$secret',CHECK_POLICY=ON;" | & sqlcmd -S localhost -E -C -b
    if ($LASTEXITCODE -ne 0) { throw 'Cannot create verification login' }
    $loginCreated = $true
    $sql = [IO.File]::ReadAllText((Join-Path $sqlRoot '12_quyen_ung_dung.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;").Replace('$(AppLogin)',$login)
    $path = Join-Path $appRoot 'target/verify-permissions.sql'
    [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
    Sql-File $path
    Sql-File (Join-Path $sqlRoot 'tests/du_lieu_tai_khoan_kiem_thu.sql')
    & (Join-Path $sqlRoot 'tests/kiem_tra_khoi_tao_va_xoa.ps1') -Repo $repoRoot
    $sql = [IO.File]::ReadAllText((Join-Path $sqlRoot 'tests/kiem_tra_ho_so_dat_thue.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
    $path = Join-Path $appRoot 'target/verify-negative.sql'
    [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
    Sql-File $path
    $config = "db.url=jdbc:sqlserver://localhost:1433;databaseName=$db;encrypt=true;trustServerCertificate=true`ndb.user=$login`ndb.password=$secret`n"
    [IO.File]::WriteAllText($configPath,$config,[Text.UTF8Encoding]::new($false))
    $arguments = @('-q',('-Dmaven.repo.local='+[IO.Path]::GetFullPath((Join-Path $repoRoot '../.maven-repository'))),'-Dapp.integration=true','-Dapp.db.config=target/database.verify.properties')
    if ($GiaoDien) { $arguments += '-Dapp.ui=true' }
    & ./mvnw.cmd @arguments test
    if ($LASTEXITCODE -ne 0) { throw 'Verification tests failed. See target/surefire-reports.' }
} finally {
    if ($created) { "ALTER DATABASE [$db] SET SINGLE_USER WITH ROLLBACK IMMEDIATE; DROP DATABASE [$db];" | & sqlcmd -S localhost -E -C -b }
    if ($loginCreated) { "DROP LOGIN [$login];" | & sqlcmd -S localhost -E -C -b }
    if ($configPath.StartsWith($appRoot+[IO.Path]::DirectorySeparatorChar) -and (Test-Path -LiteralPath $configPath)) { Remove-Item -LiteralPath $configPath }
    Pop-Location
}
