package de.paus.banking.demo.logic;

import de.paus.banking.demo.data.AccountEntity;
import de.paus.banking.demo.data.AccountRepository;
import de.paus.banking.demo.data.BalanceChangeEntity;
import de.paus.banking.demo.data.BalanceChangeRepository;
import de.paus.banking.demo.logic.exceptions.AccountNotFoundException;
import de.paus.banking.demo.logic.exceptions.InvalidBalanceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(showSql = false)
class AccountServiceTest {
    @Autowired
    private AccountRepository accounts;
    @Autowired
    private BalanceChangeRepository changes;

    private AccountService service;

    @BeforeEach
    public void setup() {
        accounts.deleteAll();
        changes.deleteAll();

        this.service = new AccountService(accounts, changes);
    }

    @Test
    void creteNewAccount_when_depositingIntoNewNumber() {
        AccountEntity entity = createNewAccount("1234", "500.99");

        assertNotNull(entity.id);
        assertEquals("1234", entity.number);
        assertEquals("500.99", entity.balance.toString());
    }

    @Test
    void changesBalance_when_depositing() {
        createNewAccount("2345", "10.21");

        AccountEntity entity = service.deposit("2345", new BigDecimal("10.21"));
        assertEquals(new BigDecimal("20.42"), entity.balance);

        entity = service.deposit("2345", new BigDecimal("10.21"));
        assertEquals(new BigDecimal("30.63"), entity.balance);
    }

    @Test
    void changesBalance_when_withdrawing() {
        String number = "3456";
        createNewAccount(number, "100.00");

        AccountEntity entity = service.withdraw(number, new BigDecimal("10.10"));
        assertEquals("89.90", entity.balance.toString());

        entity = service.withdraw(number, new BigDecimal("8.20"));
        assertEquals("81.70", entity.balance.toString());
    }

    @Test
    void withdrawingFails_when_balanceBelowZero() {
        createNewAccount("1234", "100");

        assertThrows(InvalidBalanceException.class,
                () -> service.withdraw("1234", new BigDecimal("100.01"))
        );

        // The balance should stay unchanged if an invalid balance would be reached
        AccountEntity after = service.getAccount("1234");
        assertEquals("100", after.balance.toString());
    }

    @Test
    void withdrawingFails_when_accountDoesNotExist() {
        assertThrows(AccountNotFoundException.class,
                () -> service.withdraw("1234", BigDecimal.ONE));
    }

    @Test
    void getAccount_when_itExists() {
        String number = "1234";
        createNewAccount(number, "150.76");

        AccountEntity entity = service.getAccount(number);

        assertNotNull(entity.id);
        assertEquals(number, entity.number);
        assertEquals("150.76", entity.balance.toString());
    }

    @Test
    void getAccountThrows_when_itDoesNotExist() {
        assertThrows(AccountNotFoundException.class, () -> service.getAccount("1234"));
    }

    @Test
    void transfersMoneyFromOneAccountToAnother() {
        createNewAccount("1234", "150");
        createNewAccount("5678", "200");

        AccountEntity source = service.transfer("1234", "5678", new BigDecimal("20.50"));

        assertEquals("1234", source.number);
        assertEquals("129.50", source.balance.toString());

        AccountEntity target = service.getAccount("5678");
        assertEquals("220.50", target.balance.toString());
    }

    private AccountEntity createNewAccount(String number, String initialBalance) {
        assertThrows(AccountNotFoundException.class,  () -> service.getAccount(number));

        BigDecimal depositAmount = new BigDecimal(initialBalance);
        return service.deposit(number, depositAmount);
    }

    @Test
    void accountHistoryContainsDeposit_when_AccountIsCreated() {
        createNewAccount("1234", "100");

        Page<BalanceChangeEntity> page = service.getAccountHistory("1234", PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());

        BalanceChangeEntity entry = page.toList().getFirst();
        assertNotNull(entry.id);
        assertNotNull(entry.timestamp);
        assertEquals("DEPOSIT", entry.type);
        assertEquals("100", entry.amount.toString());
    }

    @Test
    void accountHistoryTracksBalanceChanges() {
        createNewAccount("1234", "100");

        service.withdraw("1234", new BigDecimal("10"));
        service.deposit("1234", new BigDecimal("20"));
        service.withdraw("1234", new BigDecimal("30"));
        service.transfer("1234", "5678", new BigDecimal("40"));

        Page<BalanceChangeEntity> page = service.getAccountHistory("1234",
                PageRequest.of(0, 10,
                        Sort.by(
                                List.of(
                                        Sort.Order.desc("timestamp"),
                                        // Also sort by ID to ensure consistency when timestamps are the same
                                        Sort.Order.desc("id")
                                )
                        )));
        assertEquals(5, page.getTotalElements());

        List<BalanceChangeEntity> entries = page.toList();
        int index = 0;
        {
            BalanceChangeEntity entry = entries.get(index++);
            assertNotNull(entry.id);
            assertNotNull(entry.timestamp);
            assertEquals("TRANSFER", entry.type);
            assertEquals("-40", entry.amount.toString());
        }
        {
            BalanceChangeEntity entry = entries.get(index++);
            assertNotNull(entry.id);
            assertNotNull(entry.timestamp);
            assertEquals("WITHDRAW", entry.type);
            assertEquals("-30", entry.amount.toString());
        }
        {
            BalanceChangeEntity entry = entries.get(index++);
            assertNotNull(entry.id);
            assertNotNull(entry.timestamp);
            assertEquals("DEPOSIT", entry.type);
            assertEquals("20", entry.amount.toString());
        }
        {
            BalanceChangeEntity entry = entries.get(index++);
            assertNotNull(entry.id);
            assertNotNull(entry.timestamp);
            assertEquals("WITHDRAW", entry.type);
            assertEquals("-10", entry.amount.toString());
        }
        {
            BalanceChangeEntity entry = entries.get(index);
            assertNotNull(entry.id);
            assertNotNull(entry.timestamp);
            assertEquals("DEPOSIT", entry.type);
            assertEquals("100", entry.amount.toString());
        }
    }
}