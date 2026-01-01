-- =========================
-- RESET DATABASE
-- =========================
USE master;
GO

IF DB_ID('LibraryDB') IS NOT NULL
BEGIN
    ALTER DATABASE LibraryDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE LibraryDB;
END
GO

CREATE DATABASE LibraryDB;
GO
USE LibraryDB;
GO

-- =========================
-- USERS
-- =========================
CREATE TABLE Users (
    username NVARCHAR(50) PRIMARY KEY,
    password NVARCHAR(50) NOT NULL,
    role NVARCHAR(20) NOT NULL
);

INSERT INTO Users VALUES ('admin', '123', 'Admin');

-- =========================
-- STUDENTS
-- =========================
CREATE TABLE Students (
    id NVARCHAR(10) PRIMARY KEY,   -- SV01
    name NVARCHAR(100),
    class NVARCHAR(20)
);

INSERT INTO Students VALUES
('SV01', N'Nguyễn Văn A', 'CNTT1'),
('SV02', N'Trần Thị B', 'CNTT2'),
('SV03', N'Lê Văn C', 'KTTM1');

-- =========================
-- BOOKS
-- =========================
CREATE TABLE Books (
    id NVARCHAR(10) PRIMARY KEY,   -- S01
    title NVARCHAR(200),
    author NVARCHAR(100),
    quantity INT CHECK (quantity >= 0)
);

INSERT INTO Books VALUES
('S01', N'Lập trình Java', N'Nguyễn Văn An', 3),
('S02', N'Cơ sở dữ liệu', N'Trần Văn Bình', 4),
('S03', N'Hệ điều hành', N'Phạm Văn Dũng', 2);

-- =========================
-- BORROW (ĐÃ SỬA)
-- =========================
CREATE TABLE Borrow (
    id INT IDENTITY PRIMARY KEY,

    studentId NVARCHAR(10) NOT NULL,
    bookId NVARCHAR(10) NOT NULL,

    borrowDate DATE NOT NULL DEFAULT GETDATE(),
    dueDate DATE NOT NULL,         -- 🔹 HẠN TRẢ
    returnDate DATE NULL,          -- 🔹 NGÀY TRẢ

    quantity INT CHECK (quantity > 0),

    CONSTRAINT FK_Borrow_Student
        FOREIGN KEY (studentId) REFERENCES Students(id),

    CONSTRAINT FK_Borrow_Book
        FOREIGN KEY (bookId) REFERENCES Books(id)
);
