package com.example.apiserver;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.apiserver.config.datasource.Test19c2DataSourceConfig;
import com.example.apiserver.eitctyn2.mapper.UserMapper;
import com.example.apiserver.test19c2.mapper.ProductMapper;
import com.example.apiserver.test19c2.model.Product;

/**
 * 需要本機 MySQL（3306 travel_planner、3307 my_db）都在執行，且 .env 已設定。
 * my_db 的測試資料可用 db/test19c2/init.sql 重置。
 */
@SpringBootTest
class MultiDataSourceIntegrationTest {

    @Autowired
    UserMapper userMapper;

    @Autowired
    ProductMapper productMapper;

    @Test
    void eitctyn2DataSourceReadsTravelPlanner() {
        assertThat(userMapper.findAll()).isNotNull();
    }

    @Test
    void test19c2DataSourceReadsSeedData() {
        assertThat(productMapper.findAll()).extracting(Product::getSku).contains("SKU-001");
    }

    /** 測試結束會 rollback；必須指定 TEST19C2 的 transaction manager，否則 rollback 不會作用在 my_db。 */
    @Test
    @Transactional(transactionManager = Test19c2DataSourceConfig.TX_MANAGER)
    void test19c2InsertIsRolledBack() {
        var p = new Product();
        p.setSku("SKU-TEST");
        p.setName("測試商品");
        p.setPrice(new BigDecimal("1.00"));
        p.setStock(1);

        productMapper.insert(p);

        assertThat(p.getId()).isNotNull();
        assertThat(productMapper.findById(p.getId())).get().extracting(Product::getName).isEqualTo("測試商品");
    }
}
