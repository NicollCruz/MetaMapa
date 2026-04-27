package ar.edu.utn.frba.dds.config;

import jdk.jfr.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(entityManagerFactoryRef = "dinamicaEntityManagerFactory", transactionManagerRef = "dinamicaTransactionManager",
            basePackages = { "ar.edu.utn.frba.dds.repositories.dinamica"})
public class DinamicaConfig {

    @Autowired
    private Environment env;

    @Bean(name = "dinamicaDataSource")
    public DataSource dinamicaDataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl(env.getProperty("dinamica.datasource.url"));
        dataSource.setUsername(env.getProperty("dinamica.datasource.username"));
        dataSource.setPassword(env.getProperty("dinamica.datasource.password"));
        dataSource.setDriverClassName(Objects.requireNonNull(env.getProperty("dinamica.datasource.driver-class-name")));

        return dataSource;
    }

    @Bean(name = "dinamicaEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean dinamicaEntityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dinamicaDataSource());
        em.setPackagesToScan("ar.edu.utn.frba.dds.dinamica_entities");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);

        Map<String,Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", env.getProperty("dinamica.jpa.hibernate.ddl-auto"));
        properties.put("hibernate.show-sql", env.getProperty("dinamica.jpa.show-sql"));
        properties.put("hibernate.dialect", env.getProperty("dinamica.jpa.properties.hibernate.dialect"));
        properties.put("hibernate.format_sql", env.getProperty("dinamica.jpa.properties.hibernate.format_sql"));

        em.setJpaPropertyMap(properties);

        return em;
    }

    @Bean(name = "dinamicaTransactionManager")
    public PlatformTransactionManager dinamicaTransactionManager() {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(dinamicaEntityManagerFactory().getObject());

        return transactionManager;
    }

}
