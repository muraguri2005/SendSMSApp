package com.datatab.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.security.Principal;
import java.util.List;

import com.datatab.controller.dto.SmsDto;
import com.datatab.domain.Sms;
import com.datatab.mapper.SmsMapper;
import com.datatab.mapper.SmsMapperImpl;
import com.datatab.properties.SmsProducerProperties;
import com.datatab.repository.SmsRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(classes = {SmsService.class, SmsRepository.class, ObjectMapper.class, SmsMapperImpl.class})
public class SmsServiceTests {
    @MockitoBean
    private SmsRepository smsRepository;
    @Autowired
    private SmsService smsService;
    @MockitoBean
    private SmsProducerProperties smsProducerProperties;
    @MockitoBean
    private KafkaTemplate<String, String> kafkaTemplate;
    @MockitoBean
    private Principal principal;
    private final SmsDto smsDto = new SmsDto();
    @Autowired
    private SmsMapper smsMapper;

    @BeforeEach
    void setUp() {
        when(principal.getName()).thenReturn("admin");
        smsDto.message = "New world is coming";
        smsDto.recipient = "+254100100000";
        smsDto.id = 1L;
        var mockSms = smsMapper.smsDtoToSms(smsDto);
        mockSms.id = 1L;
        when(smsRepository.save(any())).thenReturn(mockSms);
        when(smsRepository.findAll(Pageable.ofSize(1))).thenReturn(new PageImpl<>(List.of(new Sms()), Pageable.ofSize(1), 1));
    }

    @Test
    void testSmsFunctionality() {
        var created = smsService.create(smsDto, principal);
        Assertions.assertEquals(created.message, smsDto.message);
        Assertions.assertEquals(created.recipient, smsDto.recipient);
    }

    @Test
    void testFindAll() {
        var smsList = smsService.findAll(Pageable.ofSize(1));
        Assertions.assertFalse(smsList.isEmpty());
    }
}
