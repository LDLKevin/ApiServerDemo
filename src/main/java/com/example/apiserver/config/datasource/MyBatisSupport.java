package com.example.apiserver.config.datasource;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

/**
 * 各 data source 共用的 SqlSessionFactory 建立邏輯。
 * <p>
 * 因為 SqlSessionFactory 是手動建立的，application.yml 中的 {@code mybatis.*} 屬性不會生效，
 * MyBatis 全域設定請改在這裡調整。
 */
final class MyBatisSupport {

    private MyBatisSupport() {
    }

    static SqlSessionFactory sqlSessionFactory(DataSource dataSource, String mapperLocationPattern) throws Exception {
        var factory = new SqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setMapperLocations(new PathMatchingResourcePatternResolver().getResources(mapperLocationPattern));

        var configuration = new org.apache.ibatis.session.Configuration();
        configuration.setMapUnderscoreToCamelCase(true);
        factory.setConfiguration(configuration);

        return factory.getObject();
    }
}
