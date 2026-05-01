package com.example.projectmanagement.web.rest;

import com.example.projectmanagement.domain.ReportComment;
import com.example.projectmanagement.repository.ReportCommentRepository;
import com.example.projectmanagement.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.example.projectmanagement.domain.ReportComment}.
 */
@RestController
@RequestMapping("/api/report-comments")
@Transactional
public class ReportCommentResource {

    private static final Logger LOG = LoggerFactory.getLogger(ReportCommentResource.class);

    private static final String ENTITY_NAME = "reportComment";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ReportCommentRepository reportCommentRepository;

    public ReportCommentResource(ReportCommentRepository reportCommentRepository) {
        this.reportCommentRepository = reportCommentRepository;
    }

    /**
     * {@code POST  /report-comments} : Create a new reportComment.
     *
     * @param reportComment the reportComment to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new reportComment, or with status {@code 400 (Bad Request)} if the reportComment has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ReportComment> createReportComment(@Valid @RequestBody ReportComment reportComment) throws URISyntaxException {
        LOG.debug("REST request to save ReportComment : {}", reportComment);
        if (reportComment.getId() != null) {
            throw new BadRequestAlertException("A new reportComment cannot already have an ID", ENTITY_NAME, "idexists");
        }
        reportComment = reportCommentRepository.save(reportComment);
        return ResponseEntity.created(new URI("/api/report-comments/" + reportComment.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, reportComment.getId().toString()))
            .body(reportComment);
    }

    /**
     * {@code PUT  /report-comments/:id} : Updates an existing reportComment.
     *
     * @param id the id of the reportComment to save.
     * @param reportComment the reportComment to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated reportComment,
     * or with status {@code 400 (Bad Request)} if the reportComment is not valid,
     * or with status {@code 500 (Internal Server Error)} if the reportComment couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReportComment> updateReportComment(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ReportComment reportComment
    ) throws URISyntaxException {
        LOG.debug("REST request to update ReportComment : {}, {}", id, reportComment);
        if (reportComment.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, reportComment.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!reportCommentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        reportComment = reportCommentRepository.save(reportComment);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, reportComment.getId().toString()))
            .body(reportComment);
    }

    /**
     * {@code PATCH  /report-comments/:id} : Partial updates given fields of an existing reportComment, field will ignore if it is null
     *
     * @param id the id of the reportComment to save.
     * @param reportComment the reportComment to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated reportComment,
     * or with status {@code 400 (Bad Request)} if the reportComment is not valid,
     * or with status {@code 404 (Not Found)} if the reportComment is not found,
     * or with status {@code 500 (Internal Server Error)} if the reportComment couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ReportComment> partialUpdateReportComment(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ReportComment reportComment
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ReportComment partially : {}, {}", id, reportComment);
        if (reportComment.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, reportComment.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!reportCommentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ReportComment> result = reportCommentRepository
            .findById(reportComment.getId())
            .map(existingReportComment -> {
                if (reportComment.getTimestamp() != null) {
                    existingReportComment.setTimestamp(reportComment.getTimestamp());
                }
                if (reportComment.getText() != null) {
                    existingReportComment.setText(reportComment.getText());
                }

                return existingReportComment;
            })
            .map(reportCommentRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, reportComment.getId().toString())
        );
    }

    /**
     * {@code GET  /report-comments} : get all the reportComments.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of reportComments in body.
     */
    @GetMapping("")
    public List<ReportComment> getAllReportComments() {
        LOG.debug("REST request to get all ReportComments");
        return reportCommentRepository.findAll();
    }

    /**
     * {@code GET  /report-comments/:id} : get the "id" reportComment.
     *
     * @param id the id of the reportComment to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the reportComment, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReportComment> getReportComment(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ReportComment : {}", id);
        Optional<ReportComment> reportComment = reportCommentRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(reportComment);
    }

    /**
     * {@code DELETE  /report-comments/:id} : delete the "id" reportComment.
     *
     * @param id the id of the reportComment to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReportComment(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ReportComment : {}", id);
        reportCommentRepository.deleteById(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
