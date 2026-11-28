USE QUAN_LY_THUE_XE;
GO
SET NOCOUNT ON;
SET XACT_ABORT OFF;
BEGIN TRANSACTION;
DECLARE @id BIGINT,@rejected INT=0;
INSERT dbo.CUSTOMER(FullName,Phone) VALUES(N'CHECK ONLY',N'0900000000');
SET @id=SCOPE_IDENTITY();
BEGIN TRY
    UPDATE dbo.CUSTOMER SET CustomerStatus='SAI_TRANG_THAI' WHERE CustomerID=@id;
END TRY BEGIN CATCH
    IF ERROR_NUMBER()<>547 THROW;
    SET @rejected+=1;
END CATCH;
BEGIN TRY
    INSERT dbo.ACCOUNT(Username,PasswordHash,CustomerID,EmployeeID)
    VALUES('check_xor','pbkdf2-sha256$600000$invalid',NULL,NULL);
END TRY BEGIN CATCH
    IF ERROR_NUMBER()<>547 THROW;
    SET @rejected+=1;
END CATCH;
BEGIN TRY
    INSERT dbo.ACCOUNT(Username,PasswordHash,CustomerID)
    VALUES('check_fk','pbkdf2-sha256$600000$invalid',-1);
END TRY BEGIN CATCH
    IF ERROR_NUMBER()<>547 THROW;
    SET @rejected+=1;
END CATCH;
ROLLBACK;
IF @rejected<>3 THROW 51090,'Expected all invalid writes to fail.',1;
SELECT @rejected SoTruongHopSaiDaBiChan;
