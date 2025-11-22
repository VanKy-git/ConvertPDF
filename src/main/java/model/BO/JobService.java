package model.BO;

import model.BEAN.Job;
import model.DAO.JobDAO;
import model.Worker.ConversionQueue;
import java.sql.SQLException;
import java.io.InputStream;

public class JobService {

    private final JobDAO jobDAO = new JobDAO();
    private final S3Service s3Service = new S3Service();

    public Job processNewJob(int userId, String objectKey, InputStream fileStream, long fileSize) throws Exception {

        s3Service.uploadFile(objectKey, fileStream, fileSize);

        int jobId = jobDAO.createJob(userId, objectKey, "WAITING");

        Job newJob = new Job(userId, objectKey);
        newJob.setJobId(jobId);

        ConversionQueue.enqueue(newJob);

        return newJob;
    }

    public Job getJobStatus(int jobId) throws SQLException {
        return jobDAO.getJobById(jobId);
    }
}