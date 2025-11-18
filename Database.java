import java.sql.Connection;
import java.sql.DriverManager;

public class Database {

    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/charitydb", 
                "root", 
                "1729"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
        return conn;
    }
}
