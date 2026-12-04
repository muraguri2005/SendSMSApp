package com.datatab.controller;

import java.security.Principal;

import com.datatab.controller.dto.SmsDto;
import com.datatab.service.SmsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;


@RestController
@RequestMapping("/sms")
public class SmsController {
    final SmsService smsService;

    public SmsController(SmsService smsService) {
        this.smsService = smsService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Mono<SmsDto> saveSms(@RequestBody @Valid SmsDto smsDto, @AuthenticationPrincipal Principal principal) {
        return Mono.just(smsService.create(smsDto, principal));
    }

    @GetMapping
    Mono<Page<SmsDto>> getSmsList(Pageable pageable) {
        return Mono.just(smsService.findAll(pageable));
    }
}
