package com.datatab.controller;

import java.net.InetSocketAddress;

import com.datatab.service.SendSMSService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/sms")
public class SmsController {
    private final SendSMSService sendSMSService;

    public SmsController(SendSMSService sendSMSService) {
        this.sendSMSService = sendSMSService;
    }

    @Operation(hidden = true)
    @PostMapping("/processdeliveryreport")
    @ResponseStatus(HttpStatus.OK)
    void processDeliveryResponse(ServerHttpRequest request) {
        InetSocketAddress remoteAddress = request.getRemoteAddress();
        sendSMSService.receiveSmsCallback(request.getQueryParams().toSingleValueMap(), remoteAddress);
    }
}
