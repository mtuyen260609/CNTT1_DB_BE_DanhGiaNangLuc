-- F1. Lệnh CREATE TABLE promotions (xem đề). Chỉ tạo bảng promotions, không sửa bảng có sẵn.
CREATE TABLE enrollments(
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    code              varchar(20)    NOT NULL UNIQUE ,
    discount_percent  BIGINT    NOT NULL,
    movie_id          INT,
    valid_form        DATE NOT NULL ,
    valid_to          DATE NOT NULL ,
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_enr_student FOREIGN KEY (student_id)
        REFERENCES students (id),
    CONSTRAINT ck_enr_score CHECK (score BETWEEN 0 AND 10),
    CONSTRAINT uq_enr UNIQUE (student_id, course_id)
);