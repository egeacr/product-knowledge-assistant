package kata.week01.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InMemoryRepositoryTest {

    /**
     * A record is a compact immutable class (week 2 topic). For now read it as:
     * "a final class with two private final fields, a constructor, id() and name() accessors, equals/hashCode/toString".
     */
    record User(Long id, String name) implements Identifiable<Long> {
    }

    private final Repository<User, Long> repository = new InMemoryRepository<>();

    @Test
    @DisplayName("save then findById")
    void saveAndFind() {
        User ada = new User(1L, "Ada");

        assertThat(repository.save(ada)).isEqualTo(ada);
        assertThat(repository.findById(1L)).contains(ada);
        assertThat(repository.findById(99L)).isEmpty();
    }

    @Test
    @DisplayName("saving the same id replaces the entity")
    void saveReplacesExisting() {
        repository.save(new User(1L, "Ada"));
        repository.save(new User(1L, "Ada Lovelace"));

        assertThat(repository.count()).isEqualTo(1);
        assertThat(repository.getById(1L).name()).isEqualTo("Ada Lovelace");
    }

    @Test
    @DisplayName("getById throws a meaningful exception when missing")
    void getByIdThrows() {
        assertThatThrownBy(() -> repository.getById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Entity not found: 99");
    }

    @Test
    @DisplayName("findAll: insertion order, unmodifiable, snapshot")
    void findAllIsOrderedUnmodifiableSnapshot() {
        repository.save(new User(3L, "C"));
        repository.save(new User(1L, "A"));
        repository.save(new User(2L, "B"));

        List<User> all = repository.findAll();
        assertThat(all).extracting(User::id).containsExactly(3L, 1L, 2L);
        assertThatThrownBy(() -> all.add(new User(9L, "X"))).isInstanceOf(UnsupportedOperationException.class);

        repository.save(new User(4L, "D"));
        assertThat(all).hasSize(3);
    }

    @Test
    @DisplayName("existsById, deleteById and count")
    void existsDeleteCount() {
        repository.save(new User(1L, "Ada"));
        repository.save(new User(2L, "Grace"));

        assertThat(repository.existsById(1L)).isTrue();
        repository.deleteById(1L);
        assertThat(repository.existsById(1L)).isFalse();
        assertThat(repository.count()).isEqualTo(1);
        assertThatCode(() -> repository.deleteById(99L)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("save(null) fails fast")
    void saveNullThrows() {
        assertThatThrownBy(() -> repository.save(null)).isInstanceOf(NullPointerException.class);
    }
}
