package com.example.creatorrise.data.remote.dto.trends;

import com.google.gson.annotations.SerializedName;

/**
 * Trusted Backend Verification Metadata Contract for Milestone 1.6.
 *
 * Defines the cryptographically authenticated provenance contract emitted
 * exclusively by the trusted CreatorRise backend auditing engine.
 *
 * Android clients must validate this contract before granting VERIFIED status to any trend record.
 * A client must NEVER grant VERIFIED status based on keyword heuristics or plain DTO fields.
 */
public class BackendVerificationMetadata {

    @SerializedName("trend_id")
    public String trendId;

    @SerializedName("allowed_data_origin")
    public String allowedDataOrigin; // "LIVE_API", "PUBLIC_DATA"

    @SerializedName("source_identity")
    public String sourceIdentity;

    @SerializedName("source_reference")
    public String sourceReference; // Specific canonical HTTPS URL or DOI

    @SerializedName("evidence_digest")
    public String evidenceDigest; // SHA-256 digest or audit hash of corroborated evidence

    @SerializedName("first_observed_timestamp")
    public long firstObservedTimestamp;

    @SerializedName("last_updated_timestamp")
    public long lastUpdatedTimestamp;

    @SerializedName("verification_status")
    public String verificationStatus; // "VERIFIED"

    @SerializedName("audited_by")
    public String auditedBy; // Recognized backend auditing authority (e.g. "creatorrise-provenance-engine-v1")

    @SerializedName("signature")
    public String signature; // Cryptographic HMAC-SHA256 signature authenticating payload

    public BackendVerificationMetadata() {}

    public BackendVerificationMetadata(String trendId, String allowedDataOrigin,
                                       String sourceIdentity, String sourceReference,
                                       String evidenceDigest, long firstObservedTimestamp,
                                       long lastUpdatedTimestamp, String verificationStatus,
                                       String auditedBy, String signature) {
        this.trendId = trendId;
        this.allowedDataOrigin = allowedDataOrigin;
        this.sourceIdentity = sourceIdentity;
        this.sourceReference = sourceReference;
        this.evidenceDigest = evidenceDigest;
        this.firstObservedTimestamp = firstObservedTimestamp;
        this.lastUpdatedTimestamp = lastUpdatedTimestamp;
        this.verificationStatus = verificationStatus;
        this.auditedBy = auditedBy;
        this.signature = signature;
    }
}
