package com.example.demo;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Entity
@Table(name = "reports")
public class Reports 
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String report_name;

    @Lob
    private byte[] report_file;

    private LocalDateTime uploaded_at;
    
    @Transient
    private String fileName;
    
    @Transient
    private String contentType;
    
    public Reports() {
    }


	public Reports(String report_name, byte[] report_file,String fileName, String contentType ) 
	{
		this();
		this.report_name = report_name;
		this.report_file = report_file;
		this.fileName = fileName;
        this.contentType = contentType;
	}


	public String getFileName() {
		return fileName;
	}


	public void setFileName(String fileName) {
		this.fileName = fileName;
	}


	public String getContentType() {
		return contentType;
	}


	public void setContentType(String contentType) {
		this.contentType = contentType;
	}


	public Reports(String report_name, byte[] report_file) {
		super();
		this.report_name = report_name;
		this.report_file = report_file;
	}


	public int getId() {
		return id;
	}


	public void setId(int id) {
		this.id = id;
	}


	public String getReport_name() {
		return report_name;
	}


	public void setReport_name(String report_name) {
		this.report_name = report_name;
	}


	public byte[] getReport_file() {
		return report_file;
	}


	public void setReport_file(byte[] report_file) {
		this.report_file = report_file;
	}


	public LocalDateTime getUploaded_at() {
		return uploaded_at;
	}


	public void setUploaded_at(LocalDateTime uploaded_at) {
		this.uploaded_at = uploaded_at;
	}


}

@Repository
interface ReportRepository extends JpaRepository<Reports, Integer> {
}

@Service
class ReportService 
{

    @Autowired
    private ReportRepository reportRepository;

    public List<Reports> getAllReports() {
        return reportRepository.findAll();
    }

    public Reports getReportById(int id) {
        return reportRepository.findById(id).orElse(null);
    }
}

@RestController
@RequestMapping("/api/reports")
class ReportController 
{

    @Autowired
    private ReportService reportService;

    @GetMapping
    public List<Reports> getAllReports() {
    	System.out.println("fetching reports");
        return reportService.getAllReports();
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<ByteArrayResource> downloadReport(@PathVariable int id) {
        Reports report = reportService.getReportById(id);
        if (report == null) {
            return ResponseEntity.notFound().build();
        }

        // Ensure the file data is not null or empty
        if (report.getReport_file() == null || report.getReport_file().length == 0) {
            return ResponseEntity.badRequest().body(null);
        }

        // Create a ByteArrayResource from the file data
        ByteArrayResource resource = new ByteArrayResource(report.getReport_file());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + report.getReport_file() + "\"")
                .contentType(MediaType.APPLICATION_PDF) // Set the correct Content-Type
                .body(resource);
    }
}