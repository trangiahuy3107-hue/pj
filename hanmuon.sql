USE LibraryDB;
GO

-- Thêm cột dueDate nếu CHƯA tồn tại
IF NOT EXISTS (
    SELECT *
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_NAME = 'Borrow'
      AND COLUMN_NAME = 'dueDate'
)
BEGIN
    ALTER TABLE Borrow
    ADD dueDate DATETIME;
END
GO
