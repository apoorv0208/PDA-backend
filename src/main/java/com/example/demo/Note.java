package com.example.demo;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Entity
@Table(name = "admin_notes")
public class Note {
 
 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;
 
 @Column(columnDefinition = "TEXT")
 private String content;
 
 private LocalDateTime createdAt;
 
 private LocalDateTime updatedAt;
 
 @PrePersist
 protected void onCreate() {
     this.createdAt = LocalDateTime.now();
     this.updatedAt = this.createdAt;
 }
 
 @PreUpdate
 protected void onUpdate() {
     this.updatedAt = LocalDateTime.now();
 }

 // Getters and setters
 public Long getId() {
     return id;
 }
 
 public void setId(Long id) {
     this.id = id;
 }
 
 public String getContent() {
     return content;
 }
 
 public void setContent(String content) {
     this.content = content;
 }
 
 public LocalDateTime getCreatedAt() {
     return createdAt;
 }
 
 public void setCreatedAt(LocalDateTime createdAt) {
     this.createdAt = createdAt;
 }
 
 public LocalDateTime getUpdatedAt() {
     return updatedAt;
 }
 
 public void setUpdatedAt(LocalDateTime updatedAt) {
     this.updatedAt = updatedAt;
 }
}




@Repository
interface NoteRepository extends JpaRepository<Note, Long> {
 List<Note> findAllByOrderByCreatedAtDesc();
}




@Service
class NoteService {
 
 private final NoteRepository noteRepository;
 
 @Autowired
 public NoteService(NoteRepository noteRepository) {
     this.noteRepository = noteRepository;
 }
 
 public List<Note> getAllNotes() {
     return noteRepository.findAllByOrderByCreatedAtDesc();
 }
 
 public Note createNote(Note note) {
     return noteRepository.save(note);
 }
 
 public Optional<Note> updateNote(Long id, String content) {
     Optional<Note> noteOptional = noteRepository.findById(id);
     
     if (noteOptional.isPresent()) {
         Note note = noteOptional.get();
         note.setContent(content);
         return Optional.of(noteRepository.save(note));
     }
     
     return Optional.empty();
 }
 
 public boolean deleteNote(Long id) {
     if (noteRepository.existsById(id)) {
         noteRepository.deleteById(id);
         return true;
     }
     return false;
 }
 
 public Optional<Note> getNoteById(Long id) {
     return noteRepository.findById(id);
 }
}


@RestController
@RequestMapping("/api/notes")
class NoteController {
 
 private final NoteService noteService;
 
 @Autowired
 public NoteController(NoteService noteService) {
     this.noteService = noteService;
 }
 
 @GetMapping
 public ResponseEntity<List<Note>> getAllNotes() {
     return ResponseEntity.ok(noteService.getAllNotes());
 }
 
 @GetMapping("/{id}")
 public ResponseEntity<Note> getNoteById(@PathVariable Long id) {
     Optional<Note> note = noteService.getNoteById(id);
     return note.map(ResponseEntity::ok)
               .orElse(ResponseEntity.notFound().build());
 }
 
 @PostMapping
 @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<Note> createNote(@RequestBody Map<String, String> payload) {
     Note note = new Note();
     note.setContent(payload.get("content"));
     Note savedNote = noteService.createNote(note);
     return new ResponseEntity<>(savedNote, HttpStatus.CREATED);
 }
 
 @PutMapping("/{id}")
 @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<Note> updateNote(
         @PathVariable Long id,
         @RequestBody Map<String, String> payload) {
     
     Optional<Note> updatedNote = noteService.updateNote(id, payload.get("content"));
     return updatedNote.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
 }
 
 @DeleteMapping("/{id}")
 @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<?> deleteNote(@PathVariable Long id) {
     boolean deleted = noteService.deleteNote(id);
     
     if (deleted) {
         return ResponseEntity.noContent().build();
     } else {
         Map<String, String> response = new HashMap<>();
         response.put("message", "Note not found");
         return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
     }
 }
}
