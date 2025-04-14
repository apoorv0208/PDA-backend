package com.example.demo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

class ReportDTO 
{
    private Integer id;
    private String reportName;
    private LocalDateTime uploadedAt;

    public ReportDTO() {
    }

    public ReportDTO(Integer id, String reportName, LocalDateTime uploadedAt) {
        this.id = id;
        this.reportName = reportName;
        this.uploadedAt = uploadedAt;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}

@RestController
@RequestMapping("/api/admin-reports")
public class AdminreportController {

	private final AdminReportService reportService;

    @Autowired
    public AdminreportController(AdminReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<ReportDTO> uploadReport(
            @RequestParam("reportName") String reportName,
            @RequestParam("file") MultipartFile file) {
        try {
            ReportDTO savedReport = reportService.saveReport(reportName, file);
            return new ResponseEntity<>(savedReport, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping
    public ResponseEntity<List<ReportDTO>> getAllReports() {
        List<ReportDTO> reports = reportService.getAllReports();
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Integer id) {
        Optional<Reports> reportOptional = reportService.getReportById(id);

        if (reportOptional.isPresent()) {
            Reports report = reportOptional.get();
            
            HttpHeaders headers = new HttpHeaders();
            
            // Use the stored content type instead of trying to determine it
            String contentType = report.getContentType();
            if (contentType == null || contentType.isEmpty()) {
                // Fallback to determining from filename if content type wasn't stored
                contentType = determineContentType(report.getReport_name());
            }
            
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.set(HttpHeaders.CONTENT_DISPOSITION, 
                       "attachment; filename=\"" + report.getReport_name() + "\"");
            headers.setContentLength(report.getReport_file().length);
            
            return new ResponseEntity<>(report.getReport_file(), headers, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Helper method to determine content type based on file extension
    private String determineContentType(String filename) {
        if (filename == null) {
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        filename = filename.toLowerCase();
        if (filename.endsWith(".pdf")) {
            return "application/pdf";
        } else if (filename.endsWith(".doc")) {
            return "application/msword";
        } else if (filename.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        } else if (filename.endsWith(".xlsx")) {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        } else if (filename.endsWith(".xls")) {
            return "application/vnd.ms-excel";
        } else if (filename.endsWith(".png")) {
            return "image/png";
        } else if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (filename.endsWith(".txt")) {
            return "text/plain";
        } else {
            // Default content type as fallback
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Integer id) {
        try {
            reportService.deleteReport(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

@Repository
interface AdminReportRepository extends JpaRepository<Reports, Integer> {
}

@Service
class AdminReportService {

	private final AdminReportRepository reportRepository;

    @Autowired
    public AdminReportService(AdminReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public ReportDTO saveReport(String reportName, MultipartFile file) throws IOException {
        // Create a new report entity
        Reports report = new Reports();
        
        // Get the original filename with extension
        String originalFilename = file.getOriginalFilename();
        
        // Extract file extension
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        // Set report name with extension
        report.setReport_name(reportName + fileExtension);
        
        // Set the content type
        report.setContentType(file.getContentType());
        
        // Set the file data
        report.setReport_file(file.getBytes());
        
        // Additional fields as needed
        report.setUploaded_at(LocalDateTime.now());
        
        // Save the report
        Reports savedReport = reportRepository.save(report);
        
        // Convert to DTO using your existing method
        // If you don't have a conversion method, create a ReportDTO directly:
        ReportDTO reportDTO = new ReportDTO();
        reportDTO.setId(savedReport.getId());
        reportDTO.setReportName(savedReport.getReport_name());
        // Set other fields as needed
        
        return reportDTO;
    }

    public List<ReportDTO> getAllReports() {
        return reportRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public Optional<Reports> getReportById(Integer id) {
        return reportRepository.findById(id);
    }

    public void deleteReport(Integer id) {
        reportRepository.deleteById(id);
    }

    private boolean isValidFileType(String contentType) {
        return contentType != null && (
            contentType.equals("application/pdf") || 
            contentType.equals("application/msword") || 
            contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
        );
    }

    private ReportDTO convertToDTO(Reports report) {
        return new ReportDTO(
            report.getId(),
            report.getReport_name(),
            report.getUploaded_at()
        );
    }
}