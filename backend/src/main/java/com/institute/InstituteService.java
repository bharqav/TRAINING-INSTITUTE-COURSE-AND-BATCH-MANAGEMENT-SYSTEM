package com.institute;
import java.util.*; import java.math.*; import java.time.*; import jakarta.persistence.*; import jakarta.validation.*; import org.springframework.http.*; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.bind.annotation.*; import org.springframework.dao.DataIntegrityViolationException; import com.fasterxml.jackson.databind.*;
@org.springframework.stereotype.Service
public class InstituteService {
 @PersistenceContext EntityManager em; private final Validator validator; private final ObjectMapper json;
 private final Map<String,org.springframework.data.jpa.repository.JpaRepository<?,Long>> repositories;
 public InstituteService(Validator validator,ObjectMapper json,CourseRepository courses,TrainerRepository trainers,StudentRepository students,BatchRepository batches,EnrolmentRepository enrolments){this.validator=validator;this.json=json;this.repositories=Map.of("courses",courses,"trainers",trainers,"students",students,"batches",batches,"enrolments",enrolments);}
 private Class<?> type(String resource){return switch(resource){case "courses"->Course.class;case "trainers"->Trainer.class;case "students"->Student.class;case "batches"->Batch.class;case "enrolments"->Enrolment.class;default->throw new NoSuchElementException("Unknown resource");};}
 @Transactional(readOnly=true) public List<?> list(String resource){type(resource); return repositories.get(resource).findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,"id"));}
 @Transactional(readOnly=true) public Object get(String resource,Long id){return find(type(resource),id);}
 private <T> T find(Class<T> t,Long id){T value=id==null?null:em.find(t,id);if(value==null)throw new NoSuchElementException(t.getSimpleName()+" not found");return value;}
 private long count(String q,Object... params){var query=em.createQuery(q,Long.class);for(int i=0;i<params.length;i++)query.setParameter(i+1,params[i]);return query.getSingleResult();}
 private long lockedEnrolmentCount(String q,Object... params){var query=em.createQuery(q,Enrolment.class).setLockMode(LockModeType.PESSIMISTIC_WRITE);for(int i=0;i<params.length;i++)query.setParameter(i+1,params[i]);return query.getResultList().size();}
 private void validate(Object obj){var errors=validator.validate(obj);if(!errors.isEmpty()) throw new IllegalArgumentException(errors.stream().map(e->e.getPropertyPath()+": "+e.getMessage()).sorted().reduce((a,b)->a+"; "+b).orElse("Invalid input"));}
 private void rules(Object obj,Long id){
  if(obj instanceof Student s && !Set.of("Active","Inactive").contains(s.status))throw new IllegalArgumentException("Invalid student status");
  if(obj instanceof Batch b){
   b.course=find(Course.class,b.course==null?null:b.course.id);b.trainer=find(Trainer.class,b.trainer==null?null:b.trainer.id);
   if(b.startDate.isAfter(b.endDate))throw new IllegalArgumentException("End date must not precede start date");
   if(!Set.of("Scheduled","Running","Completed","Cancelled").contains(b.status))throw new IllegalArgumentException("Invalid batch status");
   if(!b.course.active||!b.trainer.active)throw new IllegalArgumentException("Course and trainer must be active");
   if(id!=null){em.lock(find(Batch.class,id),LockModeType.PESSIMISTIC_WRITE);if(lockedEnrolmentCount("select e from Enrolment e where e.batch.id=?1 and e.status='Enrolled'",id)>b.capacity)throw new IllegalArgumentException("Capacity cannot be below current enrolment");}
  }
  if(obj instanceof Enrolment e){
   e.student=find(Student.class,e.student==null?null:e.student.id); e.batch=find(Batch.class,e.batch==null?null:e.batch.id);em.lock(e.batch,LockModeType.PESSIMISTIC_WRITE);
   if(!Set.of("Enrolled","Waitlisted","Completed","Withdrawn").contains(e.status))throw new IllegalArgumentException("Invalid enrolment status");
   if(Set.of("Enrolled","Waitlisted").contains(e.status) && lockedEnrolmentCount("select e from Enrolment e where e.student.id=?1 and e.batch.id=?2 and e.status in ('Enrolled','Waitlisted') and e.id<>?3",e.student.id,e.batch.id,id==null?-1L:id)>0)throw new IllegalArgumentException("Student already has an active enrolment in this batch");
   if(e.status.equals("Enrolled")){
    if(!e.student.status.equals("Active")||e.batch.status.equals("Cancelled")||e.batch.status.equals("Completed"))throw new IllegalArgumentException("Student and batch must be active");
    if(lockedEnrolmentCount("select e from Enrolment e where e.batch.id=?1 and e.status='Enrolled' and e.id<>?2",e.batch.id,id==null?-1L:id)>=e.batch.capacity)throw new IllegalArgumentException("Batch is full");
   }
   try {var rows=json.readTree(e.attendance==null?"[]":e.attendance);if(!rows.isArray())throw new IllegalArgumentException("Attendance must be an array");int present=0,total=0;Set<String> dates=new HashSet<>();for(var row:rows){String date=row.path("date").asText();LocalDate d=LocalDate.parse(date);String state=row.path("status").asText();if(!Set.of("Present","Absent").contains(state)||!dates.add(date)||d.isBefore(e.batch.startDate)||d.isAfter(e.batch.endDate))throw new IllegalArgumentException("Invalid or duplicate attendance date/status");total++;if(state.equals("Present"))present++;}e.attendancePercentage=total==0?BigDecimal.ZERO:BigDecimal.valueOf(present*100.0/total).setScale(2,RoundingMode.HALF_UP);
   }catch(IllegalArgumentException ex){throw ex;}catch(Exception ex){throw new IllegalArgumentException("Invalid attendance JSON");}
  }
 }
 @Transactional public ResponseEntity<?> create(String resource,JsonNode input){Object obj=json.convertValue(input,type(resource));try{obj.getClass().getField("id").set(obj,null);}catch(Exception ex){throw new IllegalArgumentException("Invalid record");}validate(obj);rules(obj,null);em.persist(obj);em.flush();return ResponseEntity.status(201).body(obj);}
 @Transactional public Object update(String resource,Long id,JsonNode input){Class<?> t=type(resource);find(t,id);Object obj=json.convertValue(input,t);try{t.getField("id").set(obj,id);}catch(Exception ex){throw new IllegalArgumentException("Invalid record");}validate(obj);rules(obj,id);Object saved=em.merge(obj);em.flush();return saved;}
 @Transactional public ResponseEntity<Void> delete(String resource,Long id){Class<?> t=type(resource);Object obj=find(t,id);
 if((obj instanceof Course && count("select count(b) from Batch b where b.course.id=?1",id)>0)||(obj instanceof Trainer && count("select count(b) from Batch b where b.trainer.id=?1",id)>0)||(obj instanceof Student && count("select count(e) from Enrolment e where e.student.id=?1",id)>0)||(obj instanceof Batch && count("select count(e) from Enrolment e where e.batch.id=?1",id)>0))throw new IllegalArgumentException("Record has dependent records; deactivate or cancel it instead");
 em.remove(obj);em.flush();return ResponseEntity.noContent().build();}
}
