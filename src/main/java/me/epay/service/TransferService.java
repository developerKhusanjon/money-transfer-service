package me.epay.service;

import lombok.RequiredArgsConstructor;
import me.epay.dto.TransferRequest;
import me.epay.model.Account;
import me.epay.model.TransferRecord;
import me.epay.model.TransferStatus;
import me.epay.repo.AccountRepository;
import me.epay.repo.TransferRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRecordRepository transferRecordRepository;

    @Transactional
    public TransferRecord transferMoney(TransferRequest request, String idempotencyKey) {
        // 1. Check Idempotency
        var existingTransfer = transferRecordRepository.findByIdempotencyKey(idempotencyKey);
        if (existingTransfer.isPresent()) {
            return existingTransfer.get();
        }

        // 2. Validate Accounts
        Account sourceAccount = accountRepository.findByAccountNumber(request.getSourceAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));

        Account destAccount = accountRepository.findByAccountNumber(request.getDestinationAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Destination account not found"));

        // 3. Validate Balance
        if (sourceAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        // 4. Perform Transfer
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(request.getAmount()));
        destAccount.setBalance(destAccount.getBalance().add(request.getAmount()));

        accountRepository.save(sourceAccount);
        accountRepository.save(destAccount);

        // 5. Record Transaction
        TransferRecord record = new TransferRecord();
        record.setIdempotencyKey(idempotencyKey);
        record.setSourceAccountNumber(request.getSourceAccountNumber());
        record.setDestinationAccountNumber(request.getDestinationAccountNumber());
        record.setAmount(request.getAmount());
        record.setTimestamp(LocalDateTime.now());
        record.setStatus(TransferStatus.SUCCESS);

        return transferRecordRepository.save(record);
    }

}
