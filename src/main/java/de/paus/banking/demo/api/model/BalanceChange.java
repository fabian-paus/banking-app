package de.paus.banking.demo.api.model;

import de.paus.banking.demo.data.BalanceChangeEntity;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public class BalanceChange {
    public enum Type {
        DEPOSIT,
        WITHDRAW,
        TRANSFER,
    }

    @Schema(description = "A unique internal ID for each balance change")
    public String id;

    @Schema(description = "When did the balance change happen?")
    public String timestamp;

    @Schema(description = "What type of balance change occurred? Withdrawal, deposit or transfer")
    public Type type;

    @Schema(description = "How much did the balance change?")
    public BigDecimal amount;

    public static BalanceChange from(BalanceChangeEntity entity) {
        BalanceChange result = new BalanceChange();

        result.id = entity.id.toString();
        result.timestamp = entity.timestamp.toString();
        result.type = Enum.valueOf(Type.class, entity.type);
        result.amount = entity.amount;

        return result;
    }
}
