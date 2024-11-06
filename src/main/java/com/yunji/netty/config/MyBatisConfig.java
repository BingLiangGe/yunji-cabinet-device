package com.yunji.netty.config;


import com.yunji.netty.util.BeanUtils;
import com.yunji.netty.util.StringUtils;
import org.apache.ibatis.io.VFS;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.boot.autoconfigure.SpringBootVFS;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.springframework.core.io.support.ResourcePatternResolver.CLASSPATH_ALL_URL_PREFIX;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.config
 * @FileName MyBatisConfig.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-30 17:39:01
 * @Description Mybatis支持*匹配扫描包
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-07-30 17:39:01		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Configuration
public class MyBatisConfig {
    static final String DEFAULT_RESOURCE_PATTERN = "**/*.class";
    private static final Logger logs = LoggerFactory.getLogger(MyBatisConfig.class);
    @Autowired
    private Environment env;

    private static void handleResource(List<String> allResult, String typeAliasesPackage) {
        if (BeanUtils.isNotNull(typeAliasesPackage)) {
            return;
        }
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        MetadataReaderFactory metadataReaderFactory = new CachingMetadataReaderFactory(resolver);
        try {
            String[] aliases = typeAliasesPackage.split(",");
            for (String alias : aliases) {
                List<String> result = new ArrayList<>();
                alias = CLASSPATH_ALL_URL_PREFIX + ClassUtils.convertClassNameToResourcePath(alias.trim()) + "/" + DEFAULT_RESOURCE_PATTERN;
                Resource[] resources = resolver.getResources(alias);
                if (BeanUtils.isNotNull(resources)) {
                    continue;
                }

                MetadataReader metadataReader;
                for (Resource resource : resources) {
                    if (!resource.isReadable()) {
                        continue;
                    }
                    metadataReader = metadataReaderFactory.getMetadataReader(resource);
                    try {
                        result.add(Class.forName(metadataReader.getClassMetadata().getClassName()).getPackage().getName());
                    } catch (ClassNotFoundException e) {
                        logs.error("【MyBatis配置】加载配置失败", e);
                    }
                }

                if (BeanUtils.isNotNull(result)) {
                    continue;
                }
                HashSet<String> hashResult = new HashSet<>(result);
                allResult.addAll(hashResult);
            }
        } catch (IOException e) {
            logs.error("【MyBatis配置】加载配置失败", e);
        }
    }

    public static String setTypeAliasesPackage(String typeAliasesPackage) {

        List<String> allResult = new ArrayList<>();
        handleResource(allResult, typeAliasesPackage);
        String message = StringUtils.format("【MyBatis配置】路径扫描错误,参数typeAliasesPackage:{}未找到任何包", typeAliasesPackage);
        Assert.isTrue(BeanUtils.isNull(allResult), message);
        typeAliasesPackage = String.join(",", allResult.toArray(new String[0]));
        return typeAliasesPackage;
    }

    public Resource[] resolveMapperLocations(String[] mapperLocations) {
        ResourcePatternResolver resourceResolver = new PathMatchingResourcePatternResolver();
        List<Resource> resources = new ArrayList<>();
        if (mapperLocations != null) {
            for (String mapperLocation : mapperLocations) {
                try {
                    Resource[] mappers = resourceResolver.getResources(mapperLocation);
                    resources.addAll(Arrays.asList(mappers));
                } catch (IOException e) {
                    // ignore
                }
            }
        }
        return resources.toArray(new Resource[0]);
    }

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        String configLocation = env.getProperty("mybatis.configLocation");
        String mapperLocations = env.getProperty("mybatis.mapperLocations");
        String typeAliasesPackage = env.getProperty("mybatis.typeAliasesPackage");
        typeAliasesPackage = setTypeAliasesPackage(typeAliasesPackage);
        VFS.addImplClass(SpringBootVFS.class);

        final SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);
        sessionFactory.setTypeAliasesPackage(typeAliasesPackage);
        sessionFactory.setMapperLocations(resolveMapperLocations(StringUtils.split(mapperLocations, ",")));
        sessionFactory.setConfigLocation(new DefaultResourceLoader().getResource(configLocation));
        return sessionFactory.getObject();
    }
}