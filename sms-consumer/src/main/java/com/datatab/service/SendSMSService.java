package com.datatab.service;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.africastalking.AfricasTalking;
import com.africastalking.SmsService;
import com.africastalking.sms.Recipient;
import com.datatab.domain.Sms;
import com.datatab.domain.enums.SmsStatus;
import com.datatab.properties.SmsConsumerProperties;
import com.datatab.repository.SmsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class SendSMSService {
    private final SmsRepository smsRepository;
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;

    public SendSMSService(SmsRepository smsRepository, SmsConsumerProperties smsConsumerProperties, ObjectMapper objectMapper) {
        AfricasTalking.initialize(smsConsumerProperties.africasTalkingUsername(), smsConsumerProperties.africasTalkingPassword());
        this.smsRepository = smsRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${com.datatab.send-sms-queue-name}", groupId = "${com.datatab.send-sms-queue-group-id}")
    public void sendSMSFromQueue(String smsString) {
        Sms sms = null;
        try {
            sms = objectMapper.readValue(smsString, Sms.class);
            SmsService atSmsService = AfricasTalking.getService(AfricasTalking.SERVICE_SMS);
            log.info("sending sms via africastalking");
            List<Recipient> response = atSmsService.send(sms.message, "RMG", new String[]{sms.recipient}, true);
            sms.status = SmsStatus.SENT;
            log.info("sending sms response {}", response);
            if (!response.isEmpty()) {
                Recipient recipient = response.getFirst();
                sms.externalId = recipient.messageId;
                if (!recipient.status.equals("Success")) {
                    sms.status = SmsStatus.FAILED;
                    sms.statusComments = recipient.status;
                } else {
                    sms.status = SmsStatus.SENT;
                }
                sms.cost = Double.parseDouble(recipient.cost.split(" ")[1]);
            }


        } catch (Exception e) {
            log.error("error processing sms", e);
            if (sms != null) {
                sms.status = SmsStatus.FAILED;
                sms.statusComments = e.getMessage();
            }
        }
        try {
            update(sms);
        } catch (Exception e) {
            log.error("error saving ");
        }

    }

    public Sms update(Sms sms) throws Exception {
        smsRepository.findById(sms.id).orElseThrow(() -> new Exception("sms not found"));
        return smsRepository.save(sms);
    }


    public Optional<Sms> findByExternalId(String externalId) {
        return smsRepository.findByExternalId(externalId);
    }

    public void receiveSmsCallback(Map<String, String> queryParams, InetSocketAddress remoteAddress) {
        try {
            var status = queryParams.get("status");
            var id = queryParams.get("id");
            var failureReason = queryParams.get("failureReason");
            log.info("received sms delivery report from {} with id {}, status {} and failureReason {}", remoteAddress, id, status, failureReason);
            Sms sms = findByExternalId(id).orElseThrow(() -> new Exception("sms not found"));
            sms.status = SmsStatus.valueOf(status);
            if (failureReason != null && !failureReason.isEmpty())
                sms.statusComments = failureReason;
            var updated = update(sms);
            log.info("sms with id {} updated successfully", updated.id);
        } catch (Exception e) {
            log.error("error receiving sms callback", e);
        }
    }
}
