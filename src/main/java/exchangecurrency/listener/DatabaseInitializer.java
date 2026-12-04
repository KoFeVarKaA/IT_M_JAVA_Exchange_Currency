package exchangecurrency.listener;

import exchangecurrency.config.DatabaseManager;
import exchangecurrency.dao.jdbc.JdbcDaoCurrencies;
import exchangecurrency.dao.jdbc.JdbcDaoRates;
import exchangecurrency.entity.Currency;
import exchangecurrency.entity.Rate;
import exchangecurrency.exeptons.DatabaseException;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.bridge.SLF4JBridgeHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebListener
public class DatabaseInitializer implements ServletContextListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseInitializer.class);
    private static final JdbcDaoCurrencies daoCurrencies = new JdbcDaoCurrencies();
    private static final JdbcDaoRates daoRates = new JdbcDaoRates();

    private static final String CREATE_TABLE_CURRENCIES = """
            CREATE TABLE IF NOT EXISTS currencies(
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  code VARCHAR(30),
                  fullName VARCHAR(40),
                  sign VARCHAR(5)
                );
            """;
    private static final String DROP_TABLE_CURRENCIES = "DROP TABLE IF EXISTS currencies;";
    private static final String CREATE_TABLE_RATES = """
                CREATE TABLE IF NOT EXISTS rates(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                baseCurrencyId INTEGER,
                targetCurrencyId INTEGER,
                rate NUMERIC(12, 6),
                UNIQUE (baseCurrencyId, targetCurrencyId),
                FOREIGN KEY (baseCurrencyId) REFERENCES currencies(id) ON DELETE RESTRICT,
                FOREIGN KEY (targetCurrencyId) REFERENCES currencies(id) ON DELETE RESTRICT
                );
                """;
    private static final String DROP_TABLE_RATES = "DROP TABLE IF EXISTS rates;";


    @Override
    public void contextInitialized(ServletContextEvent sce) {
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();
        LOGGER.info("Приложение разворачивается в Smart Tomcat. Инициализация...");

        DatabaseManager.init();
        initDataBase();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DatabaseManager.close();
    }

    private static void initDataBase(){
        try {
            //dropTables();
            createTables();

            if (daoCurrencies.isEmpty()) {
                daoCurrencies.post(new Currency(
                        0, "USD", "United States dollar", "$"
                ));
                daoCurrencies.post(new Currency(
                        1, "EUR", "Euro", "€"
                ));
                daoCurrencies.post(new Currency(
                        2, "RUB", "Russian Ruble", "₽"
                ));
            }
            if (daoRates.isEmpty()) {
                daoRates.post(new Rate(
                        0,
                        daoCurrencies.getIdByCode("USD").getAsInt(),
                        daoCurrencies.getIdByCode("RUB").getAsInt(),
                        new BigDecimal("1.00")
                ));
            }
        } catch (DatabaseException e) {
            LOGGER.error("Не удалось инициализировать базу данных", e);
            System.exit(500);
        }
    }

    private static void createTables() {
        try (Connection conn = DatabaseManager.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(CREATE_TABLE_CURRENCIES)) {
            stmt.executeUpdate();
            LOGGER.debug("Таблица Currency успешно инициализирована");
        } catch (SQLException exception) {
            String message = "Ошибка создания таблицы Currency";
            LOGGER.error(message);
            throw new DatabaseException(message);
        }

        try (Connection conn = DatabaseManager.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(CREATE_TABLE_RATES)) {
            stmt.executeUpdate();
            LOGGER.debug("Таблица Rates успешно инициализирована");
        } catch (SQLException exception) {
            String message = "Ошибка создания таблицы Rates";
            LOGGER.error(message);
            throw new DatabaseException(message, exception);
        }
    }

    private static void dropTables() {
        try (Connection conn = DatabaseManager.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(DROP_TABLE_CURRENCIES)) {
            stmt.executeUpdate();
            LOGGER.debug("Таблица Currencies успешно удалена");
        } catch (SQLException exception) {
            LOGGER.error("Ошибка удаления таблицы currency: {}", exception.getMessage());
            throw new DatabaseException(
                    "Ошибка удаления таблицы currency:" + exception.getMessage());
        }

        try (Connection conn = DatabaseManager.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(DROP_TABLE_RATES)) {
            stmt.executeUpdate();
            LOGGER.debug("Таблица Rates успешно удалена");
        } catch (SQLException exception) {
            LOGGER.error("Ошибка удаления таблицы Rates: {}", exception.getMessage());
            throw new DatabaseException(
                    "Ошибка удаления таблицы Rates:" + exception.getMessage(), exception);
        }
    }
}
