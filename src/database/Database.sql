DROP DATABASE bookingroom_db;
CREATE DATABASE IF NOT EXISTS bookingroom_db;
USE bookingroom_db;

-- 1. Bảng người dùng (Bao gồm Admin, Employee, Support Staff)
CREATE TABLE users (
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(50) UNIQUE NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       full_name VARCHAR(100) NOT NULL,
                       role ENUM('ADMIN', 'EMPLOYEE', 'SUPPORT') NOT NULL,
                       phone VARCHAR(15),
                       department VARCHAR(50),
                       status BOOLEAN DEFAULT TRUE
);

-- 2. Bảng Phòng họp
CREATE TABLE rooms (
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       room_name VARCHAR(100) UNIQUE NOT NULL,
                       capacity INT NOT NULL,
                       location VARCHAR(255),
                       fixed_equipment TEXT,
                       is_active BOOLEAN DEFAULT TRUE
);

-- 3. Bảng Thiết bị di động (Cho mượn thêm)
CREATE TABLE equipments (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            equipment_name VARCHAR(100) UNIQUE NOT NULL,
                            total_qty INT NOT NULL,
                            available_qty INT NOT NULL,
                            status ENUM('GOOD', 'MAINTENANCE', 'BROKEN') DEFAULT 'GOOD'
);

-- 4. Bảng Dịch vụ đi kèm (Nước uống, tea break...)
CREATE TABLE services (
                          id INT AUTO_INCREMENT PRIMARY KEY,
                          service_name VARCHAR(100) UNIQUE NOT NULL,
                          unit_price DOUBLE NOT NULL
);

-- 5. Bảng Đặt phòng (Booking) - Core của hệ thống
CREATE TABLE bookings (
                          id INT AUTO_INCREMENT PRIMARY KEY,
                          employee_id INT NOT NULL,
                          room_id INT NOT NULL,
                          support_staff_id INT,
                          start_time DATETIME NOT NULL,
                          end_time DATETIME NOT NULL,
                          status ENUM('PENDING', 'APPROVED', 'REJECTED', 'PREPARING', 'READY', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
                          created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                          FOREIGN KEY (employee_id) REFERENCES users(id),
                          FOREIGN KEY (room_id) REFERENCES rooms(id),
                          FOREIGN KEY (support_staff_id) REFERENCES users(id)
);

-- 6. Bảng chi tiết Thiết bị được mượn trong Booking
CREATE TABLE booking_equipments (
                                    booking_id INT NOT NULL,
                                    equipment_id INT NOT NULL,
                                    quantity INT NOT NULL,
                                    PRIMARY KEY (booking_id, equipment_id),
                                    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
                                    FOREIGN KEY (equipment_id) REFERENCES equipments(id)
);

-- 7. Bảng chi tiết Dịch vụ kèm theo trong Booking
CREATE TABLE booking_services (
                                  booking_id INT NOT NULL,
                                  service_id INT NOT NULL,
                                  quantity INT NOT NULL,
                                  total_price DOUBLE NOT NULL,
                                  PRIMARY KEY (booking_id, service_id),
                                  FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
                                  FOREIGN KEY (service_id) REFERENCES services(id)
);

-- 8. Bảng Đánh giá
CREATE TABLE feedbacks (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           booking_id INT NOT NULL UNIQUE,
                           rating INT CHECK (rating >= 1 AND rating <= 5),
                           comment TEXT,
                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                           FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

-- 9. Bảng Thông báo
CREATE TABLE notifications (
                               id INT AUTO_INCREMENT PRIMARY KEY,
                               user_id INT NOT NULL,
                               message VARCHAR(255) NOT NULL,
                               is_read BOOLEAN DEFAULT FALSE,
                               created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (user_id) REFERENCES users(id)
);