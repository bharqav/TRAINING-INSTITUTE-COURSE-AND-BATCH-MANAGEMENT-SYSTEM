export type Resource = 'courses' | 'trainers' | 'students' | 'batches' | 'enrolments';
export interface Entity { id?: number; [key: string]: any }
export interface Course extends Entity { courseCode:string; title:string; category:string; durationHours:number; fee:number; description?:string; active:boolean }
export interface Trainer extends Entity { trainerCode:string; fullName:string; email:string; phone:string; expertise?:string; active:boolean }
export interface Student extends Entity { studentCode:string; fullName:string; email:string; phone:string; qualification?:string; registrationDate:string; status:'Active'|'Inactive' }
export interface Batch extends Entity { batchCode:string; course:Course; trainer:Trainer; startDate:string; endDate:string; mode:string; capacity:number; status:string }
export interface Enrolment extends Entity { student:Student; batch:Batch; enrolmentDate:string; status:'Enrolled'|'Waitlisted'|'Completed'|'Withdrawn'; attendancePercentage?:number; attendance?:string; remarks?:string }
export interface ResourceMap { courses:Course; trainers:Trainer; students:Student; batches:Batch; enrolments:Enrolment }
export interface Field { key:string; label:string; type?:string; required?:boolean; options?:string[]; ref?:Resource; }
export type DataStore = Partial<Record<Resource, Entity[]>>;
