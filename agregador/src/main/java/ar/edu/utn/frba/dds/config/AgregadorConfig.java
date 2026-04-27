package ar.edu.utn.frba.dds.config;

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
@EnableJpaRepositories(entityManagerFactoryRef = "agregadorEntityManagerFactory", transactionManagerRef = "agregadorTransactionManager",
        basePackages = { "ar.edu.utn.frba.dds.repositories.agregador"})
public class AgregadorConfig {

    @Autowired
    private Environment env;

    @Bean(name = "agregadorDataSource")
    public DataSource userDatasource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl(env.getProperty("agregador.datasource.url"));
        dataSource.setUsername(env.getProperty("agregador.datasource.username"));
        dataSource.setPassword(env.getProperty("agregador.datasource.password"));
        dataSource.setDriverClassName(Objects.requireNonNull(env.getProperty("agregador.datasource.driver-class-name")));

        return dataSource;
    }

    @Bean(name = "agregadorEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(userDatasource());
        em.setPackagesToScan("ar.edu.utn.frba.dds.agregador_entities");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);

        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", env.getProperty("agregador.jpa.hibernate.ddl-auto"));
        properties.put("hibernate.show-sql", env.getProperty("agregador.jpa.show-sql"));
        properties.put("hibernate.dialect", env.getProperty("agregador.jpa.properties.hibernate.dialect"));
        properties.put("hibernate.format_sql", env.getProperty("agregador.jpa.properties.hibernate.format_sql"));

        em.setJpaPropertyMap(properties);

        return em;

    }

    @Bean(name = "agregadorTransactionManager")
    public PlatformTransactionManager transactionManager() {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory().getObject());

        return transactionManager;
    }
}
