package com.bank.cards.billing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Начисление по карте, полученное из биллинга.
 * Статус PROCESSED — обработано корректно, FAILED — требует ручной проводки.
 */
@Entity
@Table(name = "card_billings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardBilling {

    public static final String STATUS_PROCESSED = "PROCESSED";
    public static final String STATUS_FAILED = "FAILED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Карта, по которой пришло начисление (может быть неизвестной). */
    @Column(name = "card_id")
    private Long cardId;

    /** Идентификатор начисления в биллинге. */
    @Column(name = "billing_id", nullable = false, length = 64)
    private String billingId;

    @Column(name = "amount", precision = 12, scale = 2)
    private BigDecimal amount;

    /** PROCESSED или FAILED. */
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    /** Причина отказа для FAILED-записей. */
    @Column(name = "reason", length = 200)
    private String reason;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;
}
