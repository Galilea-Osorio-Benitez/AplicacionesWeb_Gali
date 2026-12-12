package utez.edu.mx.integradoraboot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import utez.edu.mx.integradoraboot.model.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryId(Long categoryId);
}
