package com.example.apiserver.config.datasource;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import com.zaxxer.hikari.HikariDataSource;

/**
 * EITCTYN2 data source：travel_planner（DB_*_1）。
 * 所有 bean 都標記 {@link Primary}，未指定 qualifier 的注入與 {@code @Transactional} 都會落在這裡。
 */
@Configuration
@MapperScan(basePackages = "com.example.apiserver.eitctyn2.mapper", sqlSessionFactoryRef = "eitctyn2SqlSessionFactory")
public class Eitctyn2DataSourceConfig {

    public static final String TX_MANAGER = "eitctyn2TransactionManager";

    @Bean
    @Primary
    @ConfigurationProperties("app.datasource.eitctyn2")
    public HikariDataSource eitctyn2DataSource() {
        return DataSourceBuilder.create().type(HikariDataSource.class).build();
    }

    @Bean
    @Primary
    public SqlSessionFactory eitctyn2SqlSessionFactory(@Qualifier("eitctyn2DataSource") DataSource dataSource)
            throws Exception {
        return MyBatisSupport.sqlSessionFactory(dataSource, "classpath*:mapper/eitctyn2/**/*.xml");
    }

    @Bean(TX_MANAGER)
    @Primary
    public DataSourceTransactionManager eitctyn2TransactionManager(@Qualifier("eitctyn2DataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
