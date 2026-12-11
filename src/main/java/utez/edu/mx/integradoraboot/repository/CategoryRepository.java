package utez.edu.mx.integradoraboot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import utez.edu.mx.integradoraboot.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}