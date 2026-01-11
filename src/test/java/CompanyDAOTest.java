import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.CompanyDAO;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.DBUtils;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CompanyDAOTest {
    
    private static CompanyDAO companyDAO;
    private static Connection connection;
    private static int testCompanyId;
    
    @BeforeAll
    static void setUp() throws SQLException {
        connection = DBUtils.getConnection();
        companyDAO = new CompanyDAOImpl(connection);
    }
    
    @AfterAll
    static void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
    
    @Test
    @Order(1)
    void testInsertCompany() throws SQLException {
        Company company = new Company();
        company.setUserId(1);
        company.setName("测试企业");
        company.setArea("北京");
        company.setSize("100-500人");
        company.setType("互联网");
        company.setBrief("这是一家测试企业");
        company.setViewCount(0);
        
        testCompanyId = companyDAO.insert(company);
        assertTrue(testCompanyId > 0, "企业插入应该成功并返回ID");
    }
    
    @Test
    @Order(2)
    void testFindById() throws SQLException {
        Company found = companyDAO.findById(testCompanyId);
        assertNotNull(found, "应该能找到插入的企业");
        assertEquals("测试企业", found.getName());
        assertEquals(0, found.getViewCount(), "初始浏览次数应该为0");
    }
    
    @Test
    @Order(3)
    void testIncrementViewCount() throws SQLException {
        // 第一次增加浏览次数
        boolean result1 = companyDAO.incrementViewCount(testCompanyId);
        assertTrue(result1, "增加浏览次数应该成功");
        
        // 验证浏览次数已增加
        Company company1 = companyDAO.findById(testCompanyId);
        assertEquals(1, company1.getViewCount(), "浏览次数应该增加到1");
        
        // 第二次增加浏览次数
        boolean result2 = companyDAO.incrementViewCount(testCompanyId);
        assertTrue(result2, "再次增加浏览次数应该成功");
        
        // 验证浏览次数再次增加
        Company company2 = companyDAO.findById(testCompanyId);
        assertEquals(2, company2.getViewCount(), "浏览次数应该增加到2");
    }
    
    @Test
    @Order(4)
    void testIncrementViewCountForNonExistentCompany() throws SQLException {
        // 测试不存在的企业ID
        boolean result = companyDAO.incrementViewCount(99999);
        assertFalse(result, "不存在的企业ID应该返回false");
    }
    
    @Test
    @Order(5)
    void testUpdateCompany() throws SQLException {
        Company company = companyDAO.findById(testCompanyId);
        company.setName("更新后的测试企业");
        company.setViewCount(10);
        
        boolean result = companyDAO.update(company);
        assertTrue(result, "更新企业信息应该成功");
        
        Company updated = companyDAO.findById(testCompanyId);
        assertEquals("更新后的测试企业", updated.getName());
        assertEquals(10, updated.getViewCount());
    }
    
    @Test
    @Order(6)
    void testDeleteCompany() throws SQLException {
        boolean result = companyDAO.delete(testCompanyId);
        assertTrue(result, "删除企业应该成功");
        
        Company deleted = companyDAO.findById(testCompanyId);
        assertNull(deleted, "删除后应该找不到企业");
    }
}
