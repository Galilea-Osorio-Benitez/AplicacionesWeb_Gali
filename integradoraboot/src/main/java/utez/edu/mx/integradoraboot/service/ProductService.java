package utez.edu.mx.integradoraboot.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import utez.edu.mx.integradoraboot.dto.ProductResponse;
import utez.edu.mx.integradoraboot.exception.ResoureceNotFoundException;
import utez.edu.mx.integradoraboot.model.Category;
import utez.edu.mx.integradoraboot.model.Product;
import utez.edu.mx.integradoraboot.repository.CategoryRepository;
import utez.edu.mx.integradoraboot.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository repo;
    private final CategoryRepository repoCategory;
    private final RestTemplate restTemplate;

    @Value("${AUX_URL:http://localhost:8081}")
    private String auxUrl;


    public List<ProductResponse>getProductByCategoryId(Long categoryId){
        return repo.findByCategoryId(categoryId).stream().map(this::toResponse).toList();
    }

    public ProductService(ProductRepository repo,
                          CategoryRepository repoCategory,
                          RestTemplate restTemplate) {
        this.repo = repo;
        this.repoCategory = repoCategory;
        this.restTemplate = restTemplate;
    }

    public ProductResponse toResponse(Product product) {
        Double finalPrice = null;

        try {
            String categoryName = (product.getCategory() != null)
                    ? product.getCategory().getName()
                    : "";

            String url = auxUrl + "/api/descuento?precio=" + product.getPrice()
                    + "&categoria=" + categoryName;

            Map<?, ?> respuesta = restTemplate.getForObject(url, Map.class);
            if (respuesta != null && respuesta.get("precioFinal") != null) {
                finalPrice = Double.valueOf(respuesta.get("precioFinal").toString());
            }
        } catch (Exception e) {

        }

        Long categoryId = (product.getCategory() != null) ? product.getCategory().getId() : null;
        String categoryName = (product.getCategory() != null) ? product.getCategory().getName() : null;
        int stockValue = (product.getStock() != null) ? product.getStock() : 0;

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                stockValue,
                categoryId,
                categoryName,
                finalPrice
        );
    }

    public List<ProductResponse> getAll() {
        return repo.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<ProductResponse> findById(Long id) {
        return repo.findById(id)
                .map(this::toResponse);
    }
    public Product save(Product product, Long categoryId) {
        Category category = repoCategory.findById(categoryId).orElseThrow(
                () ->
                        new ResoureceNotFoundException("Category not found with id: " + categoryId)
        );
        product.setCategory(category);
        return repo.save(product);
    }

    public Product update(Long id, Product product, Long categoryId) {

        Product productDb = repo.findById(id).orElseThrow(
                () ->
                        new ResoureceNotFoundException("Product Not Found with id" + id)
        );

        Category category = repoCategory.findById(categoryId).orElseThrow(
                () ->
                        new ResoureceNotFoundException("Category not found with id: " + categoryId)
        );
        return repo.save(productDb);
    }

    public boolean delete(Long id){
        if(!repo.existsById(id)){
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
