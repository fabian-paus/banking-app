package de.paus.banking.demo.logic;

import de.paus.banking.demo.data.AccountEntity;
import de.paus.banking.demo.data.AccountRepository;
import de.paus.banking.demo.data.BalanceChangeEntity;
import de.paus.banking.demo.data.BalanceChangeRepository;
import de.paus.banking.demo.logic.exceptions.AccountNotFoundException;
import de.paus.banking.demo.logic.exceptions.InvalidBalanceException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Implements the business logic for handling accounts and balances.
 * <p>
 * Special requirements:
 *  - Depositing money to an unknown account number creates a new account
 *  - The balance of an account is not allowed to get below zero
 */
@Service
@Transactional
public class AccountService {
    private static final BigDecimal MIN_ACCOUNT_BALANCE = BigDecimal.ZERO;
    // We store the balance as NUMERIC(19, 2), which gives a maximum value of 10^17 - 1
    private static final BigDecimal MAX_ACCOUNT_BALANCE = BigDecimal.TEN.pow(17).subtract(BigDecimal.ONE);

    private static final int BALANCE_INTEGER_DIGITS = 17;
    private static final int BALANCE_DECIMAL_PLACES = 2;

    private final AccountRepository accountRepository;
    private final BalanceChangeRepository balanceChangeRepository;

    public AccountService(AccountRepository accountRepository,
                          BalanceChangeRepository balanceChangeRepository) {
        this.accountRepository = accountRepository;
        this.balanceChangeRepository = balanceChangeRepository;
    }

    public List<AccountEntity> getAllAccounts() {
        return this.accountRepository.findAll();
    }

    public AccountEntity getAccount(String number) {
        AccountEntity account = this.accountRepository.findAccountEntityByNumber(number);
        if (account == null) {
            throw new AccountNotFoundException(number);
        }
        return account;
    }

    public AccountEntity deposit(String number, BigDecimal amount) {
        AccountEntity account = getOrCreateAccount(number);
        changeBalance(account, amount, "DEPOSIT");

        return account;
    }

    public AccountEntity withdraw(String number, BigDecimal amount) {
        AccountEntity account = getAccount(number);
        changeBalance(account, amount.negate(), "WITHDRAW");

        return account;
    }

    public AccountEntity transfer(String sourceNumber, String targetNumber, BigDecimal amount) {
        AccountEntity source = getAccount(sourceNumber);
        // Should transfer into a non-existing account create it?
        AccountEntity target = getOrCreateAccount(targetNumber);

        changeBalance(source, amount.negate(), "TRANSFER");
        changeBalance(target, amount, "TRANSFER");

        return source;
    }

    public Page<BalanceChangeEntity> getAccountHistory(String number, Pageable pageable) {
        AccountEntity account = this.accountRepository.findAccountEntityByNumber(number);
        if (account == null) {
            throw new AccountNotFoundException(number);
        }

        return this.balanceChangeRepository.findAllByAccount(account, pageable);
    }

    private AccountEntity getOrCreateAccount(String number) {
        AccountEntity foundAccount = this.accountRepository.findAccountEntityByNumber(number);
        if (foundAccount != null) {
            return foundAccount;
        }

        // Create the account if it does not exist
        AccountEntity newAccount = new AccountEntity();
        newAccount.number = number;
        newAccount.balance = BigDecimal.ZERO;
        return newAccount;
    }

    private void changeBalance(AccountEntity account, BigDecimal change, String type) {
        BigDecimal newBalance = account.balance.add(change);
        if (newBalance.compareTo(MIN_ACCOUNT_BALANCE) < 0) {
            throw new InvalidBalanceException("New balance cannot be below zero");
        }
        if (newBalance.compareTo(MAX_ACCOUNT_BALANCE) > 0) {
            throw new InvalidBalanceException("New balance must be below 10^17");
        }
        if (!fitsIntoNumeric(newBalance)) {
            throw new InvalidBalanceException("New balance does not fit into database column");
        }

        account.balance = newBalance;
        this.accountRepository.save(account);

        saveBalanceChange(account, change, type);
    }

    private void saveBalanceChange(AccountEntity account, BigDecimal amount, String type) {

        BalanceChangeEntity change = new BalanceChangeEntity();
        change.account = account;
        change.amount = amount;
        change.type = type;
        change.timestamp = OffsetDateTime.now();

        this.balanceChangeRepository.save(change);
    }

    private static boolean fitsIntoNumeric(BigDecimal value) {
        if (value == null) return false;

        BigDecimal normalized = value.stripTrailingZeros();

        int scale = normalized.scale();
        int precision = normalized.precision();
        int integerDigits = precision - scale;

        return integerDigits <= BALANCE_INTEGER_DIGITS && scale <= BALANCE_DECIMAL_PLACES;
    }

}
