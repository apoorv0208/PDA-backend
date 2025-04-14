package com.example.demo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.http.ResponseEntity;
@Service
public class AdminResourceService 
{
	@Autowired
    private ResourceRepository resourceRepository;

    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }

    public Resource getResourceById(Long id) {
        return resourceRepository.findById(id).orElse(null);
    }

    public Resource createResource(Resource resource) {
        return resourceRepository.save(resource);
    }

    public Resource updateResource(Long id, Resource resourceDetails) {
        Resource resource = resourceRepository.findById(id).orElse(null);
        if (resource != null) {
            resource.setTitle(resourceDetails.getTitle());
            resource.setContent(resourceDetails.getContent());
            return resourceRepository.save(resource);
        }
        return null;
    }

    public void deleteResource(Long id) {
        resourceRepository.deleteById(id);
    }
}

@Service
class AdminArticleLinkService {

    @Autowired
    private ArticleLinkRepository articleLinkRepository;

    public List<ArticleLink> getAllArticleLinks() {
        return articleLinkRepository.findAll();
    }

    public ArticleLink getArticleLinkById(Long id) {
        return articleLinkRepository.findById(id).orElse(null);
    }

    public ArticleLink createArticleLink(ArticleLink articleLink) {
        return articleLinkRepository.save(articleLink);
    }

    public ArticleLink updateArticleLink(Long id, ArticleLink articleLinkDetails) {
        ArticleLink articleLink = articleLinkRepository.findById(id).orElse(null);
        if (articleLink != null) {
            articleLink.setLink(articleLinkDetails.getLink());
            return articleLinkRepository.save(articleLink);
        }
        return null;
    }

    public void deleteArticleLink(Long id) {
        articleLinkRepository.deleteById(id);
    }
}

@Service
class AdminYoutubeLinkService {

    @Autowired
    private YoutubeLinkRepository youtubeLinkRepository;

    public List<YoutubeLink> getAllYoutubeLinks() {
        return youtubeLinkRepository.findAll();
    }

    public YoutubeLink getYoutubeLinkById(Long id) {
        return youtubeLinkRepository.findById(id).orElse(null);
    }

    public YoutubeLink createYoutubeLink(YoutubeLink youtubeLink) {
        return youtubeLinkRepository.save(youtubeLink);
    }

    public YoutubeLink updateYoutubeLink(Long id, YoutubeLink youtubeLinkDetails) {
        YoutubeLink youtubeLink = youtubeLinkRepository.findById(id).orElse(null);
        if (youtubeLink != null) {
            youtubeLink.setLink(youtubeLinkDetails.getLink());
            return youtubeLinkRepository.save(youtubeLink);
        }
        return null;
    }

    public void deleteYoutubeLink(Long id) {
        youtubeLinkRepository.deleteById(id);
    }
}

@RestController
@RequestMapping("/api/admin/resources")
class AdminResourceController {

    @Autowired
    private AdminResourceService resourceService;
    
    @Autowired
    private AdminArticleLinkService articleLinkService;
    
    @Autowired
    private AdminYoutubeLinkService youtubeLinkService;

    @GetMapping
    public List<Resource> getAllResources() {
        return resourceService.getAllResources();
    }

    @GetMapping("/{id}")
    public Resource getResourceById(@PathVariable Long id) {
        return resourceService.getResourceById(id);
    }

    @PostMapping
    public Resource createResource(@RequestBody Resource resource) {
        return resourceService.createResource(resource);
    }

    @PutMapping("/{id}")
    public Resource updateResource(@PathVariable Long id, @RequestBody Resource resourceDetails) {
        return resourceService.updateResource(id, resourceDetails);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(@PathVariable Long id) {
        resourceService.deleteResource(id);
        return ResponseEntity.ok().build();
    }
    
    // Article Links endpoints
    @PostMapping("/{resourceId}/article-links")
    public ResponseEntity<ArticleLink> addArticleLink(
            @PathVariable Long resourceId,
            @RequestBody ArticleLink articleLink) {
        
        Resource resource = resourceService.getResourceById(resourceId);
        if (resource == null) {
            return ResponseEntity.notFound().build();
        }
        
        articleLink.setResource(resource);
        ArticleLink savedLink = articleLinkService.createArticleLink(articleLink);
        return ResponseEntity.ok(savedLink);
    }
    
    @DeleteMapping("/{resourceId}/article-links/{linkId}")
    public ResponseEntity<Void> deleteArticleLink(
            @PathVariable Long resourceId,
            @PathVariable Long linkId) {
        
        ArticleLink articleLink = articleLinkService.getArticleLinkById(linkId);
        if (articleLink == null || !articleLink.getResource().getId().equals(resourceId)) {
            return ResponseEntity.notFound().build();
        }
        
        articleLinkService.deleteArticleLink(linkId);
        return ResponseEntity.ok().build();
    }
    
    // YouTube Links endpoints
    @PostMapping("/{resourceId}/youtube-links")
    public ResponseEntity<YoutubeLink> addYoutubeLink(
            @PathVariable Long resourceId,
            @RequestBody YoutubeLink youtubeLink) {
        
        Resource resource = resourceService.getResourceById(resourceId);
        if (resource == null) {
            return ResponseEntity.notFound().build();
        }
        
        youtubeLink.setResource(resource);
        YoutubeLink savedLink = youtubeLinkService.createYoutubeLink(youtubeLink);
        return ResponseEntity.ok(savedLink);
    }
    
    @DeleteMapping("/{resourceId}/youtube-links/{linkId}")
    public ResponseEntity<Void> deleteYoutubeLink(
            @PathVariable Long resourceId,
            @PathVariable Long linkId) {
        
        YoutubeLink youtubeLink = youtubeLinkService.getYoutubeLinkById(linkId);
        if (youtubeLink == null || !youtubeLink.getResource().getId().equals(resourceId)) {
            return ResponseEntity.notFound().build();
        }
        
        youtubeLinkService.deleteYoutubeLink(linkId);
        return ResponseEntity.ok().build();
    }
}