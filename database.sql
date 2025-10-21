-- 1. Create Database
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'aideepfake')
BEGIN
    CREATE DATABASE aideepfake;
END
GO

USE aideepfake;
GO

-- 2. Create Users Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='users' AND xtype='U')
BEGIN
    CREATE TABLE users (
        id INT IDENTITY(1,1) PRIMARY KEY,
        username VARCHAR(100) NOT NULL UNIQUE,
        password_hash VARCHAR(255) NOT NULL,
        created_at DATETIME DEFAULT GETDATE()
    );
END
GO

-- 3. Create Detection Results Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='detection_results' AND xtype='U')
BEGIN
    CREATE TABLE detection_results (
        id INT IDENTITY(1,1) PRIMARY KEY,
        user_id INT,
        file_name VARCHAR(255) NOT NULL,
        file_path VARCHAR(500) NOT NULL,
        result VARCHAR(100) NOT NULL,
        confidence_score FLOAT,
        analyzed_at DATETIME DEFAULT GETDATE(),
        CONSTRAINT FK_detection_user FOREIGN KEY (user_id) REFERENCES users(id)
    );
END
GO

-- 4. Create Audit Logs Table
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='audit_logs' AND xtype='U')
BEGIN
    CREATE TABLE audit_logs (
        id INT IDENTITY(1,1) PRIMARY KEY,
        user_id INT,
        action VARCHAR(100),
        details VARCHAR(MAX),
        log_time DATETIME DEFAULT GETDATE(),
        CONSTRAINT FK_audit_user FOREIGN KEY (user_id) REFERENCES users(id)
    );
END
GO

-- 5. Insert Test Admin User
IF NOT EXISTS (SELECT * FROM users WHERE username='admin')
BEGIN
    INSERT INTO users (username, password_hash) VALUES ('admin', '1234');
END
GO

-- 6. Insert Sample Detection Result
IF NOT EXISTS (SELECT * FROM detection_results WHERE id=1)
BEGIN
    INSERT INTO detection_results (user_id, file_name, file_path, result, confidence_score)
    VALUES (1, 'test_image.jpg', 'C:\path\to\test_image.jpg', 'Real', 0.95);
END
GO
