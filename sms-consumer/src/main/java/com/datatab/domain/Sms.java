package com.datatab.domain;

import java.util.Date;

import com.datatab.domain.enums.SmsStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;


@Entity
@Table(name = "sms")
@DynamicInsert
@DynamicUpdate
public class Sms {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(unique = true, nullable = false)
    public Long id;

    @NotNull(message = "message is required")
    @Column(nullable = false)
    public String message;

    //phone number with country code prefix
    @NotNull(message = "recipient is required")
    @Column(nullable = false)
    public String recipient;

    //shortcode or alphanumeric
    @NotNull(message = "sender is required")
    @Column(nullable = false)
    public String sender;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "status is required")
    public SmsStatus status;

    public String statusComments;

    public String externalId;

    @Column(nullable = false)
    @NotNull(message = "transmissionTime is required")
    public Date transmissionTime;

    @Column(nullable = false)
    public double cost = 0;
}
