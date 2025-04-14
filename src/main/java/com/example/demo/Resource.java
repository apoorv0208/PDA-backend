package com.example.demo;
import jakarta.persistence.*;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "resources")
public class Resource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String content;

    @JsonManagedReference
    @OneToMany(mappedBy = "resource", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ArticleLink> articleLinks;

    @JsonManagedReference
    @OneToMany(mappedBy = "resource", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<YoutubeLink> youtubeLinks;
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public List<ArticleLink> getArticleLinks() { return articleLinks; }
    public void setArticleLinks(List<ArticleLink> articleLinks) { this.articleLinks = articleLinks; }
    public List<YoutubeLink> getYoutubeLinks() { return youtubeLinks; }
    public void setYoutubeLinks(List<YoutubeLink> youtubeLinks) { this.youtubeLinks = youtubeLinks; }
}

@Entity
@Table(name = "article_links")
class ArticleLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String link;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "resource_id")
    private Resource resource;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public Resource getResource() { return resource; }
    public void setResource(Resource resource) { this.resource = resource; }
}


@Entity
@Table(name = "youtube_links")
class YoutubeLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String link;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "resource_id")
    private Resource resource;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public Resource getResource() { return resource; }
    public void setResource(Resource resource) { this.resource = resource; }
}

interface ResourceRepository extends JpaRepository<Resource, Long> {
}

interface ArticleLinkRepository extends JpaRepository<ArticleLink, Long> {
}

interface YoutubeLinkRepository extends JpaRepository<YoutubeLink, Long> {
}

@Service
class ResourceService {
    @Autowired
    private ResourceRepository resourceRepository;

    public List<Resource> getAllResources() {
        List<Resource> resources = resourceRepository.findAll();
        System.out.println("Database query executed. Found " + resources.size() + " resources");
        if (resources.isEmpty()) {
            System.out.println("No resources found. Checking if repository is properly autowired: " + (resourceRepository != null));
        }
        return resources;
    }
}

@RestController
@RequestMapping("/api/resources")
class ResourceController {

    @Autowired
    private ResourceService resourceService;

    @GetMapping
    public ResponseEntity<List<Resource>> getAllResources() {
        System.out.println("Received request for resources");
        try {
            List<Resource> resources = resourceService.getAllResources();
            System.out.println("Found " + resources.size() + " resources");
            return ResponseEntity.ok(resources);
        } catch (Exception e) {
            System.err.println("Error getting resources: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}