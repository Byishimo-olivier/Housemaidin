package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.Contract;
import com.example.maidrecruiting.domain.Job;
import com.example.maidrecruiting.domain.User;
import com.example.maidrecruiting.dto.CreateContractRequest;
import com.example.maidrecruiting.domain.enums.ContractStatus;
import com.example.maidrecruiting.domain.enums.SalaryType;
import com.example.maidrecruiting.repository.ContractRepository;
import com.example.maidrecruiting.repository.JobRepository;
import com.example.maidrecruiting.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContractService {

    private final ContractRepository contractRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ContractService(ContractRepository contractRepository, JobRepository jobRepository, UserRepository userRepository, NotificationService notificationService) {
        this.contractRepository = contractRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public Contract createContract(CreateContractRequest req, String employerEmail) {
        User employer = userRepository.findByEmail(employerEmail).orElseThrow(() -> new IllegalArgumentException("Employer not found"));
        Job job = jobRepository.findById(req.getJobId()).orElseThrow(() -> new IllegalArgumentException("Job not found"));
        if (!job.getEmployer().getId().equals(employer.getId())) throw new SecurityException("Not allowed");
        User maid = userRepository.findById(req.getMaidId()).orElseThrow(() -> new IllegalArgumentException("Maid not found"));

        Contract c = Contract.builder()
                .job(job)
                .employer(employer)
                .maid(maid)
                .title(req.getTitle())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .salary(req.getSalary())
                .salaryType(req.getSalaryType() != null ? SalaryType.fromString(req.getSalaryType()) : null)
                .terms(req.getTerms())
                .status(ContractStatus.DRAFT)
                .build();
        Contract saved = contractRepository.save(c);
        // Notify the maid about the new contract
        notificationService.createNotification(maid.getId(), com.example.maidrecruiting.domain.enums.NotificationType.CONTRACT, "New contract created", "A contract has been created for you: " + saved.getTitle(), saved.getId());
        return saved;
    }

    public List<Contract> listByEmployer(String employerEmail) {
        User employer = userRepository.findByEmail(employerEmail).orElseThrow(() -> new IllegalArgumentException("Employer not found"));
        return contractRepository.findAll().stream().filter(c -> c.getEmployer().getId().equals(employer.getId())).toList();
    }

    @Transactional
    public Contract terminateContract(Integer contractId, String employerEmail) {
        Contract c = contractRepository.findById(contractId).orElseThrow(() -> new IllegalArgumentException("Contract not found"));
        if (!c.getEmployer().getEmail().equals(employerEmail)) throw new SecurityException("Not allowed");
        c.setStatus(ContractStatus.TERMINATED);
        Contract saved = contractRepository.save(c);
        notificationService.createNotification(c.getMaid().getId(), com.example.maidrecruiting.domain.enums.NotificationType.CONTRACT, "Contract terminated", "A contract has been terminated: " + saved.getTitle(), saved.getId());
        return saved;
    }

    public byte[] renderContractAttachment(Integer contractId) {
        Contract c = contractRepository.findById(contractId).orElseThrow(() -> new IllegalArgumentException("Contract not found"));
        StringBuilder sb = new StringBuilder();
        sb.append("Contract: ").append(c.getTitle()).append("\n");
        sb.append("Employer: ").append(c.getEmployer().getEmail()).append("\n");
        sb.append("Maid: ").append(c.getMaid().getEmail()).append("\n");
        sb.append("Start: ").append(c.getStartDate()).append("\n");
        sb.append("End: ").append(c.getEndDate()).append("\n");
        sb.append("Salary: ").append(c.getSalary()).append("\n\n");
        sb.append(c.getTerms() == null ? "" : c.getTerms());
        return sb.toString().getBytes();
    }
}
