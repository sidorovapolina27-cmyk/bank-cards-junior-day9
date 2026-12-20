package com.bank.cards.card;

import com.bank.cards.transaction.TransactionDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CardStatementDto(
        Long cardId,
        String maskedPan,
        String cardHolderName,
        String productName,
        String currencyCode,
        LocalDateTime periodFrom,
        LocalDateTime periodTo,
        List<TransactionDto> transactions,
        BigDecimal totalCredit,
        BigDecimal totalDebit,
        int operationsCount
) {
}

