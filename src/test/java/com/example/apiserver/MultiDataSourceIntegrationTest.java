package com.example.apiserver;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.example.apiserver.config.datasource.Test19c2DataSourceConfig;
import com.example.apiserver.test19c2.mapper.ProductMapper;
import com.example.apiserver.test19c2.model.Product;

/**
 * 連線到 .env 設定的 Oracle（EITCTYN2、TEST19C2）的整合測試。
 * product 相關測試需要先在 TEST19C2 執行 db/test19c2/init.sql。
 */
@SpringBootTest
class MultiDataSourceIntegrationTest {

    @Autowired
    @Qualifier("eitctyn2DataSource")
    DataSource eitctyn2DataSource;

    @Autowired
    @Qualifier("test19c2DataSource")
    DataSource test19c2DataSource;

    @Autowired
    ProductMapper productMapper;

    @Test
    void eitctyn2CanConnect() {
        assertThat(new JdbcTemplate(eitctyn2DataSource).queryForObject("SELECT 1 FROM DUAL", Integer.class))
                .isEqualTo(1);
    }

    @Test
    void test19c2CanConnect() {
        assertThat(new JdbcTemplate(test19c2DataSource).queryForObject("SELECT 1 FROM DUAL", Integer.class))
                .isEqualTo(1);
    }

    @Test
    void test19c2ReadsSeedData() {
        assertThat(productMapper.findAll()).extracting(Product::getSku).contains("SKU-001");
    }

    /** 測試結束會 rollback；必須指定 TEST19C2 的 transaction manager，否則 rollback 不會作用在 TEST19C2。 */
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
