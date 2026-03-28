
-- 1. Bảng Khách hàng (Thêm Giới tính, Ngày sinh, Địa chỉ)
CREATE TABLE Customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    gender ENUM('Male', 'Female', 'Other') NOT NULL, -- Thêm giới tính
    dob DATE, -- Thêm ngày sinh để xác minh độ tuổi
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE,
    identity_number VARCHAR(20) NOT NULL UNIQUE, -- CCCD/Passport không được trùng
    nationality VARCHAR(50) DEFAULT 'Vietnam',
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Bảng Loại phòng
CREATE TABLE RoomTypes (
    room_type_id INT PRIMARY KEY AUTO_INCREMENT,
    type_name VARCHAR(50) NOT NULL UNIQUE,
    price_per_night DECIMAL(10,2) NOT NULL CHECK (price_per_night > 0), -- Giá phải dương
    max_people INT DEFAULT 2 CHECK (max_people > 0),
    description TEXT
);

-- 3. Bảng Phòng
CREATE TABLE Rooms (
    room_id INT PRIMARY KEY AUTO_INCREMENT,
    room_number VARCHAR(10) NOT NULL UNIQUE,
    room_type_id INT NOT NULL,
    floor INT CHECK (floor >= 0),
    status ENUM('available', 'occupied', 'cleaning', 'maintenance') DEFAULT 'available',
    FOREIGN KEY (room_type_id) REFERENCES RoomTypes(room_type_id) ON DELETE CASCADE
);

-- 4. Bảng Nhân viên (Thêm Giới tính, Lương, Trạng thái)
CREATE TABLE Employees (
    employee_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    gender ENUM('Male', 'Female', 'Other') NOT NULL,
    dob DATE,
    position VARCHAR(50),
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE,
    salary DECIMAL(10,2) CHECK (salary >= 0),
    hire_date DATE DEFAULT (CURRENT_DATE),
    manager_id INT, -- Khóa ngoại tự tham chiếu
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (manager_id) REFERENCES Employees(employee_id) ON DELETE SET NULL
);

-- 5. Bảng Đặt phòng (Thêm ràng buộc ngày Check-out > Check-in)
CREATE TABLE Bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    room_id INT NOT NULL,
    employee_id INT, -- NHÂN VIÊN TIẾP NHẬN ĐẶT PHÒNG
    check_in DATETIME NOT NULL,
    check_out DATETIME NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('booked', 'checked_in', 'checked_out', 'cancelled') DEFAULT 'booked',
    notes TEXT,
    CONSTRAINT chk_dates CHECK (check_out > check_in),
    FOREIGN KEY (customer_id) REFERENCES Customers(customer_id),
    FOREIGN KEY (room_id) REFERENCES Rooms(room_id),
    FOREIGN KEY (employee_id) REFERENCES Employees(employee_id) ON DELETE SET NULL
);

-- 6. Bảng Dịch vụ
CREATE TABLE Services (
    service_id INT PRIMARY KEY AUTO_INCREMENT,
    service_name VARCHAR(100) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    description TEXT,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    unit VARCHAR(20) -- Ví dụ: lượt, chai, đĩa...
);

-- 7. Bảng Sử dụng dịch vụ
CREATE TABLE ServiceUsage (
    usage_id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id INT NOT NULL,
    service_id INT NOT NULL,
    employee_id INT, -- NHÂN VIÊN PHỤC VỤ DỊCH VỤ
    quantity INT DEFAULT 1 CHECK (quantity > 0),
    used_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES Bookings(booking_id) ON DELETE CASCADE,
    FOREIGN KEY (service_id) REFERENCES Services(service_id),
    FOREIGN KEY (employee_id) REFERENCES Employees(employee_id) ON DELETE SET NULL
);

-- 8. Bảng Hóa đơn
CREATE TABLE Invoices (
    invoice_id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id INT NOT NULL UNIQUE,
    employee_id INT, -- NHÂN VIÊN XUẤT HÓA ĐƠN
    total_room_price DECIMAL(12,2) DEFAULT 0,
    total_service_price DECIMAL(12,2) DEFAULT 0,
    total_amount DECIMAL(12,2) AS (total_room_price + total_service_price),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_status ENUM('unpaid', 'paid', 'partially_paid') DEFAULT 'unpaid',
    FOREIGN KEY (booking_id) REFERENCES Bookings(booking_id),
    FOREIGN KEY (employee_id) REFERENCES Employees(employee_id) ON DELETE SET NULL
);

-- 9. Bảng Thanh toán
CREATE TABLE Payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    invoice_id INT NOT NULL,
    payment_method ENUM('cash', 'credit_card', 'bank_transfer', 'e-wallet') NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    amount DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    transaction_no VARCHAR(100), -- Mã giao dịch ngân hàng nếu có
    FOREIGN KEY (invoice_id) REFERENCES Invoices(invoice_id)
);

-- 10. Bảng Đánh giá từ khách hàng
CREATE TABLE Reviews (
    review_id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id INT NOT NULL UNIQUE, -- Mỗi lượt đặt phòng chỉ được đánh giá 1 lần
    customer_id INT NOT NULL,      -- Lưu ID khách để dễ truy vấn nhanh
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5), -- Điểm từ 1 đến 5 sao
    comment TEXT,                  -- Nội dung đánh giá
    review_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('hidden', 'visible') DEFAULT 'visible', -- Cho phép ẩn đánh giá tiêu cực/spam
    FOREIGN KEY (booking_id) REFERENCES Bookings(booking_id) ON DELETE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES Customers(customer_id) ON DELETE CASCADE
);