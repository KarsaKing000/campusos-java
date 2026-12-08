package com.campusos.career.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campusos.career.entity.CareerInterviewEntity;
import com.campusos.career.entity.CareerJobEntity;
import com.campusos.career.entity.ResumeVersionEntity;
import com.campusos.career.mapper.CareerInterviewMapper;
import com.campusos.career.mapper.CareerJobMapper;
import com.campusos.career.mapper.ResumeVersionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CareerService {
    private final CareerJobMapper jobMapper;
    private final CareerInterviewMapper interviewMapper;
    private final ResumeVersionMapper resumeMapper;

    public CareerService(CareerJobMapper jobMapper, CareerInterviewMapper interviewMapper, ResumeVersionMapper resumeMapper) {
        this.jobMapper = jobMapper;
        this.interviewMapper = interviewMapper;
        this.resumeMapper = resumeMapper;
    }

    @Transactional
    public CareerJobEntity createJob(Long ownerId, String company, String title, String jdContent, String skills, String status) {
        LocalDateTime now = LocalDateTime.now();
        CareerJobEntity job = new CareerJobEntity();
        job.ownerId = ownerId; job.company = company.trim(); job.title = title.trim(); job.jdContent = jdContent;
        job.skills = skills == null ? "" : skills; job.status = status == null || status.isBlank() ? "SAVED" : status.toUpperCase();
        job.createdAt = now; job.updatedAt = now; jobMapper.insert(job); return job;
    }

    public List<CareerJobEntity> listJobs(Long ownerId) {
        return jobMapper.selectList(Wrappers.<CareerJobEntity>lambdaQuery().eq(CareerJobEntity::getOwnerId, ownerId)
                .orderByDesc(CareerJobEntity::getCreatedAt));
    }

    @Transactional
    public CareerInterviewEntity addInterview(Long ownerId, Long jobId, LocalDateTime at, String notes, String result) {
        CareerInterviewEntity interview = new CareerInterviewEntity();
        interview.ownerId = ownerId; interview.jobId = jobId; interview.interviewAt = at;
        interview.notes = notes == null ? "" : notes; interview.result = result;
        interview.createdAt = LocalDateTime.now(); interview.updatedAt = interview.createdAt;
        interviewMapper.insert(interview); return interview;
    }

    @Transactional
    public ResumeVersionEntity addResume(Long ownerId, String title, String content) {
        Integer next = resumeMapper.selectList(Wrappers.<ResumeVersionEntity>lambdaQuery().eq(ResumeVersionEntity::getOwnerId, ownerId))
                .stream().map(resume -> resume.versionNo == null ? 0 : resume.versionNo).max(Integer::compareTo).orElse(0) + 1;
        ResumeVersionEntity resume = new ResumeVersionEntity(); resume.ownerId = ownerId; resume.title = title.trim();
        resume.content = content; resume.versionNo = next; resume.createdAt = LocalDateTime.now(); resumeMapper.insert(resume); return resume;
    }
}
