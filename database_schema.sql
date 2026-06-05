-- ============================================================
-- MedCare Pro — Health Assistance System v2.1
-- Database Schema with Sample Data
-- ============================================================
-- HOW TO USE:
--   1. Open MySQL Workbench
--   2. Open this file
--   3. Run it (Ctrl+Shift+Enter)
--   4. Launch the app and log in with: admin / admin123
-- ============================================================

DROP DATABASE IF EXISTS health_db;
CREATE DATABASE health_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE health_db;

-- ============================================================
-- TABLES
-- ============================================================

CREATE TABLE users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('PATIENT', 'DOCTOR', 'ADMIN') NOT NULL,
    email       VARCHAR(100) UNIQUE NOT NULL,
    phone       VARCHAR(20),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active   BOOLEAN DEFAULT TRUE
);

CREATE TABLE patients (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    user_id            INT NOT NULL,
    first_name         VARCHAR(50) NOT NULL,
    last_name          VARCHAR(50) NOT NULL,
    date_of_birth      DATE,
    gender             ENUM('MALE', 'FEMALE', 'OTHER'),
    blood_type         VARCHAR(5),
    address            TEXT,
    emergency_contact  VARCHAR(100),
    emergency_phone    VARCHAR(20),
    insurance_number   VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE specializations (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT
);

CREATE TABLE doctors (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    user_id            INT NOT NULL,
    first_name         VARCHAR(50) NOT NULL,
    last_name          VARCHAR(50) NOT NULL,
    specialization_id  INT,
    license_number     VARCHAR(50) UNIQUE NOT NULL,
    years_experience   INT DEFAULT 0,
    consultation_fee   DECIMAL(10,2) DEFAULT 0.00,
    bio                TEXT,
    FOREIGN KEY (user_id)           REFERENCES users(id)           ON DELETE CASCADE,
    FOREIGN KEY (specialization_id) REFERENCES specializations(id)
);

CREATE TABLE doctor_schedules (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    doctor_id    INT NOT NULL,
    day_of_week  ENUM('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY') NOT NULL,
    start_time   TIME NOT NULL,
    end_time     TIME NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
);

CREATE TABLE appointments (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    patient_id        INT NOT NULL,
    doctor_id         INT NOT NULL,
    appointment_date  DATE NOT NULL,
    appointment_time  TIME NOT NULL,
    duration_minutes  INT DEFAULT 30,
    status            ENUM('SCHEDULED','COMPLETED','CANCELLED','NO_SHOW') DEFAULT 'SCHEDULED',
    reason            TEXT,
    notes             TEXT,
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id),
    FOREIGN KEY (doctor_id)  REFERENCES doctors(id)
);

CREATE TABLE health_records (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    patient_id      INT NOT NULL,
    doctor_id       INT NOT NULL,
    appointment_id  INT,
    record_date     DATE NOT NULL,
    diagnosis       TEXT,
    symptoms        TEXT,
    treatment       TEXT,
    prescription    TEXT,
    blood_pressure  VARCHAR(20),
    heart_rate      INT,
    temperature     DECIMAL(4,1),
    weight          DECIMAL(5,2),
    height          DECIMAL(5,2),
    notes           TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id)     REFERENCES patients(id),
    FOREIGN KEY (doctor_id)      REFERENCES doctors(id),
    FOREIGN KEY (appointment_id) REFERENCES appointments(id)
);

CREATE TABLE notifications (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NOT NULL,
    title      VARCHAR(200) NOT NULL,
    message    TEXT NOT NULL,
    is_read    BOOLEAN DEFAULT FALSE,
    type       ENUM('APPOINTMENT_REMINDER','SYSTEM','INFO') DEFAULT 'INFO',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ── NEW in v2.1 ─────────────────────────────────────────────────────────────
-- Stores self-registration requests from the login screen.
-- Admin can approve/reject both PATIENT and DOCTOR requests.
-- Doctors can only approve PATIENT requests.
-- On approval: a user account + patient/doctor profile is created automatically.
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE registration_requests (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL,
    password     VARCHAR(255) NOT NULL,
    role         ENUM('PATIENT','DOCTOR') NOT NULL,
    email        VARCHAR(100) NOT NULL,
    phone        VARCHAR(20),
    first_name   VARCHAR(50)  NOT NULL,
    last_name    VARCHAR(50)  NOT NULL,
    extra_info   TEXT,
    -- For PATIENT: "gender=Male;bloodType=A+;address=123 Main St"
    -- For DOCTOR:  "specId=1;license=LIC-999;experience=5;bio=..."
    status       ENUM('PENDING','APPROVED','REJECTED') DEFAULT 'PENDING',
    reviewed_by  INT,
    reviewed_at  DATETIME,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL
);

-- ============================================================
-- SAMPLE DATA
-- ============================================================

-- ── Admin account ──────────────────────────────────────────
INSERT INTO users (username, password, role, email, phone) VALUES
('Fahdil', 'Fahdil@1', 'ADMIN', 'admin@medcare.com', '0000000000');

-- ── Specializations ────────────────────────────────────────
INSERT INTO specializations (name, description) VALUES
('General Practice', 'General medicine and primary care'),
('Cardiology',       'Heart and cardiovascular system'),
('Pediatrics',       'Medical care for children'),
('Orthopedics',      'Musculoskeletal system'),
('Dermatology',      'Skin conditions'),
('Neurology',        'Nervous system disorders'),
('Oncology',         'Cancer diagnosis and treatment'),
('Gynecology',       'Female reproductive health'),
('Psychiatry',       'Mental health and behavior'),
('Ophthalmology',    'Eye care and vision');

-- ── Doctor user accounts ───────────────────────────────────
INSERT INTO users (username, password, role, email, phone) VALUES
('dr.smith',    'doctor123', 'DOCTOR', 'dr.smith@medcare.com',    '1234567890'),
('dr.johnson',  'doctor123', 'DOCTOR', 'dr.johnson@medcare.com',  '1234567891'),
('dr.williams', 'doctor123', 'DOCTOR', 'dr.williams@medcare.com', '1234567892');

-- ── Doctor profiles ────────────────────────────────────────
INSERT INTO doctors (user_id, first_name, last_name, specialization_id, license_number, years_experience, consultation_fee, bio)
SELECT u.id, 'John',   'Smith',    2, 'LIC-001', 12, 200.00,
    'Senior cardiologist with 12 years of experience in cardiovascular medicine.'
FROM users u WHERE u.username = 'dr.smith';

INSERT INTO doctors (user_id, first_name, last_name, specialization_id, license_number, years_experience, consultation_fee, bio)
SELECT u.id, 'Emily',  'Johnson',  6, 'LIC-002',  8, 175.00,
    'Neurologist specializing in stroke and neurodegenerative diseases.'
FROM users u WHERE u.username = 'dr.johnson';

INSERT INTO doctors (user_id, first_name, last_name, specialization_id, license_number, years_experience, consultation_fee, bio)
SELECT u.id, 'Robert', 'Williams', 1, 'LIC-003', 15, 150.00,
    'General practitioner providing comprehensive primary care services.'
FROM users u WHERE u.username = 'dr.williams';

-- ── Doctor schedules ───────────────────────────────────────
-- Dr. Smith: Mon / Wed / Fri morning
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'MONDAY',    '08:00:00', '16:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.smith';
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'WEDNESDAY', '08:00:00', '16:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.smith';
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'FRIDAY',    '08:00:00', '12:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.smith';

-- Dr. Johnson: Tue / Thu
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'TUESDAY',   '09:00:00', '17:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.johnson';
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'THURSDAY',  '09:00:00', '17:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.johnson';

-- Dr. Williams: Mon–Fri
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'MONDAY',    '07:00:00', '15:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.williams';
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'TUESDAY',   '07:00:00', '15:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.williams';
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'WEDNESDAY', '07:00:00', '15:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.williams';
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'THURSDAY',  '07:00:00', '15:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.williams';
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time)
SELECT d.id, 'FRIDAY',    '07:00:00', '12:00:00' FROM doctors d JOIN users u ON d.user_id=u.id WHERE u.username='dr.williams';

-- ── Patient user accounts ──────────────────────────────────
INSERT INTO users (username, password, role, email, phone) VALUES
('patient1', 'patient123', 'PATIENT', 'patient1@email.com', '9876543210'),
('patient2', 'patient123', 'PATIENT', 'patient2@email.com', '9876543211'),
('patient3', 'patient123', 'PATIENT', 'patient3@email.com', '9876543212');

-- ── Patient profiles ───────────────────────────────────────
INSERT INTO patients (user_id, first_name, last_name, date_of_birth, gender, blood_type, address, emergency_contact, emergency_phone)
SELECT u.id, 'Alice',   'Johnson', '1990-05-15', 'FEMALE', 'A+', '123 Main St, City', 'Bob Johnson', '555-0101'
FROM users u WHERE u.username = 'patient1';

INSERT INTO patients (user_id, first_name, last_name, date_of_birth, gender, blood_type, address, emergency_contact, emergency_phone)
SELECT u.id, 'Michael', 'Brown',   '1985-03-22', 'MALE',   'O-', '456 Oak Ave, Town', 'Sarah Brown', '555-0202'
FROM users u WHERE u.username = 'patient2';

INSERT INTO patients (user_id, first_name, last_name, date_of_birth, gender, blood_type, address, emergency_contact, emergency_phone)
SELECT u.id, 'Emma',    'Davis',   '1995-11-08', 'FEMALE', 'B+', '789 Pine Rd, City', 'James Davis', '555-0303'
FROM users u WHERE u.username = 'patient3';

-- ── Sample appointments ────────────────────────────────────
INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, duration_minutes, status, reason)
SELECT p.id, d.id, CURDATE() + INTERVAL 1 DAY, '10:00:00', 30, 'SCHEDULED', 'Annual cardiac checkup'
FROM patients p JOIN users pu ON p.user_id = pu.id,
     doctors  d JOIN users du ON d.user_id = du.id
WHERE pu.username = 'patient1' AND du.username = 'dr.smith';

INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, duration_minutes, status, reason)
SELECT p.id, d.id, CURDATE() + INTERVAL 2 DAY, '14:00:00', 45, 'SCHEDULED', 'Follow-up neurological exam'
FROM patients p JOIN users pu ON p.user_id = pu.id,
     doctors  d JOIN users du ON d.user_id = du.id
WHERE pu.username = 'patient2' AND du.username = 'dr.johnson';

INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, duration_minutes, status, reason)
SELECT p.id, d.id, CURDATE() - INTERVAL 3 DAY, '09:00:00', 30, 'COMPLETED', 'General health checkup'
FROM patients p JOIN users pu ON p.user_id = pu.id,
     doctors  d JOIN users du ON d.user_id = du.id
WHERE pu.username = 'patient3' AND du.username = 'dr.williams';

-- ── Sample health record ───────────────────────────────────
INSERT INTO health_records (patient_id, doctor_id, record_date, diagnosis, symptoms, treatment,
    prescription, blood_pressure, heart_rate, temperature, weight, height, notes)
SELECT p.id, d.id, CURDATE() - INTERVAL 3 DAY,
    'Mild hypertension',
    'Elevated blood pressure, mild headaches',
    'Lifestyle modification, low-sodium diet, regular exercise',
    'Amlodipine 5mg daily',
    '145/90', 78, 37.2, 72.5, 170.0,
    'Patient advised to reduce sodium intake and monitor BP at home.'
FROM patients p JOIN users pu ON p.user_id = pu.id,
     doctors  d JOIN users du ON d.user_id = du.id
WHERE pu.username = 'patient3' AND du.username = 'dr.williams';

-- ── System notification ────────────────────────────────────
INSERT INTO notifications (user_id, title, message, type)
SELECT id,
    'Welcome to MedCare Pro v2.1',
    'System is running. Appointment reminders and voice announcements are active. Self-registration is now available.',
    'SYSTEM'
FROM users WHERE username = 'Fahdil';

-- ── Sample pending registration request ───────────────────
-- (So you can see how the approval page looks right away)
INSERT INTO registration_requests (username, password, role, email, phone, first_name, last_name, extra_info, status)
VALUES (
    'new.patient',
    'pass1234',
    'PATIENT',
    'newpatient@email.com',
    '5550001111',
    'Grace',
    'Mbeki',
    'gender=Female;bloodType=O+;address=12 Rue de la Paix, Yaoundé',
    'PENDING'
);

INSERT INTO registration_requests (username, password, role, email, phone, first_name, last_name, extra_info, status)
VALUES (
    'dr.newdoc',
    'pass1234',
    'DOCTOR',
    'newdoctor@email.com',
    '5550002222',
    'Samuel',
    'Nkolo',
    'specId=3;license=LIC-NEW-001;experience=4;bio=Pediatrician with 4 years experience in community health.',
    'PENDING'
);

-- ============================================================
SELECT 'MedCare Pro v2.1 database setup complete!' AS status;
SELECT 'Admin login → username: Fahdil   password: Fahdil@1'  AS credentials;
-- ============================================================
