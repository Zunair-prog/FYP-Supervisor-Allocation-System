package com.zunair.fyp_supervisor_allocation.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.zunair.fyp_supervisor_allocation.entity.FypGroup;
import com.zunair.fyp_supervisor_allocation.entity.FypGroupMember;
import com.zunair.fyp_supervisor_allocation.entity.FypProposal;
import com.zunair.fyp_supervisor_allocation.repository.FypGroupMemberRepository;
import com.zunair.fyp_supervisor_allocation.repository.FypProposalRepository;

@Service
public class FypProposalService {

    private final FypProposalRepository proposalRepository;
    private final FypGroupMemberRepository memberRepository;

    @Value("${app.upload.dir:uploads/fyp-proposals}")
    private String uploadDir;

    public FypProposalService(
            FypProposalRepository proposalRepository,
            FypGroupMemberRepository memberRepository) {
        this.proposalRepository = proposalRepository;
        this.memberRepository = memberRepository;
    }

    // Upload proposal - Group Leader Only
    public FypProposal uploadProposal(String email, MultipartFile file) {

        FypGroupMember membership = memberRepository
                .findByStudentEmailAndIsLeaderTrue(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Only group leaders can upload proposals."));

        FypGroup group = membership.getFypGroup();

        if (proposalRepository.findByFypGroupGroupId(
                group.getGroupId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Proposal already uploaded. Changes are not allowed.");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file.");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size must not exceed 10 MB.");
        }

        String originalName = file.getOriginalFilename();
        String lowerName = originalName == null
                ? "" : originalName.toLowerCase();

        if (!lowerName.endsWith(".pdf")
                && !lowerName.endsWith(".docx")) {
            throw new IllegalArgumentException(
                    "Only PDF and DOCX files are allowed.");
        }

        try {
            byte[] signature = file.getInputStream().readNBytes(5);

            if (lowerName.endsWith(".pdf")) {
                String header = new String(
                        signature, StandardCharsets.US_ASCII);

                if (!header.startsWith("%PDF-")) {
                    throw new IllegalArgumentException(
                            "Invalid PDF file.");
                }
            } else {
                if (signature.length < 2
                        || signature[0] != 'P'
                        || signature[1] != 'K') {
                    throw new IllegalArgumentException(
                            "Invalid DOCX file.");
                }
            }

            Path directory = Paths.get(uploadDir)
                    .toAbsolutePath().normalize();

            Files.createDirectories(directory);

            String extension = lowerName.endsWith(".pdf")
                    ? ".pdf" : ".docx";

            String storedName = UUID.randomUUID() + extension;
            Path destination = directory.resolve(storedName);

            Files.copy(file.getInputStream(), destination);

            FypProposal proposal = new FypProposal();
            proposal.setFypGroup(group);
            proposal.setFileName(
                    Paths.get(originalName).getFileName().toString());
            proposal.setFilePath(destination.toString());

            return proposalRepository.save(proposal);

        } catch (IOException e) {
            throw new IllegalArgumentException("File upload failed.");
        }
    }

    // Get proposal status for group leader
    public Optional<FypProposal> getMyProposal(String email) {

        return memberRepository
                .findByStudentEmailAndIsLeaderTrue(email)
                .flatMap(membership ->
                        proposalRepository.findByFypGroupGroupId(
                                membership.getFypGroup().getGroupId()));
    }

    // Supervisor proposal access
    public FypProposal getProposalForSupervisor(
            Integer proposalId, String email) {

        FypProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Proposal not found."));

        if (proposal.getFypGroup().getAssignedSupervisor() == null) {
            throw new IllegalArgumentException(
                    "No supervisor is assigned to this group.");
        }

        String assignedSupervisorEmail = proposal.getFypGroup()
                .getAssignedSupervisor()
                .getUser()
                .getEmail();

        if (!email.equalsIgnoreCase(assignedSupervisorEmail)) {
            throw new IllegalArgumentException(
                    "You are not authorized to access this proposal.");
        }

        return proposal;
    }
}