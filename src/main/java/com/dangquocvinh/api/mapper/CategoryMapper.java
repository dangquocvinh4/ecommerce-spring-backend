package com.dangquocvinh.api.mapper;

import com.dangquocvinh.api.dto.CategoryDto;
import com.dangquocvinh.api.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryDto toDto(Category category);

    @Mapping(target = "products", ignore = true)
    Category toEntity(CategoryDto categoryDto);
}
