package de.paus.banking.demo.api.model;

import de.paus.banking.demo.data.BalanceChangeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "History of balance changes for an account")
public class AccountHistory {
    public final List<BalanceChange> changes = new ArrayList<>();
    @Schema(description = "Pagination information")
    public PagedModel.PageMetadata page;

    public static AccountHistory from(Page<BalanceChangeEntity> entities) {
        AccountHistory result = new AccountHistory();
        for (BalanceChangeEntity entity : entities) {
            result.changes.add(BalanceChange.from(entity));
        }
        result.page = new PagedModel.PageMetadata(
                entities.getSize(),
                entities.getNumber(),
                entities.getTotalElements(),
                entities.getTotalPages()
        );
        return result;
    }
}
