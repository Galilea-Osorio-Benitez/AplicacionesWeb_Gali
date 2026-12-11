package utez.edu.mx.integradoraboot.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
    @NotBlank 
    String name
){
    
}