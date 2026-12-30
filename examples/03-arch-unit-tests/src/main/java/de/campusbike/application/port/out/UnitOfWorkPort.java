package de.campusbike.application.port.out;

import java.util.function.Supplier;

public interface UnitOfWorkPort {
    <T> T ausfuehren(Supplier<T> operation);
}
