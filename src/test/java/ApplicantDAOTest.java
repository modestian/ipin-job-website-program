import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.ApplicantDAO;
import com.scu.ipin.dao.impl.ApplicantDAOImpl;
import com.scu.ipin.util.DBUtils;
import org.junit.jupiter.api.*;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ApplicantDAOTest {

    private static Connection conn;
    private static ApplicantDAO dao;
    private static int testApplicantId;

    @BeforeAll
    static void setup() throws Exception {
        conn = DBUtils.getConnection();
        dao = new ApplicantDAOImpl(conn);
    }

    @AfterAll
    static void teardown() throws Exception {
        if (conn != null) {
            conn.close();
        }
    }

    @Test
    @Order(1)
    void testInsert() {
        Applicant applicant = new Applicant("testuser", "testuser@example.com", "123456");
        applicant.setRealname("测试用户");
        applicant.setState("启用");

        int id = dao.insert(applicant);
        testApplicantId = id;
        assertTrue(id > 0, "插入失败，ID应大于0");
    }

    @Test
    @Order(2)
    void testFindById() {
        Applicant applicant = dao.findById(testApplicantId);
        assertNotNull(applicant, "根据ID查询应有结果");
        assertEquals("testuser", applicant.getName());
    }

    @Test
    @Order(3)
    void testFindByEmail() {
        Applicant applicant = dao.findByEmail("testuser@example.com");
        assertNotNull(applicant);
        assertEquals(testApplicantId, applicant.getApplicantId());
    }

    @Test
    @Order(4)
    void testUpdate() {
        Applicant applicant = dao.findById(testApplicantId);
        applicant.setRealname("测试用户-修改");
        int result = dao.update(applicant);
        assertEquals(1, result);

        Applicant updated = dao.findById(testApplicantId);
        assertEquals("测试用户-修改", updated.getRealname());
    }

    @Test
    @Order(5)
    void testValidateLogin() {
        Applicant loginUser = dao.validateLogin("testuser@example.com", "123456");
        assertNotNull(loginUser);
        assertEquals(testApplicantId, loginUser.getApplicantId());
    }

    @Test
    @Order(6)
    void testDeleteById() {
        int result = dao.deleteById(testApplicantId);
        assertEquals(1, result);

        Applicant deleted = dao.findById(testApplicantId);
        assertNull(deleted, "删除后应查不到数据");
    }
}
