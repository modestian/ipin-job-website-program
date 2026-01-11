import com.scu.ipin.bean.User;
import com.scu.ipin.dao.UserDAO;
import com.scu.ipin.dao.impl.UserDAOImpl;
import com.scu.ipin.util.DBUtils;
import org.junit.jupiter.api.*;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserDAOTest {

    private static Connection conn;
    private static UserDAO userDAO;
    private static int insertedUserId;

    @BeforeAll
    public static void setup() throws Exception {
        conn = DBUtils.getConnection();
        userDAO = new UserDAOImpl(conn);
    }

    @Test
    @Order(1)
    public void testInsert() throws Exception {
        User user = new User();
        user.setName("张三");
        user.setEmail("zhangsan@example.com");
        user.setPassword("123456");
        user.setRealname("张三丰");
        user.setRole("管理员");
        user.setState("启用");

        insertedUserId = userDAO.insert(user);
        assertTrue(insertedUserId > 0, "插入后ID应大于0");
        System.out.println("用户插入成功 ID: " + insertedUserId);
    }

    @Test
    @Order(2)
    public void testFindById() throws Exception {
        User user = userDAO.findById(insertedUserId);
        assertNotNull(user);
        assertEquals("张三", user.getName());
        assertEquals("管理员", user.getRole());
        System.out.println("按ID查找用户：" + user);
    }

    @Test
    @Order(3)
    public void testValidateLogin() throws Exception {
        User loginUser = userDAO.validateLogin("zhangsan@example.com", "123456");
        assertNotNull(loginUser);
        assertEquals(insertedUserId, loginUser.getUserId());

        User failUser = userDAO.validateLogin("zhangsan@example.com", "wrongpass");
        assertNull(failUser);
    }

    @Test
    @Order(4)
    public void testUpdateAndDelete() throws Exception {
        User user = userDAO.findById(insertedUserId);
        user.setRealname("张三丰改");
        user.setState("禁用");

        boolean updated = userDAO.update(user);
        assertTrue(updated);

        User updatedUser = userDAO.findById(insertedUserId);
        assertEquals("张三丰改", updatedUser.getRealname());
        assertEquals("禁用", updatedUser.getState());

        boolean deleted = userDAO.delete(insertedUserId);
        assertTrue(deleted);

        User deletedUser = userDAO.findById(insertedUserId);
        assertNull(deletedUser);
    }

    @AfterAll
    public static void tearDown() throws Exception {
        if (conn != null) conn.close();
    }
}


