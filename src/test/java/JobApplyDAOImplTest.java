import com.scu.ipin.bean.JobApply;
import com.scu.ipin.dao.JobApplyDAO;
import com.scu.ipin.dao.impl.JobApplyDAOImpl;
import org.junit.jupiter.api.*;

import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class JobApplyDAOImplTest {

    private static JobApplyDAO jobApplyDAO;
    private static int testApplyId;

    @BeforeAll
    static void setup() {
        jobApplyDAO = new JobApplyDAOImpl();
    }

    @Test
    @Order(1)
    void testAddJobApply() {
        JobApply jobApply = new JobApply();
        jobApply.setJobId(1);
        jobApply.setApplicantId(2);
        jobApply.setApplyState(0);
        jobApply.setActive(true);
        jobApply.setComment("测试申请");
        jobApplyDAO.addJobApply(jobApply);

        assertTrue(jobApply.getApplyId() > 0);
        testApplyId = jobApply.getApplyId();
    }

    @Test
    @Order(2)
    void testGetJobApplyById() {
        JobApply jobApply = jobApplyDAO.getJobApplyById(testApplyId);
        assertNotNull(jobApply);
        assertEquals(testApplyId, jobApply.getApplyId());
    }

    @Test
    @Order(3)
    void testUpdateJobApply() {
        JobApply jobApply = jobApplyDAO.getJobApplyById(testApplyId);
        jobApply.setApplyState(1);
        jobApply.setActive(false);
        jobApply.setHandleDate(new Timestamp(System.currentTimeMillis()));
        jobApply.setComment("已处理");
        jobApplyDAO.updateJobApply(jobApply);

        JobApply updated = jobApplyDAO.getJobApplyById(testApplyId);
        assertEquals(1, updated.getApplyState());
        assertFalse(updated.isActive());
        assertNotNull(updated.getHandleDate());
        assertEquals("已处理", updated.getComment());
    }

    @Test
    @Order(4)
    void testGetJobApplyByJobId() {
        List<JobApply> list = jobApplyDAO.getJobApplyByJobId(1);
        assertFalse(list.isEmpty());
    }

    @Test
    @Order(5)
    void testGetJobApplyByApplicantId() {
        List<JobApply> list = jobApplyDAO.getJobApplyByApplicantId(1);
        assertFalse(list.isEmpty());
    }

    @Test
    @Order(6)
    void testGetAllJobApplies() {
        List<JobApply> list = jobApplyDAO.getAllJobApplies();
        assertFalse(list.isEmpty());
    }

    @Test
    @Order(7)
    void testDeleteJobApply() {
        jobApplyDAO.deleteJobApply(testApplyId);
        JobApply deleted = jobApplyDAO.getJobApplyById(testApplyId);
        assertNull(deleted);
    }
}
