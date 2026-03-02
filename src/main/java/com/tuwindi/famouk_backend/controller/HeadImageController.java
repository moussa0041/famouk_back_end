package com.tuwindi.famouk_backend.controller;


import com.tuwindi.famouk_backend.entity.CResponse;
import com.tuwindi.famouk_backend.entity.HeadImage;
import com.tuwindi.famouk_backend.exception.RessourceIntrouvableException;
import com.tuwindi.famouk_backend.service.HeadImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

// @CrossOrigin(origins = "*")
@RequiredArgsConstructor
@RestController
@RequestMapping("/headImage")
public class HeadImageController {

    private final HeadImageService headImageService;

    // CREATE
    @PostMapping("/create")
    public ResponseEntity<CResponse> create(
            @RequestParam("pageName") String pageName,
            @RequestParam("description") String description,
            @RequestParam(value = "image", required = false) MultipartFile imageFile,
            @RequestParam(value = "ajouterPar", required = false) String ajouterPar
    ) {
        try {
            headImageService.create(pageName,description, imageFile,ajouterPar);
            // headImageService.create(pageName, description, imageFile, ownerId);
            return ResponseEntity.ok(CResponse.success("Image d'en-tête ajoutée avec succès."));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(CResponse.error("Erreur : " + e.getMessage()));
        }
    }

    // READ ALL
    @GetMapping("/getAll")
public ResponseEntity<List<HeadImage>> getAll() {
    try {
        List<HeadImage> headImages = headImageService.getAll();
        return ResponseEntity.ok(headImages);
    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
}



    // READ (par pageName)
    @GetMapping("/page/{pageName}")
    public ResponseEntity<Object> getByPage(@PathVariable String pageName) {
        try {
            System.out.println("Page demandée : " + pageName);
            HeadImage headImage = headImageService.getByPageName(pageName);
            return ResponseEntity.ok(CResponse.success("Image trouvée", headImage));
        } catch (RessourceIntrouvableException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(CResponse.error(e.getMessage()));
        }
    }

    // UPDATE
    @PutMapping("/update/{idHeadImage}")
    public ResponseEntity<CResponse> update(
            @PathVariable String idHeadImage,
            @RequestParam(value = "pageName", required = false) String pageName,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "image", required = false) MultipartFile imageFile,
            @RequestParam(value = "modifierPar", required = false) String modifierPar
    ) {
        try {
            
            headImageService.update(idHeadImage, pageName,description, imageFile,modifierPar);
            return ResponseEntity.ok(CResponse.success("Image mise à jour avec succès."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(CResponse.error("Erreur : " + e.getMessage()));
        }
    }

    // DELETE
    @DeleteMapping("/delete/{idHeadImage}")
    public ResponseEntity<CResponse> delete(@PathVariable String idHeadImage) {
        try {
            headImageService.delete(idHeadImage);
            return ResponseEntity.ok(CResponse.success("Image supprimée avec succès."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(CResponse.error("Erreur : " + e.getMessage()));
        }
    }
}
