package com.institute;
import com.fasterxml.jackson.databind.*; import org.junit.jupiter.api.Test; import org.springframework.beans.factory.annotation.Autowired; import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc; import org.springframework.boot.test.context.SpringBootTest; import org.springframework.http.MediaType; import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*; import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc class WorkflowTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 JsonNode create(String resource,String body)throws Exception {String s=mvc.perform(post("/api/"+resource).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();return json.readTree(s);}
 @Test void workflow() throws Exception {
  long course=create("courses","{\"courseCode\":\"C1\",\"title\":\"Java\",\"category\":\"IT\",\"durationHours\":30,\"fee\":100,\"active\":true}").path("id").asLong();
  long trainer=create("trainers","{\"trainerCode\":\"T1\",\"fullName\":\"Trainer\",\"email\":\"trainer@example.com\",\"phone\":\"9876543210\",\"active\":true}").path("id").asLong();
  long student=create("students","{\"studentCode\":\"S1\",\"fullName\":\"Student One\",\"email\":\"one@example.com\",\"phone\":\"9876543210\",\"registrationDate\":\"2026-01-01\",\"status\":\"Active\"}").path("id").asLong();
  long student2=create("students","{\"studentCode\":\"S2\",\"fullName\":\"Student Two\",\"email\":\"two@example.com\",\"phone\":\"9876543210\",\"registrationDate\":\"2026-01-01\",\"status\":\"Active\"}").path("id").asLong();
  String batch="{\"batchCode\":\"B1\",\"course\":{\"id\":"+course+"},\"trainer\":{\"id\":"+trainer+"},\"startDate\":\"2026-01-01\",\"endDate\":\"2026-12-31\",\"mode\":\"Classroom\",\"capacity\":1,\"status\":\"Running\"}";
  long bid=create("batches",batch).path("id").asLong();
  String enrol="{\"student\":{\"id\":"+student+"},\"batch\":{\"id\":"+bid+"},\"enrolmentDate\":\"2026-01-01\",\"status\":\"Enrolled\",\"attendance\":\"[]\"}";
  long eid=create("enrolments",enrol).path("id").asLong();
  String attended=enrol.replace("[]","[{\\\"date\\\":\\\"2026-02-01\\\",\\\"status\\\":\\\"Present\\\"},{\\\"date\\\":\\\"2026-02-02\\\",\\\"status\\\":\\\"Absent\\\"}]");
  mvc.perform(put("/api/enrolments/"+eid).contentType(MediaType.APPLICATION_JSON).content(attended)).andExpect(status().isOk()).andExpect(jsonPath("$.attendancePercentage").value(50.0));
  mvc.perform(post("/api/enrolments").contentType(MediaType.APPLICATION_JSON).content(enrol)).andExpect(status().isBadRequest());
  String full=enrol.replace("\"student\":{\"id\":"+student+"}", "\"student\":{\"id\":"+student2+"}");
  mvc.perform(post("/api/enrolments").contentType(MediaType.APPLICATION_JSON).content(full)).andExpect(status().isBadRequest());
  mvc.perform(delete("/api/batches/"+bid)).andExpect(status().isBadRequest());
  mvc.perform(put("/api/enrolments/"+eid).contentType(MediaType.APPLICATION_JSON).content(enrol.replace("Enrolled","Withdrawn"))).andExpect(status().isOk());
  create("enrolments",full);
  mvc.perform(get("/api/batches/"+bid)).andExpect(status().isOk()).andExpect(jsonPath("$.capacity").value(1));
  mvc.perform(put("/api/batches/"+bid).contentType(MediaType.APPLICATION_JSON).content(batch.replace("2026-12-31","2026-11-30"))).andExpect(status().isOk()).andExpect(jsonPath("$.endDate").value("2026-11-30"));
  mvc.perform(delete("/api/enrolments/"+eid)).andExpect(status().isNoContent());
  mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
 }
}
