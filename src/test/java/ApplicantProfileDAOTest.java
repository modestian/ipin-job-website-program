import com.scu.ipin.bean.ApplicantProfile;
import com.scu.ipin.dao.ApplicantProfileDAO;
import com.scu.ipin.dao.impl.ApplicantProfileDAOImpl;
import com.scu.ipin.util.DBUtils;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ApplicantProfileDAOTest {

    private static Connection connection;
    private static ApplicantProfileDAO dao;
    private static Integer testProfileId;

    @BeforeAll
    static void init() throws SQLException {
        connection = DBUtils.getConnection();
        dao = new ApplicantProfileDAOImpl(connection);
    }

    @AfterAll
    static void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    @Order(1)
    void testInsert() {
        ApplicantProfile profile = new ApplicantProfile();
        profile.setApplicantId(3);  // 确保数据库里有 applicant_id=1
        profile.setIntendedPosition("Java开发工程师");
        profile.setExpectedSalary("10k-15k");
        profile.setPreferredCity("成都");
        profile.setEmploymentType("全职");
        profile.setAvailability("随时");
        profile.setSelfIntro("热爱编程，勤奋好学");

        int id = dao.insert(profile);
        testProfileId = id;
        assertTrue(id > 0, "插入失败，ID应大于0");
    }

    @Test
    @Order(2)
    void testFindById() {
        ApplicantProfile profile = dao.findById(testProfileId);
        assertNotNull(profile, "根据ID查询不到数据");
        assertEquals("Java开发工程师", profile.getIntendedPosition());
    }

    @Test
    @Order(3)
    void testUpdate() {
        ApplicantProfile profile = dao.findById(testProfileId);
        assertNotNull(profile);
        profile.setExpectedSalary("15k-20k");
        int updated = dao.update(profile);
        assertEquals(1, updated);

        ApplicantProfile updatedProfile = dao.findById(testProfileId);
        assertEquals("15k-20k", updatedProfile.getExpectedSalary());
    }

    @Test
    @Order(4)
    void testFindByPreferredCity() {
        List<ApplicantProfile> list = dao.findByPreferredCity("成都");
        assertNotNull(list);
        assertTrue(list.size() > 0);
    }

    @Test
    @Order(5)
    void testDeleteById() {
        int deleted = dao.deleteById(testProfileId);
        assertEquals(1, deleted);

        ApplicantProfile profile = dao.findById(testProfileId);
        assertNull(profile, "删除后查询应为空");
    }
}
