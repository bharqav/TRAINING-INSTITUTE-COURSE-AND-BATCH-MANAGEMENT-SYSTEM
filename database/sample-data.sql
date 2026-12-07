USE training_institute;
INSERT INTO course(course_code,title,category,duration_hours,fee,description,active) VALUES ('CRS-JAVA','Java foundations','Technology',60,9500,'Core programming and practical exercises',TRUE);
INSERT INTO trainer(trainer_code,full_name,email,phone,expertise,active) VALUES ('TRN-001','Asha Menon','asha@example.com','9876543210','Java',TRUE);
INSERT INTO student(student_code,full_name,email,phone,qualification,registration_date,status) VALUES ('STU-001','Ravi Kumar','ravi@example.com','9876543211','Graduate',CURRENT_DATE,'Active');
INSERT INTO batch(batch_code,course_id,trainer_id,start_date,end_date,mode,capacity,status) SELECT 'BAT-001',c.id,t.id,CURRENT_DATE,DATE_ADD(CURRENT_DATE,INTERVAL 90 DAY),'Classroom',20,'Scheduled' FROM course c JOIN trainer t WHERE c.course_code='CRS-JAVA' AND t.trainer_code='TRN-001';
INSERT INTO enrolment(student_id,batch_id,enrolment_date,status,attendance_percentage,attendance) SELECT s.id,b.id,CURRENT_DATE,'Enrolled',0,'[]' FROM student s JOIN batch b WHERE s.student_code='STU-001' AND b.batch_code='BAT-001';
