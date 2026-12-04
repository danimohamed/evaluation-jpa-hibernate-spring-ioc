package ma.projet.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Spring IoC + Hibernate wiring (SessionFactory + declarative transactions).
 * Connection settings come from application.properties and can be overridden with the
 * environment variables DB_URL / DB_USER / DB_PASSWORD / DB_DRIVER / DB_DIALECT.
 */
@Configuration
@ComponentScan(basePackages = "ma.projet")
@EnableTransactionManagement
@PropertySource("classpath:application.properties")
public class AppConfig {

    private final Environment env;

    @Autowired
    public AppConfig(Environment env) {
        this.env = env;
    }

    private String prop(String key, String envName) {
        String value = System.getenv(envName);
        return (value != null && !value.isBlank()) ? value : env.getProperty(key);
    }

    @Bean
    public DataSource dataSource() {
        String url = prop("jdbc.url", "DB_URL");
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        String driver = System.getenv("DB_DRIVER");
        if (driver == null || driver.isBlank()) {
            driver = url.startsWith("jdbc:postgresql") ? "org.postgresql.Driver" : env.getProperty("jdbc.driver");
        }
        dataSource.setDriverClassName(driver);
        dataSource.setUrl(url);
        dataSource.setUsername(prop("jdbc.username", "DB_USER"));
        dataSource.setPassword(prop("jdbc.password", "DB_PASSWORD"));
        return dataSource;
    }

    @Bean
    public LocalSessionFactoryBean sessionFactory(DataSource dataSource) {
        LocalSessionFactoryBean sessionFactory = new LocalSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);
        sessionFactory.setPackagesToScan("ma.projet");

        String url = dataSource.toString();
        String dialect = System.getenv("DB_DIALECT");
        if (dialect == null || dialect.isBlank()) {
            dialect = env.getProperty("hibernate.dialect");
        }
        Properties props = new Properties();
        props.put("hibernate.dialect", dialect);
        props.put("hibernate.show_sql", env.getProperty("hibernate.show_sql", "false"));
        props.put("hibernate.hbm2ddl.auto", env.getProperty("hibernate.hbm2ddl.auto", "update"));
        props.put("hibernate.current_session_context_class", "org.springframework.orm.hibernate5.SpringSessionContext");
        sessionFactory.setHibernateProperties(props);
        return sessionFactory;
    }

    @Bean
    public HibernateTransactionManager transactionManager(org.hibernate.SessionFactory sessionFactory) {
        HibernateTransactionManager txManager = new HibernateTransactionManager();
        txManager.setSessionFactory(sessionFactory);
        return txManager;
    }
}
