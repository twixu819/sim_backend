package ua.pl.poe.sim.config;

import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.lookup.JndiDataSourceLookup;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Objects;
import java.util.Properties;

// Not in use. Reading datasource from properties.
// @Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "ua.pl.poe.sim.repository", entityManagerFactoryRef = "simEntityManagerFactory", transactionManagerRef = "simTransactionManager")
public class DataSourceConfig {

    @Bean
    DataSource dataSource() {
        JndiDataSourceLookup lookup = new JndiDataSourceLookup();
        lookup.setResourceRef(true);
        return lookup.getDataSource("java:/DS_SIM");
    }

    @Bean(name = "jpaVendorAdapter")
    JpaVendorAdapter jpaVendorAdapter() {
        HibernateJpaVendorAdapter jpaVendorAdapter = new HibernateJpaVendorAdapter();
        jpaVendorAdapter.setShowSql(true);
        jpaVendorAdapter.setGenerateDdl(true);
        jpaVendorAdapter.setDatabase(org.springframework.orm.jpa.vendor.Database.POSTGRESQL);
        return jpaVendorAdapter;
    }

    @Bean(name = "hibernatePropertiesPg")
    Properties getHibernatePropertiesPg() {
        Properties properties = new Properties();
        properties.setProperty("hibernate.hbm2ddl.auto", "none");
        properties.setProperty("hibernate.show_sql", "false");
        properties.setProperty("hibernate.format_sql", "false");
        properties.setProperty("hibernate.generate_statistics", "false");
        properties.setProperty("hibernate.highlight_sql", "false");
        return properties;
    }

    @Bean(name = "simEntityManagerFactory")
    LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setPersistenceUnitName("ENERGY");
        em.setDataSource(dataSource());
        em.setPackagesToScan("ua.pl.poe.sim.entity");
        em.setJpaVendorAdapter(jpaVendorAdapter());
        em.setJpaProperties(getHibernatePropertiesPg());
        return em;
    }

    @Bean(name = "simTransactionManager")
    JpaTransactionManager getTransactionManager() {
        return new JpaTransactionManager(Objects.requireNonNull(entityManagerFactory().getObject()));
    }
}
