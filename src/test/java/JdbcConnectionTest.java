
import com.scu.ipin.util.DBUtils;
import java.sql.Connection;
import java.sql.SQLException;

public class JdbcConnectionTest {
    public static void main(String[] args) {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("数据库连接成功！");
            } else {
                System.out.println("数据库连接失败！");
            }
        } catch (SQLException e) {
            System.err.println("数据库连接异常，请检查配置或数据库服务。");
        } finally {
            DBUtils.close(conn, null, null);
            System.out.println("数据库连接已关闭。");
        }
    }
} 