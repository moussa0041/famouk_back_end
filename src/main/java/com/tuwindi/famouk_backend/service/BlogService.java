package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.config.AppProperties;
import com.tuwindi.famouk_backend.dto.mapper.BlogMapper;
import com.tuwindi.famouk_backend.dto.request.BlogRequest;
import com.tuwindi.famouk_backend.dto.response.BlogResponse;
import com.tuwindi.famouk_backend.entity.Blog;
import com.tuwindi.famouk_backend.entity.Categorie;
import com.tuwindi.famouk_backend.entity.Media;
import com.tuwindi.famouk_backend.entity.Utilisateur;
import com.tuwindi.famouk_backend.repository.BlogRepository;
import com.tuwindi.famouk_backend.repository.CategorieRepository;
import com.tuwindi.famouk_backend.repository.MediaRepository;
import com.tuwindi.famouk_backend.repository.UtilisateurRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BlogService {
    private final BlogRepository blogRepository;
    private final MediaRepository mediaRepository;
    private final CategorieRepository categorieRepository;
    private final BlogMapper blogMapper;
    private final AppProperties appProperties;

    //chemin de images de

    public BlogResponse ajouterUnBlog(BlogRequest blogRequest, MultipartFile[] images) throws IOException {

        Categorie categorie = categorieRepository.findById(blogRequest.categorieId()).orElseThrow(()-> new RuntimeException("Categorie non trouver"));

        Blog blog = new Blog();

        blog.setTitre(blogRequest.titre());
        blog.setDescription(blogRequest.description());
        blog.setAuteur(blogRequest.auteur());
        blog.setCategorie(categorie);
        blog.setDateCreation(LocalDate.now());
        blog.setDatePublication(LocalDate.now());

        blogRepository.save(blog);

        if (images != null ){
            // 2. Enregistrer les images
            Path uploadPath = Paths.get(appProperties.getUploadDir(),
                    "blog",
                    String.valueOf(blog.getId()));
            if (!Files.exists(uploadPath)) {
                try {
                    Files.createDirectories(uploadPath);
                } catch (IOException e) {
                    throw new RuntimeException("Impossible de créer le dossier d'upload.", e);
                }
            }

            for (MultipartFile file : images) {
                if (!file.isEmpty()) {
                    try {
                        String fileName = Paths.get(file.getOriginalFilename()).getFileName().toString();
                        Path relativePath = Paths.get("blog", String.valueOf(blog.getId()), fileName);
                        Path fullPath = Paths.get(appProperties.getUploadDir()).resolve(relativePath);
                        Files.copy(file.getInputStream(), fullPath, StandardCopyOption.REPLACE_EXISTING);

                        Media media = new Media();
                        media.setFileName(fileName);
                        media.setFileType(file.getContentType());
                        media.setFilePath(relativePath.toString().replace("\\", "/"));
                        media.setBlogs(blog);
                        blog.getMedia().add(media);

                        mediaRepository.save(media);

                    } catch (IOException e) {
                        throw new RuntimeException("Erreur lors de l'enregistrement du fichier " + file.getOriginalFilename(), e);
                    }
                }
            }
        }

        return blogMapper.toResponse(blog);
    }

    public BlogResponse modifierUnBlog(String id, BlogRequest blogRequest, MultipartFile[] images) throws IOException {
        // 1. Récupérer le blog existant
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Blog non trouvé avec l'id : " + id));

        // 2. Mettre à jour la catégorie si elle a changé
        if (!blog.getCategorie().getId().equals(blogRequest.categorieId())) {
            Categorie nouvelleCategorie = categorieRepository.findById(blogRequest.categorieId())
                    .orElseThrow(() -> new RuntimeException("Nouvelle catégorie non trouvée"));
            blog.setCategorie(nouvelleCategorie);
        }

        // 3. Mettre à jour les informations de base
        blog.setTitre(blogRequest.titre());
        blog.setDescription(blogRequest.description());
        blog.setAuteur(blogRequest.auteur());
        // On ne touche généralement pas à la date de création, mais on peut ajouter une date de mise à jour
        // blog.setDateModification(LocalDate.now());

        // 4. Gestion des images (Optionnel : Ajouter de nouvelles images)
        if (images != null && images.length > 0) {
            // Définir le chemin du dossier
            Path uploadPath = Paths.get(appProperties.getUploadDir(), "blog", String.valueOf(blog.getId()));

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            for (MultipartFile file : images) {
                if (!file.isEmpty()) {
                    String fileName = Paths.get(file.getOriginalFilename()).getFileName().toString();
                    Path relativePath = Paths.get("blog", String.valueOf(blog.getId()), fileName);
                    Path fullPath = Paths.get(appProperties.getUploadDir()).resolve(relativePath);

                    Files.copy(file.getInputStream(), fullPath, StandardCopyOption.REPLACE_EXISTING);

                    // Vérifier si le média existe déjà pour éviter les doublons en base
                    boolean existeDeja = blog.getMedia().stream()
                            .anyMatch(m -> m.getFileName().equals(fileName));

                    if (!existeDeja) {
                        Media media = new Media();
                        media.setFileName(fileName);
                        media.setFileType(file.getContentType());
                        media.setFilePath(relativePath.toString().replace("\\", "/"));
                        media.setBlogs(blog);
                        mediaRepository.save(media);
                        blog.getMedia().add(media);
                    }
                }
            }
        }

        // 5. Sauvegarder les modifications
        blogRepository.save(blog);

        return blogMapper.toResponse(blog);
    }

    public List<BlogResponse> getAllBlog () {
        List<Blog> blogs = blogRepository.findAll();
        return blogs.stream().map(blogMapper::toResponse).toList();
    }

    public BlogResponse getBlogById(String id){
        Blog blog = blogRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Blog introuvable"));
        return blogMapper.toResponse(blog);
    }

    public void deactivate(String id){
        Blog blog = blogRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Blog introuvable"));
        blog.setActive(false);
        blogRepository.save(blog);
    }
    public void activate(String id){
        Blog blog = blogRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Blog introuvable"));
        blog.setActive(true);
        blogRepository.save(blog);
    }

    public List<BlogResponse> findByCategorie (Categorie c) {
        List<Blog> blog = blogRepository.findByCategorie(c);
        return blog.stream().map(blogMapper::toResponse).toList();
    }

    public boolean deleteBlog(String id) {
        Blog blog = blogRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Blog introuvable"));
        blogRepository.delete(blog);
        return true;
    }

    public long countBlogs() {
        return blogRepository.count();
    }

    public List<BlogResponse> getBlogActive () {
        boolean isActive = true;
        List<Blog> blogList = blogRepository.findByActive(isActive);
        return blogList.stream().map(blogMapper::toResponse).toList();
    }

}
