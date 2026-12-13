package utez.edu.mx.integradoraboot.controller;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.integradoraboot.dto.CategoryRequest;
import utez.edu.mx.integradoraboot.dto.CategoryResponse;
import utez.edu.mx.integradoraboot.dto.ProductResponse;
import utez.edu.mx.integradoraboot.model.Category;
import utez.edu.mx.integradoraboot.service.CategoryService;
import utez.edu.mx.integradoraboot.service.ProductService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private CategoryService service;
    private ProductService serviceProduct;

    public CategoryController(CategoryService service, ProductService serviceProduct){
        this.service = service;
        this.serviceProduct = serviceProduct;
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<List<ProductResponse>> getProductByCategoryId(@PathVariable Long categoryId){
        return ResponseEntity.ok(serviceProduct.getProductByCategoryId(categoryId));
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> findAll(){
        List<CategoryResponse> listResponse = new ArrayList<>();
        for(Category c : service.getAll()){
            listResponse.add(toResponse(c));
        }
        return ResponseEntity.ok(listResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getById(@PathVariable Long id){
        Optional<Category> category = service.findById(id);
        if (category.isPresent()){
            return ResponseEntity.ok(toResponse(category.get()));
        }else{
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> save(@Valid @RequestBody CategoryRequest category){
        Category newCategory = service.save(toEntity(category));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(newCategory));
    }

    @DeleteMapping ("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        boolean deleted = service.delete(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping ("/{id}")
    public ResponseEntity <CategoryResponse> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest category){
        Optional<Category> optional = service.update(
                id, toEntity(category));
        if (optional.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(toResponse(optional.get()));
        }
        return ResponseEntity.notFound().build();
    }

    private CategoryResponse toResponse(Category category){
        return new CategoryResponse(category.getId(), category.getName());
    }

    private Category toEntity(CategoryRequest request){
        Category category = new Category();
        category.setName(request.name());

        return category;
    }

}