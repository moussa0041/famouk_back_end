package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.request.CategorieRequest;
import com.tuwindi.famouk_backend.dto.response.CategorieResponse;
import com.tuwindi.famouk_backend.entity.Categorie;
import com.tuwindi.famouk_backend.entity.enums.TypeCategorie;
import com.tuwindi.famouk_backend.service.CategorieService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/categorie")
public class CategorieController {
    private final CategorieService categorieService;

    @PostMapping("/create")
    public ResponseEntity<CategorieResponse> createCategori(@RequestBody CategorieRequest categorieRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(categorieService.create(categorieRequest));
    }

    @GetMapping("/getAllCategorie")
    public ResponseEntity<List<CategorieResponse>> getAllCategorie(){
        return ResponseEntity.ok(categorieService.findAll());
    }

    @GetMapping("/getById/{idCategorie}")
    public ResponseEntity<CategorieResponse> getCategorie(@PathVariable String idCategorie){
        return ResponseEntity.ok(categorieService.findById(idCategorie));
    }

    @PutMapping("/update/{idCategorie}")
    public ResponseEntity<Void> update(@PathVariable String idCategorie, @RequestBody Categorie c){
        categorieService.update(idCategorie,c);
        return null;
    }

    @DeleteMapping("/delete/{idCategorie}")
    public ResponseEntity<Void> delete (@PathVariable String idCategorie){
        categorieService.deleteCategorie(idCategorie);
        return null;
    }

    @PostMapping("/{idCategorie}/activater")
    public ResponseEntity<Void> active (@PathVariable String idCategorie){
        categorieService.activate(idCategorie);
        return null;
    }

    @PostMapping("/{idCategorie}/deactivater")
    public ResponseEntity<Void> desactive (@PathVariable String idCategorie){
        categorieService.deactivate(idCategorie);
        return null;
    }

    @GetMapping("/findByTypeCategrie/{typeCategorie}")
    public ResponseEntity<List<CategorieResponse>> getByType(@PathVariable TypeCategorie type){
        return ResponseEntity.ok(categorieService.findByType(type));
    }
}
