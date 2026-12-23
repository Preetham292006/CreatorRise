package com.example.creatorrise.ui.academy;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.local.entity.CertificateEntity;
import com.example.creatorrise.data.repository.AcademyRepository;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityCertificateBinding;

import java.util.Date;

/**
 * Displays an earned Certificate of Completion for a CreatorRise Academy course.
 * Verified with Room persistence and supports Android native share intent.
 */
public class CertificateActivity extends AppCompatActivity {

    private ActivityCertificateBinding binding;
    private AcademyRepository academyRepository;
    private AuthRepository authRepository;
    private CertificateEntity currentCertificate;
    private long courseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCertificateBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        academyRepository = new AcademyRepository(this);
        authRepository = new AuthRepository(this);

        courseId = getIntent().getLongExtra("course_id", 1);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnDone.setOnClickListener(v -> finish());
        binding.btnShareCertificate.setOnClickListener(v -> shareCertificate());

        loadCertificate();
    }

    private void loadCertificate() {
        long userId = authRepository.getSessionManager().getUserId();
        String currentUserName = authRepository.getSessionManager().getUserName();
        final String learnerName = (currentUserName != null && !currentUserName.isEmpty())
                ? currentUserName : "Creator Pioneer";

        academyRepository.getCertificate(userId, courseId, (certificate, message) -> {
            if (certificate != null) {
                currentCertificate = certificate;
                runOnUiThread(() -> populateUi(certificate));
            } else {
                // Attempt to generate if course was 100% completed
                academyRepository.generateCertificate(userId, courseId, learnerName, (genCert, genMsg) -> {
                    if (genCert != null) {
                        currentCertificate = genCert;
                        runOnUiThread(() -> populateUi(genCert));
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(this, genMsg != null ? genMsg : "Certificate not yet available", Toast.LENGTH_LONG).show();
                            finish();
                        });
                    }
                });
            }
        });
    }

    private void populateUi(CertificateEntity cert) {
        binding.tvLearnerName.setText(cert.getLearnerName());
        binding.tvCourseTitle.setText(cert.getCourseTitle());
        binding.tvCertificateId.setText(cert.getCertificateId());

        String formattedDate = DateFormat.format("MMMM d, yyyy", new Date(cert.getIssuedAt())).toString();
        binding.tvIssueDate.setText(formattedDate);
        binding.tvVerificationStatus.setText(cert.isVerified() ? "SERVER VERIFIED • ACTIVE" : "LOCAL RECORD • PENDING SERVER SYNC");
    }

    private void shareCertificate() {
        if (currentCertificate == null) {
            Toast.makeText(this, "Certificate loading...", Toast.LENGTH_SHORT).show();
            return;
        }

        String statusText = currentCertificate.isVerified() ? "Server Verified" : "Local Verified (Room DB)";
        String shareText = "🎓 I completed \"" + currentCertificate.getCourseTitle()
                + "\" on CreatorRise Academy!\n\n"
                + "Certificate ID: " + currentCertificate.getCertificateId() + "\n"
                + "Issued to: " + currentCertificate.getLearnerName() + "\n"
                + "Verification: " + statusText + "\n"
                + "Learn. Create. Level Up with CreatorRise.";

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, "Share Your CreatorRise Certificate");
        startActivity(shareIntent);
    }
}
