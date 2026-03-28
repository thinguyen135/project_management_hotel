USE HOTEL_MANAGEMENT;

-- 1. Customers
INSERT INTO Customers (full_name, gender, dob, phone, email, identity_number, nationality, address)
VALUES
('Nguyen Van A','Male','1998-05-12','0901111111','vana@gmail.com','123456789','Vietnam','Ho Chi Minh'),
('Tran Thi B','Female','1995-09-20','0902222222','thib@gmail.com','987654321','Vietnam','Ha Noi'),
('Le Van C','Male','2000-01-10','0903333333','vanc@gmail.com','456123789','Vietnam','Da Nang'),
('Pham Thi D','Female','1997-07-15','0904444444','thid@gmail.com','789456123','Vietnam','Can Tho'),
('John Smith','Male','1988-03-22','0905555555','johnsmith@gmail.com','AA998877','USA','New York');

-- 2. RoomTypes
INSERT INTO RoomTypes (type_name, price_per_night, max_people, description)
VALUES
('Single',500000,1,'Room for one person'),
('Double',800000,2,'Room for two people'),
('Twin',850000,2,'Two separate beds'),
('Family',1200000,4,'Family room'),
('VIP',2000000,2,'Luxury VIP room');

-- 3. Employees
INSERT INTO Employees (full_name, gender, dob, position, phone, email, salary)
VALUES
('Nguyen Manager','Male','1985-05-10','Manager','0910000001','manager@gmail.com',20000000),
('Tran Reception','Female','1992-03-12','Receptionist','0910000002','reception1@gmail.com',12000000),
('Le Reception','Female','1995-07-22','Receptionist','0910000003','reception2@gmail.com',12000000),
('Pham Service','Male','1997-11-05','Service Staff','0910000004','service@gmail.com',10000000),
('Do Accountant','Female','1990-08-18','Accountant','0910000005','account@gmail.com',15000000);

-- 4. Rooms
INSERT INTO Rooms (room_number, room_type_id, floor, status)
VALUES
('101',1,1,'available'),
('102',2,1,'occupied'),
('201',3,2,'available'),
('301',4,3,'cleaning'),
('401',5,4,'maintenance');

-- 5. Services
INSERT INTO Services (service_name, description, price, unit)
VALUES
('Breakfast','Morning buffet',100000,'meal'),
('Laundry','Clothes washing',50000,'kg'),
('Airport Pickup','Transport from airport',300000,'trip'),
('Mini Bar','Drinks in room',70000,'item'),
('Spa','Relaxation service',500000,'session');

-- 6. Bookings
INSERT INTO Bookings (customer_id, room_id, employee_id, check_in, check_out, status)
VALUES
(1,1,2,'2026-04-01 14:00:00','2026-04-03 12:00:00','checked_in'),
(2,2,2,'2026-04-02 14:00:00','2026-04-05 12:00:00','booked'),
(3,3,3,'2026-04-03 14:00:00','2026-04-04 12:00:00','checked_out'),
(4,4,3,'2026-04-04 14:00:00','2026-04-06 12:00:00','booked'),
(5,5,2,'2026-04-05 14:00:00','2026-04-07 12:00:00','booked');

-- 7. ServiceUsage
INSERT INTO ServiceUsage (booking_id, service_id, employee_id, quantity)
VALUES
(1,1,4,2),
(1,2,4,3),
(2,3,4,1),
(3,4,4,2),
(4,5,4,1);

-- 8. Invoices
INSERT INTO Invoices (booking_id, employee_id, total_room_price, total_service_price, payment_status)
VALUES
(1,5,1000000,200000,'paid'),
(2,5,2400000,300000,'unpaid'),
(3,5,850000,140000,'paid'),
(4,5,2400000,500000,'partially_paid'),
(5,5,4000000,0,'unpaid');

-- 9. Payments
INSERT INTO Payments (invoice_id, payment_method, amount, transaction_no)
VALUES
(1,'cash',1200000,'TXN001'),
(3,'credit_card',990000,'TXN002'),
(4,'bank_transfer',1000000,'TXN003'),
(4,'cash',500000,'TXN004'),
(2,'e-wallet',500000,'TXN005');

-- 10. Reviews
INSERT INTO Reviews (booking_id, customer_id, rating, comment)
VALUES
(1,1,5,'Excellent service'),
(3,3,4,'Good room and staff'),
(2,2,3,'Average experience'),
(4,4,5,'Very comfortable stay'),
(5,5,4,'Nice hotel');