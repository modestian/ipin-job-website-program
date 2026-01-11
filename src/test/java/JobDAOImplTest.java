import com.scu.ipin.bean.Job;
import com.scu.ipin.dao.JobDAO;
import com.scu.ipin.dao.impl.JobDAOImpl;
import org.junit.jupiter.api.*;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JobDAOImplTest {

    private JobDAO jobDAO;

    @BeforeEach
    void setUp() {
        jobDAO = new JobDAOImpl();
    }

    @Test
    void testAddAndGetJobById() throws SQLException {
        Job job = new Job(1, "Java开发工程师", 3, "10k-15k", "成都", "负责Java后端开发", new Date(), "开放");
        jobDAO.insert(job);

        List<Job> jobs = jobDAO.findByCompanyId(1);
        assertFalse(jobs.isEmpty());

        Job lastInserted = jobs.get(jobs.size() - 1);
        Job jobFromDb = jobDAO.findById(lastInserted.getJobId());

        assertNotNull(jobFromDb);
        assertEquals("Java开发工程师", jobFromDb.getName());
    }

    @Test
    void testUpdateJob() throws SQLException {
        List<Job> jobs = jobDAO.findByCompanyId(1);
        assertFalse(jobs.isEmpty());

        Job job = jobs.get(jobs.size() - 1);
        job.setName("后端开发工程师");
        job.setState("关闭");
        jobDAO.update(job);

        Job updated = jobDAO.findById(job.getJobId());
        assertEquals("后端开发工程师", updated.getName());
        assertEquals("关闭", updated.getState());
    }

    @Test
    void testGetAllJobs() throws SQLException {
        List<Job> allJobs = jobDAO.findAll();
        assertNotNull(allJobs);
        assertTrue(allJobs.size() >= 0);
    }

    @Test
    void testDeleteJob() throws SQLException {
        Job job = new Job(1, "临时职位", 1, "8k", "远程", "测试删除", new Date(), "开放");
        jobDAO.insert(job);

        List<Job> jobs = jobDAO.findByCompanyId(1);
        Job last = jobs.get(jobs.size() - 1);

        jobDAO.delete(last.getJobId());

        Job deleted = jobDAO.findById(last.getJobId());
        assertNull(deleted);
    }
}
