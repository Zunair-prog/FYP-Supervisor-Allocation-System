package com.zunair.fyp_supervisor_allocation.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Principal;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.zunair.fyp_supervisor_allocation.entity.FypProposal;
import com.zunair.fyp_supervisor_allocation.service.FypProposalService;

@RestController
@RequestMapping("/api")
public class FypProposalController {

    private final FypProposalService proposalService;

    public FypProposalController(FypProposalService proposalService) {
        this.proposalService = proposalService;
    }

    // Student proposal upload
    @PostMapping("/student/proposal/upload")
    public ResponseEntity<?> uploadProposal(
            @RequestParam("file") MultipartFile file,
            Principal principal) {

        try {
            var proposal = proposalService.uploadProposal(
                    principal.getName(), file);

            return ResponseEntity.ok(
                    "Proposal uploaded successfully: "
                            + proposal.getFileName());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get proposal upload status
    @GetMapping("/student/proposal/status")
    public ResponseEntity<?> getProposalStatus(Principal principal) {

        return proposalService.getMyProposal(principal.getName())
                .<ResponseEntity<?>>map(proposal -> ResponseEntity.ok(
                        Map.of(
                                "uploaded", true,
                                "proposalId", proposal.getProposalId(),
                                "fileName", proposal.getFileName(),
                                "uploadedAt", proposal.getUploadedAt()
                        )
                ))
                .orElseGet(() -> ResponseEntity.ok(
                        Map.of("uploaded", false)
                ));
    }

    // Assigned supervisor downloads proposal
    @GetMapping("/supervisor/proposal/{proposalId}/download")
    public ResponseEntity<?> downloadProposal(
            @PathVariable Integer proposalId,
            Principal principal) {

        try {
            FypProposal proposal =
                    proposalService.getProposalForSupervisor(
                            proposalId, principal.getName());

            Path filePath = Path.of(proposal.getFilePath())
                    .toAbsolutePath().normalize();

            if (!Files.isRegularFile(filePath)
                    || !Files.isReadable(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());

            String contentType = proposal.getFileName()
                    .toLowerCase()
                    .endsWith(".pdf")
                    ? "application/pdf"
                    : "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.attachment()
                                    .filename(proposal.getFileName())
                                    .build().toString()
                    )
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(403).body(e.getMessage());

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body("Unable to download proposal.");
        }
    }
}