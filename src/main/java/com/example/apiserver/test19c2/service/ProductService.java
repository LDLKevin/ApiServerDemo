package com.example.apiserver.test19c2.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.apiserver.common.NotFoundException;
import com.example.apiserver.config.datasource.Test19c2DataSourceConfig;
import com.example.apiserver.test19c2.mapper.ProductMapper;
import com.example.apiserver.test19c2.model.Product;

/** TEST19C2 的交易一律指定 TEST19C2 的 transaction manager。 */
@Service
@Transactional(transactionManager = Test19c2DataSourceConfig.TX_MANAGER, readOnly = true)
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

    @Transactional(transactionManager = Test19c2DataSourceConfig.TX_MANAGER)
    public Product create(Product product) {
        productMapper.insert(product);
        return get(product.getId());
    }

    @Transactional(transactionManager = Test19c2DataSourceConfig.TX_MANAGER)
    public Product update(long id, Product product) {
        product.setId(id);
        if (productMapper.update(product) == 0) {
            throw new NotFoundException("Product " + id + " not found");
        }
        return get(id);
    }

    @Transactional(transactionManager = Test19c2DataSourceConfig.TX_MANAGER)
    public void delete(long id) {
        if (productMapper.deleteById(id) == 0) {
            throw new NotFoundException("Product " + id + " not found");
        }
    }
}
