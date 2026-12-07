package com.institute;
import java.util.*; import com.fasterxml.jackson.databind.JsonNode; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.dao.DataIntegrityViolationException; import jakarta.persistence.PersistenceException;
@RestController @RequestMapping("/api") @CrossOrigin(origins={"http://localhost:4200","http://127.0.0.1:4200"})
public class Api {
 private final InstituteService service; public Api(InstituteService service){this.service=service;}
 @GetMapping("/{resource}") public List<?> list(@PathVariable String resource){return service.list(resource);}
 @GetMapping("/{resource}/{id}") public Object get(@PathVariable String resource,@PathVariable Long id){return service.get(resource,id);}
 @PostMapping("/{resource}") public ResponseEntity<?> create(@PathVariable String resource,@RequestBody JsonNode input){return service.create(resource,input);}
 @PutMapping("/{resource}/{id}") public Object update(@PathVariable String resource,@PathVariable Long id,@RequestBody JsonNode input){return service.update(resource,id,input);}
 @DeleteMapping("/{resource}/{id}") public ResponseEntity<Void> delete(@PathVariable String resource,@PathVariable Long id){return service.delete(resource,id);}
 @ExceptionHandler(Exception.class) public ResponseEntity<Map<String,String>> error(Exception ex){int code=ex instanceof NoSuchElementException?404:ex instanceof IllegalArgumentException||ex instanceof DataIntegrityViolationException||ex instanceof PersistenceException?400:500;return ResponseEntity.status(code).body(Map.of("error",code==500?"Unexpected server error":ex instanceof DataIntegrityViolationException||ex instanceof PersistenceException?"Database constraint prevented this operation":String.valueOf(ex.getMessage())));}
}
