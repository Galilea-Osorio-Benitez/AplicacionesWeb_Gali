package utez.edu.mx.integradoraboot.dto;

public record ProductResponse(
        Long id,
        String name,
        Double priece,
        int stock,
        Long categoryId,
        String categoryName,
        Double finalPrice
) {

}
