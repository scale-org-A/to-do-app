package database;

import org.jdbi.v3.core.Jdbi;

import javax.sql.DataSource;

public class JdbiFactory {
    private final DataSource dataSource;

    public JdbiFactory(DataSource ds) {
        this.dataSource = ds;
    }

    public Jdbi createJdbi() {
        return Jdbi.create(dataSource);
    }
}
