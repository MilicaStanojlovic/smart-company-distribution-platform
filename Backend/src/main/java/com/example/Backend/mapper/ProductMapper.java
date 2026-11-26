package com.example.Backend.mapper;

import com.example.Backend.domain.Factory;
import com.example.Backend.domain.Product;
import com.example.Backend.dto.factory.FactoryOptionDTO;
import com.example.Backend.dto.product.ProductRequestDTO;
import com.example.Backend.dto.product.ProductResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    //ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "factories", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "forSale", source = "forSale")
    Product toEntity(ProductRequestDTO dto);

    @Mapping(target = "factories", expression = "java(mapFactories(product))")
    ProductResponseDTO toDto(Product product);

    default Set<FactoryOptionDTO> mapFactories(Product product) {
        return product.getFactories()
                .stream()
                .map(factory -> new FactoryOptionDTO(
                        factory.getId(),
                        factory.getName(),
                        factory.getLocation().getCity()
                ))
                .collect(Collectors.toSet());
    }


    void updateEntityFromDto(ProductRequestDTO dto, @MappingTarget Product product);
}
