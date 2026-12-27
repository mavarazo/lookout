package io.github.mavarazo.lookout.domain.entity;

import org.instancio.Instancio;
import org.instancio.InstancioApi;

import static org.instancio.Select.field;

final class EntityFixture {

    private EntityFixture() {}

    static <T> InstancioApi<T> model(final Class<T> type) {
        return Instancio.of(type)
                .ignore(field(AbstractAuditEntity::getId))
                .ignore(field(AbstractAuditEntity::getVersion))
                .ignore(field(AbstractAuditEntity::getCreatedAt))
                .ignore(field(AbstractAuditEntity::getModifiedAt));
    }
}
