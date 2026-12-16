package com.marketplace.catalog.mapper;

import com.marketplace.catalog.dto.CategoryDto;
import com.marketplace.catalog.dto.CategoryTreeDto;
import com.marketplace.catalog.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryMapper INSTANCE = Mappers.getMapper(CategoryMapper.class);

    @Mapping(target = "parentId", source = "parent.id")
    CategoryDto toDto(Category category);

    @Mapping(target = "parent", ignore = true)
    Category toEntity(CategoryDto categoryDto);

    @Mapping(target = "parent", ignore = true)
    void updateEntity(@MappingTarget Category category, CategoryDto categoryDto);

    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "children", ignore = true)
    CategoryTreeDto toTreeDto(Category category);
}
