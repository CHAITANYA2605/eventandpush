package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.config.TrackerProperties;
import com.trackercom.mainbackend.dto.CreateCampaignRequest;
import com.trackercom.mainbackend.model.CampaignStatus;
import com.trackercom.mainbackend.model.PushCampaign;
import com.trackercom.mainbackend.repository.PushCampaignRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PushCampaignService {

    private final TrackerProperties trackerProperties;
    private final PushCampaignRepository pushCampaignRepository;
    private final RestTemplate restTemplate;

    public PushCampaign create(String companyId, CreateCampaignRequest request) {
        CampaignStatus status = request.getScheduledAt() == null ? CampaignStatus.SENT : CampaignStatus.SCHEDULED;
        PushCampaign campaign = pushCampaignRepository.save(PushCampaign.builder()
                .companyId(companyId)
                .createdByMemberId(request.getCreatedByMemberId())
                .name(request.getName())
                .title(request.getTitle())
                .body(request.getBody())
                .targetUserIds(request.getTargetUserIds())
                .data(request.getData())
                .status(status)
                .scheduledAt(request.getScheduledAt())
                .sentAt(status == CampaignStatus.SENT ? Instant.now() : null)
                .createdAt(Instant.now())
                .build());

        if (status == CampaignStatus.SENT) {
            sendNow(campaign);
        }
        return campaign;
    }

    public List<PushCampaign> list(String companyId) {
        return pushCampaignRepository.findByCompanyIdOrderByCreatedAtDesc(companyId);
    }

    public PushCampaign sendNow(String campaignId) {
        PushCampaign campaign = pushCampaignRepository.findById(campaignId)
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));
        sendNow(campaign);
        campaign.setStatus(CampaignStatus.SENT);
        campaign.setSentAt(Instant.now());
        return pushCampaignRepository.save(campaign);
    }

    private void sendNow(PushCampaign campaign) {
        String path = campaign.getTargetUserIds() == null || campaign.getTargetUserIds().isEmpty()
                ? "/api/v1/notifications/send"
                : "/api/v1/notifications/sendtomulti";
        Map<String, Object> payload = Map.of(
                "companyId", campaign.getCompanyId(),
                "userId", campaign.getTargetUserIds() == null ? "" : campaign.getTargetUserIds(),
                "title", campaign.getTitle(),
                "body", campaign.getBody(),
                "data", campaign.getData() == null ? Map.of("companyId", campaign.getCompanyId()) : campaign.getData()
        );

        try {
            restTemplate.postForEntity(trackerProperties.getPushServiceUrl() + path, payload, String.class);
        } catch (Exception ex) {
            log.warn("Could not forward campaign {} to push service: {}", campaign.getId(), ex.getMessage());
        }
    }
}
