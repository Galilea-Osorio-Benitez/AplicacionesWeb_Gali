package utez.edu.mx.integradoraboot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import utez.edu.mx.integradoraboot.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
