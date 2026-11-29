package com.example.apiserver.config.datasource;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import com.zaxxer.hikari.HikariDataSource;

/**
 * TEST19C2 data source（Oracle，DB_*_2）。
 * 寫入此資料庫的交易必須使用 {@code @Transactional(transactionManager = Test19c2DataSourceConfig.TX_MANAGER)}。
 */
@Configuration
@MapperScan(basePackages = "com.example.apiserver.test19c2.mapper", sqlSessionFactoryRef = "test19c2SqlSessionFactory")
public class Test19c2DataSourceConfig {

    public static final String TX_MANAGER = "test19c2TransactionManager";

    @Bean
    @ConfigurationProperties("app.datasource.test19c2")
    public HikariDataSource test19c2DataSource() {
        return DataSourceBuilder.create().type(HikariDataSource.class).build();
    }

    @Bean
    public SqlSessionFactory test19c2SqlSessionFactory(@Qualifier("test19c2DataSource") DataSource dataSource)
            throws Exception {
        return MyBatisSupport.sqlSessionFactory(dataSource, "classpath*:mapper/test19c2/**/*.xml");
    }

    @Bean(TX_MANAGER)
    public DataSourceTransactionManager test19c2TransactionManager(@Qualifier("test19c2DataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
