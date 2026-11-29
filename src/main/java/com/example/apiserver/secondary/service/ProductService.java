package com.example.apiserver.secondary.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.apiserver.common.NotFoundException;
import com.example.apiserver.config.datasource.SecondaryDataSourceConfig;
import com.example.apiserver.secondary.mapper.ProductMapper;
import com.example.apiserver.secondary.model.Product;

/** my_db 的交易一律指定 secondary transaction manager。 */
@Service
@Transactional(transactionManager = SecondaryDataSourceConfig.TX_MANAGER, readOnly = true)
public class ProductService {

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public List<Product> findAll() {
        return productMapper.findAll();
    }

    public Product get(long id) {
        return productMapper.findById(id).orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    @Transactional(transactionManager = SecondaryDataSourceConfig.TX_MANAGER)
    public Product create(Product product) {
        productMapper.insert(product);
        return get(product.getId());
    }

    @Transactional(transactionManager = SecondaryDataSourceConfig.TX_MANAGER)
    public Product update(long id, Product product) {
        product.setId(id);
        if (productMapper.update(product) == 0) {
            throw new NotFoundException("Product " + id + " not found");
        }
        return get(id);
    }

    @Transactional(transactionManager = SecondaryDataSourceConfig.TX_MANAGER)
    public void delete(long id) {
        if (productMapper.deleteById(id) == 0) {
            throw new NotFoundException("Product " + id + " not found");
        }
    }
}
