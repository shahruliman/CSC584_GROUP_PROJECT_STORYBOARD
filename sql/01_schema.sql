CREATE TABLE ADMIN (
    admin_id      INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_admin PRIMARY KEY (admin_id),
    CONSTRAINT uq_admin_email UNIQUE (email)
);

CREATE TABLE CLUB (
    club_id     INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    club_name   VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    category    VARCHAR(50),
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_club PRIMARY KEY (club_id),
    CONSTRAINT uq_club_name UNIQUE (club_name)
);

CREATE TABLE VENUE (
    venue_id      INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    venue_name    VARCHAR(100) NOT NULL,
    capacity      INT NOT NULL,
    location_desc VARCHAR(200),
    CONSTRAINT pk_venue PRIMARY KEY (venue_id),
    CONSTRAINT uq_venue_name UNIQUE (venue_name),
    CONSTRAINT ck_venue_capacity CHECK (capacity > 0)
);

CREATE TABLE STUDENT (
    student_id    INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    student_no    VARCHAR(20) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    program       VARCHAR(50),
    phone         VARCHAR(20),
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_student PRIMARY KEY (student_id),
    CONSTRAINT uq_student_no UNIQUE (student_no),
    CONSTRAINT uq_student_email UNIQUE (email)
);

CREATE TABLE COMMITTEE (
    committee_id   INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    club_id        INT NOT NULL,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(100) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    position_title VARCHAR(50),
    created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_committee PRIMARY KEY (committee_id),
    CONSTRAINT uq_committee_email UNIQUE (email),
    CONSTRAINT fk_committee_club FOREIGN KEY (club_id) REFERENCES CLUB (club_id)
);

CREATE TABLE EVENT (
    event_id         INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    club_id          INT NOT NULL,
    venue_id         INT NOT NULL,
    created_by       INT NOT NULL,
    title            VARCHAR(150) NOT NULL,
    description      VARCHAR(1000),
    event_start      TIMESTAMP NOT NULL,
    event_end        TIMESTAMP NOT NULL,
    capacity         INT NOT NULL,
    seats_available  INT NOT NULL,
    status           VARCHAR(15) NOT NULL DEFAULT 'OPEN',
    waitlist_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_event PRIMARY KEY (event_id),
    CONSTRAINT fk_event_club    FOREIGN KEY (club_id)    REFERENCES CLUB (club_id),
    CONSTRAINT fk_event_venue   FOREIGN KEY (venue_id)   REFERENCES VENUE (venue_id),
    CONSTRAINT fk_event_creator FOREIGN KEY (created_by) REFERENCES COMMITTEE (committee_id),
    CONSTRAINT ck_event_capacity CHECK (capacity > 0),
    CONSTRAINT ck_event_seats    CHECK (seats_available >= 0),
    CONSTRAINT ck_event_status   CHECK (status IN ('DRAFT','OPEN','FULL','CANCELLED','COMPLETED'))
);

CREATE TABLE WAITLIST (
    waitlist_id     INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    event_id        INT NOT NULL,
    student_id      INT NOT NULL,
    queue_position  INT NOT NULL,
    waitlist_status VARCHAR(15) NOT NULL DEFAULT 'WAITING',
    joined_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    promoted_at     TIMESTAMP,
    CONSTRAINT pk_waitlist PRIMARY KEY (waitlist_id),
    CONSTRAINT fk_waitlist_event   FOREIGN KEY (event_id)   REFERENCES EVENT (event_id) ON DELETE CASCADE,
    CONSTRAINT fk_waitlist_student FOREIGN KEY (student_id) REFERENCES STUDENT (student_id),
    CONSTRAINT ck_waitlist_status CHECK (waitlist_status IN ('WAITING','PROMOTED','CANCELLED'))
);

CREATE TABLE REGISTRATION (
    registration_id INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    event_id        INT NOT NULL,
    student_id      INT NOT NULL,
    waitlist_id     INT,
    booking_status  VARCHAR(15) NOT NULL DEFAULT 'CONFIRMED',
    ticket_code     VARCHAR(20) NOT NULL,
    registered_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled_at    TIMESTAMP,
    CONSTRAINT pk_registration PRIMARY KEY (registration_id),
    CONSTRAINT uq_ticket_code UNIQUE (ticket_code),
    CONSTRAINT fk_reg_event   FOREIGN KEY (event_id)   REFERENCES EVENT (event_id) ON DELETE CASCADE,
    CONSTRAINT fk_reg_student FOREIGN KEY (student_id) REFERENCES STUDENT (student_id),
    CONSTRAINT ck_reg_status CHECK (booking_status IN ('CONFIRMED','CANCELLED'))
);

CREATE TABLE ATTENDANCE (
    attendance_id     INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    registration_id   INT NOT NULL,
    attendance_status VARCHAR(15) NOT NULL DEFAULT 'PENDING',
    marked_at         TIMESTAMP,
    marked_by         INT,
    CONSTRAINT pk_attendance PRIMARY KEY (attendance_id),
    CONSTRAINT uq_attendance_reg UNIQUE (registration_id),
    CONSTRAINT fk_att_reg    FOREIGN KEY (registration_id) REFERENCES REGISTRATION (registration_id) ON DELETE CASCADE,
    CONSTRAINT fk_att_marker FOREIGN KEY (marked_by)       REFERENCES COMMITTEE (committee_id),
    CONSTRAINT ck_att_status CHECK (attendance_status IN ('PENDING','ATTENDED','NO_SHOW'))
);