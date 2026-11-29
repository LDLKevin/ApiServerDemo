package com.example.apiserver.test19c2.mapper;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;

import com.example.apiserver.test19c2.model.Product;

@Mapper
public interface ProductMapper {

    List<Product> findAll();

    Optional<Product> findById(long id);

    /** 寫入後會回填 product.id。 */
    int insert(Product product);

    int update(Product product);

    int deleteById(long id);
}
