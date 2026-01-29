package de.paus.banking.demo.api;

import de.paus.banking.demo.logic.AccountService;
import de.paus.banking.demo.api.model.*;
import de.paus.banking.demo.data.AccountEntity;
import de.paus.banking.demo.data.BalanceChangeEntity;
import de.paus.banking.demo.logic.exceptions.AccountNotFoundException;
import de.paus.banking.demo.logic.exceptions.InvalidBalanceException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Offers access to the account service via an HTTP API.
 * <p>
 * Features:
 *  - Deposit money into an account
 *  - Withdraw money from an account
 *  - Transfer money from one account to another
 *  - Get the current balance of an account
 *  - Get the history of balance changes for an account
 */
@Tag(name = "Account", description = "Reading and modifying account balances")
@RestController
@RequestMapping(value = "api", produces = "application/json")
public class ApiController {

    private final AccountService service;

    public ApiController(AccountService service) {
        this.service = service;
    }

    @Operation(summary = "Get all accounts")
    @GetMapping("/accounts")
    public AccountReferenceList getAccounts() {

        List<AccountEntity> accounts = this.service.getAllAccounts();
        return AccountReferenceList.from(accounts);
    }

    @Operation(summary = "Get the balance of an account")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Found the account"),
            @ApiResponse(responseCode = "404", description = "Account number not found")
    })
    @GetMapping("/accounts/{number}")
    public Account getAccount(@PathVariable String number) {

        AccountEntity accountEntity = this.service.getAccount(number);
        return Account.from(accountEntity);
    }

    @Operation(
            summary = "Deposit money into an account",
            description = "If the account does not exist, it will be created and the money deposited into it."
    )
    @PostMapping("/accounts/{number}/deposit")
    public Account deposit(@PathVariable String number, @Valid @RequestBody DepositRequest body) {

        AccountEntity accountEntity = this.service.deposit(number, body.amount);
        return Account.from(accountEntity);
    }

    @Operation(summary = "Withdraw money from an account")
    @ApiResponse(responseCode = "400", description = "New balance was invalid, e.g. below zero")
    @PostMapping("/accounts/{number}/withdraw")
    public Account withdraw(@PathVariable String number, @Valid @RequestBody WithdrawRequest body) {

        AccountEntity accountEntity = this.service.withdraw(number, body.amount);
        return Account.from(accountEntity);
    }

    @Operation(summary = "Get the history of balance changes for an account")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Found the account"),
            @ApiResponse(responseCode = "404", description = "Account number not found")
    })
    @Tag(name = "History", description = "API for reading account balance history")
    @GetMapping("/accounts/{number}/history")
    public AccountHistory getAccountHistory(@PathVariable String number,
                                            @PageableDefault(value = 5, sort = "timestamp", direction = Sort.Direction.DESC)
                                            Pageable pageable) {

        Page<BalanceChangeEntity> changes = this.service.getAccountHistory(number, pageable);
        return AccountHistory.from(changes);
    }

    @Operation(summary = "Transfer money between two accounts")
    @ApiResponse(responseCode = "400", description = "New balance was invalid, e.g. below zero")
    @PostMapping("/accounts/{number}/transfer")
    public Account transfer(@PathVariable String number, @Valid @RequestBody TransferRequest body) {

        AccountEntity account = this.service.transfer(number, body.targetNumber, body.amount);
        return Account.from(account);
    }

    @ExceptionHandler(InvalidBalanceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CustomError handleInvalidBalance(InvalidBalanceException ex) {
        return new CustomError(ex.getMessage());
    }

    @ExceptionHandler(AccountNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CustomError handleAccountNotFound(AccountNotFoundException ex) {
        return new CustomError(ex.getMessage());
    }

}
