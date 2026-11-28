param([string]$Repo)
$ErrorActionPreference='Stop'
$appRoot = Join-Path $Repo 'OOP_QUAN_LY_THUE_XE/code'
$sqlRoot = Join-Path $Repo 'CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/SQL'
$db='QUAN_LY_THUE_XE_VERIFY_HOANG'
function Sql-Query([string]$query) {
    $output=& sqlcmd -S localhost -E -C -I -b -f 65001 -d $db -h -1 -W -Q ("SET NOCOUNT ON; "+$query)
    if ($LASTEXITCODE -ne 0) { throw 'Cleanup verification query failed' }
    return (($output | Where-Object { $_.Trim() }) -join "`n").Trim()
}
function Sql-Text([string]$sql,[bool]$ExpectFailure=$false) {
    $path=Join-Path $appRoot 'target/verify-cleanup.sql'
    [IO.File]::WriteAllText($path,$sql,[Text.UTF8Encoding]::new($false))
    $output=& sqlcmd -S localhost -E -C -I -b -f 65001 -d $db -i $path 2>&1
    $code=$LASTEXITCODE
    if ($ExpectFailure) {
        if ($code -eq 0 -or ($output -join "`n") -notmatch '51000') { throw 'Expected cleanup refusal was not observed' }
    } elseif ($code -ne 0) {
        throw ($output -join "`n")
    }
}
if ((Sql-Query 'SELECT DB_NAME()') -ne $db) { throw 'Only run cleanup checks on the verification database' }
$accounts=Sql-Query 'SELECT COUNT(*) FROM dbo.ACCOUNT'
$customers=Sql-Query 'SELECT COUNT(*) FROM dbo.CUSTOMER'
$employees=Sql-Query 'SELECT COUNT(*) FROM dbo.EMPLOYEE'
$locations=Sql-Query 'SELECT COUNT(*) FROM dbo.LOCATION'
$seed=[IO.File]::ReadAllText((Join-Path $sqlRoot '19_du_lieu_khoi_tao.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
Sql-Text $seed
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.VEHICLE') -ne '6') { throw 'Expected six initialized vehicles' }
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.PRICE_TIER') -ne '12') { throw 'Expected twelve price tiers' }
Sql-Text $seed $true
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.VEHICLE') -ne '6') { throw 'Rejected seed changed existing data' }

$vehicles=Sql-Query "SELECT STRING_AGG(CONVERT(VARCHAR(MAX),VehicleID),',') FROM dbo.VEHICLE"
$customerIDs=Sql-Query "SELECT STRING_AGG(CONVERT(VARCHAR(MAX),CustomerID),',') FROM dbo.CUSTOMER WHERE CCCD IN ('079200345671','079098456712','079199234568','079201567843')"
$driverIDs=Sql-Query "SELECT STRING_AGG(CONVERT(VARCHAR(MAX),EmployeeID),',') FROM dbo.DRIVER WHERE LicenseNumber IN ('790183645921','790206583714')"
$locationIDs=Sql-Query "SELECT LocationID FROM dbo.LOCATION WHERE LocationName=N'Thuê xe An Phát - Thủ Đức'"
$fixture=@'
DECLARE @customer BIGINT=(SELECT CustomerID FROM dbo.CUSTOMER WHERE CCCD='079200345671');
DECLARE @location BIGINT=(SELECT LocationID FROM dbo.LOCATION WHERE LocationName=N'Thuê xe An Phát - Thủ Đức');
INSERT dbo.BOOKING(CustomerID,PickupLocationID,PickupMethod,PickupAddressSnapshot,PickupContactName,PickupContactPhone,
    PlannedStart,PlannedEnd,RentalMode,Note)
VALUES(@customer,@location,'CUA_HANG',N'Địa chỉ kiểm thử',N'Khách kiểm thử',N'0900000000',
    DATEADD(DAY,2,SYSDATETIME()),DATEADD(DAY,3,SYSDATETIME()),'SELF_DRIVE',N'KT_CLEANUP_A'),
    (@customer,@location,'CUA_HANG',N'Địa chỉ kiểm thử',N'Khách kiểm thử',N'0900000000',
    DATEADD(DAY,4,SYSDATETIME()),DATEADD(DAY,5,SYSDATETIME()),'SELF_DRIVE',N'KT_CLEANUP_B');
INSERT dbo.BOOKING_DETAIL(BookingID,VehicleID,TierID,PlannedBilledDays,DailyRateSnapshot,VehicleAmountSnapshot,
    DriverSurchargePercentSnapshot,DriverAmountSnapshot,EarlyReturnRefundPercentSnapshot,LateHourlyFeeSnapshot)
SELECT b.BookingID,s.VehicleID,t.TierID,1,t.DailyRate,t.DailyRate,0,0,80,10000 FROM dbo.BOOKING b
CROSS JOIN dbo.PRICE_SCHEDULE s JOIN dbo.PRICE_TIER t ON t.ScheduleID=s.ScheduleID AND t.MinDays=1
WHERE b.Note IN (N'KT_CLEANUP_A',N'KT_CLEANUP_B');
'@
Sql-Text $fixture
$one=Sql-Query "SELECT BookingID FROM dbo.BOOKING WHERE Note=N'KT_CLEANUP_A'"
$both=Sql-Query "SELECT STRING_AGG(CONVERT(VARCHAR(MAX),BookingID),',') FROM dbo.BOOKING WHERE Note IN(N'KT_CLEANUP_A',N'KT_CLEANUP_B')"
$cleanup=[IO.File]::ReadAllText((Join-Path $sqlRoot 'tests/ho_tro/don_du_lieu_kiem_thu.sql')).Replace('USE QUAN_LY_THUE_XE;',"USE $db;")
$cleanup=$cleanup.Replace('$(VehicleIDs)',$vehicles).Replace('$(CustomerIDs)',$customerIDs).Replace('$(DriverIDs)',$driverIDs).Replace('$(LocationIDs)',$locationIDs)
Sql-Text ($cleanup.Replace('$(BookingIDs)',$one)) $true
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.VEHICLE') -ne '6') { throw 'Refused cleanup removed a vehicle' }
Sql-Text "UPDATE dbo.BOOKING SET BookingStatus='DA_HUY',ConfirmedAt=SYSDATETIME(),ConfirmedByEmployeeID=(SELECT MIN(EmployeeID) FROM dbo.OFFICE_EMPLOYEE) WHERE BookingID=$one;"
Sql-Text ($cleanup.Replace('$(BookingIDs)',$both)) $true
if ((Sql-Query "SELECT COUNT(*) FROM dbo.BOOKING WHERE BookingID=$one AND ConfirmedAt IS NOT NULL") -ne '1') { throw 'Confirmed history was changed' }
Sql-Text "UPDATE dbo.BOOKING SET BookingStatus='CHO_DUYET',ConfirmedAt=NULL,ConfirmedByEmployeeID=NULL WHERE BookingID=$one;"
Sql-Text "INSERT dbo.PAYMENT(BookingID,RecordedByEmployeeID,Direction,Purpose,PaymentMethod,Amount,OperationKey) SELECT $one,MIN(EmployeeID),'THU','COC','CASH',10000,NEWID() FROM dbo.OFFICE_EMPLOYEE;"
Sql-Text ($cleanup.Replace('$(BookingIDs)',$both)) $true
if ((Sql-Query "SELECT COUNT(*) FROM dbo.PAYMENT WHERE BookingID=$one") -ne '1') { throw 'Refused cleanup altered the payment' }
Sql-Text "DELETE dbo.PAYMENT WHERE BookingID=$one;"
Sql-Text ($cleanup.Replace('$(BookingIDs)',$both))
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.VEHICLE') -ne '0') { throw 'Initialized vehicles were not removed' }
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.PRICE_TIER') -ne '0') { throw 'Initialized prices were not removed' }
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.ACCOUNT') -ne $accounts) { throw 'Accounts were changed' }
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.CUSTOMER') -ne $customers) { throw 'Other customers were changed' }
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.EMPLOYEE') -ne $employees) { throw 'Other employees were changed' }
if ((Sql-Query 'SELECT COUNT(*) FROM dbo.LOCATION') -ne $locations) { throw 'Other locations were changed' }
Write-Output 'Khởi tạo và xóa: đúng số lượng, chặn nạp lặp, tham chiếu ngoài, lịch sử đã xác nhận, giao dịch tiền; giữ hồ sơ khác.'
