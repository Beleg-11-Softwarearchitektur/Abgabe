package de.campusbike.adapter.out.persistence;

import de.campusbike.application.port.out.UnitOfWorkPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

@Repository
public class PostgresUnitOfWorkAdapter implements UnitOfWorkPort {
    private final TransactionTemplate transactionTemplate;

    public PostgresUnitOfWorkAdapter(PlatformTransactionManager transactionManager) {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public <T> T ausfuehren(Supplier<T> operation) {
        return transactionTemplate.execute(status -> operation.get());
    }
}
