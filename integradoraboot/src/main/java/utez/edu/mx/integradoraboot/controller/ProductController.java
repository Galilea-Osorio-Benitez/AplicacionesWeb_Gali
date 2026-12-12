package utez.edu.mx.integradoraboot.controller;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.integradoraboot.dto.ProductCambioRequest;
import utez.edu.mx.integradoraboot.dto.ProductRequest;
import utez.edu.mx.integradoraboot.dto.ProductResponse;
import utez.edu.mx.integradoraboot.exception.ResoureceNotFoundException;
import utez.edu.mx.integradoraboot.model.Product;
import utez.edu.mx.integradoraboot.service.ProductService;
import java.util.List;

@RestController
@RequestMapping("/api/products")

public class ProductController {
    private ProductService service;

    public ProductController(ProductService service){
        this.service = service;
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<List<ProductResponse>> getProductByCategoryId(@PathVariable Long categoryId){
        return ResponseEntity.ok(service.getProductByCategoryId(categoryId));
    }

    @GetMapping()
    public ResponseEntity<List<ProductResponse>> findAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        ProductResponse product = service.findById(id).orElseThrow(
                () -> new ResoureceNotFoundException("Product not found with id: " + id)
        );
        return ResponseEntity.ok(product);
    }

    @PostMapping()
    public ResponseEntity<ProductResponse> save(@Valid @RequestBody ProductRequest product){
        Product newProduct = service.save(toEntity(product), product.categoryId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(newProduct));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        boolean deleted = service.delete(id);
        if (deleted){
            return  ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity <ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest productUpdate){
        Product product = service.update(
                id, toEntity(productUpdate),
                productUpdate.categoryId()
        );
        return ResponseEntity.ok(toResponse(product));
    }

    private ProductResponse toResponse(Product product) {
        return service.toResponse(product);
    }

    private Product toEntity(ProductRequest request){

        Product product = new Product();
        product.setName(request.name());
        product.setPrice(request.price());
        product.setStock(request.stock());

        return product;
    }

}
