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
 * Secondary data source：my_db（DB_*_2）。
 * 寫入此資料庫的交易必須使用 {@code @Transactional(transactionManager = SecondaryDataSourceConfig.TX_MANAGER)}。
 */
@Configuration
@MapperScan(basePackages = "com.example.apiserver.secondary.mapper", sqlSessionFactoryRef = "secondarySqlSessionFactory")
public class SecondaryDataSourceConfig {

    public static final String TX_MANAGER = "secondaryTransactionManager";

    @Bean
    @ConfigurationProperties("app.datasource.secondary")
    public HikariDataSource secondaryDataSource() {
        return DataSourceBuilder.create().type(HikariDataSource.class).build();
    }

    @Bean
    public SqlSessionFactory secondarySqlSessionFactory(@Qualifier("secondaryDataSource") DataSource dataSource)
            throws Exception {
        return MyBatisSupport.sqlSessionFactory(dataSource, "classpath*:mapper/secondary/**/*.xml");
    }

    @Bean(TX_MANAGER)
    public DataSourceTransactionManager secondaryTransactionManager(@Qualifier("secondaryDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
