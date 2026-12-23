package ua.edu.sumdu.guestbook;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.h2.jdbcx.JdbcDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

/** Запускається разом із застосунком: готує базу й передає DAO сервлетам. */
@WebListener
public class AppInit implements ServletContextListener {

    static final String DAO_ATTRIBUTE = "commentDao";
    static final String DB_URL = "jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE";

    private static final Logger log = LoggerFactory.getLogger(AppInit.class);

    @Override
    public void contextInitialized(ServletContextEvent event) {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL(DB_URL);
        dataSource.setUser("sa");
        dataSource.setPassword("");

        CommentDao dao = new CommentDao(dataSource);
        try {
            dao.createSchema();
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot initialise database " + DB_URL, e);
        }
        event.getServletContext().setAttribute(DAO_ATTRIBUTE, dao);
        log.info("Database is ready: {}", DB_URL);
    }
}
