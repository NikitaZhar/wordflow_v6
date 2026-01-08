// ver. 6

package com.wordflow.repository;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.wordflow.model.FlashCard;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

/**
 * DictionaryRepository
 *
 *  - Чтение: вернуть mutable/immutable список или карточку по ID.
 *  - Запись: перезаписать весь список; точечно удалить или upsert одной карточки.
 *  - CRUD methods
 *
 * Потокобезопасность:
 *  - Внутри одного процесса: RW-блокировка; запись эксклюзивная.
 *  - Между процессами: файл сохраняется атомарно (tmp → atomic move), но логические
 *    конфликты разрешаются по схеме "last write wins".
 *
 * Предположения:
 *  - FlashCard — иммутабельная доменная сущность (или как минимум не мутируется извне репозитория).
 */
public final class DictionaryRepository {

    private final ObjectMapper mapper;
    private final Path filePath = Path.of("dictionary.json");
    private final ReentrantReadWriteLock rw = new ReentrantReadWriteLock();

    public DictionaryRepository() {
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    /** Возвращает МУТАБЕЛЬНУЮ копию текущего состояния (ArrayList). */
    public List<FlashCard> fetchAllFlashCards() {
        rw.readLock().lock();
        try {
            return new ArrayList<>(readJSONFile());
        } finally {
            rw.readLock().unlock();
        }
    }

    /** Возвращает ИММУТАБЕЛЬНЫЙ список текущего состояния. */
    public List<FlashCard> fetchDictionarySnapshot() {
        rw.readLock().lock();
        try {
            return List.copyOf(readJSONFile());
        } finally {
            rw.readLock().unlock();
        }
    }

    /** 
     * Find FlashCard by ID 
     * Скорее всего этот метод надо убрать отсюда
     * */
    public Optional<FlashCard> findById(String id) {
        Objects.requireNonNull(id, "id");
        rw.readLock().lock();
        try {
            for (FlashCard card : readJSONFile()) {
                if (id.equals(card.getId())) {
                    return Optional.of(card);
                }
            }
            return Optional.empty();
        } finally {
            rw.readLock().unlock();
        }
    }

    /**
     * Write all cards to disk (tmp → atomic move).
     */
    public void storeAllCards(List<FlashCard> cards) {
        Objects.requireNonNull(cards, "cards");
        rw.writeLock().lock();
        try {
            writeJSONFile(cards);
        } finally {
            rw.writeLock().unlock();
        }
    }

    /**
     * Delete by ID
     */
    public int deleteById(String id) {
        Objects.requireNonNull(id, "id");
        rw.writeLock().lock();
        try {
            List<FlashCard> list = readJSONFile();
            for (int index = 0; index < list.size(); index++) {
                if (id.equals(list.get(index).getId())) {
                    list.remove(index);
                    writeJSONFile(list);
                    return index;
                }
            }
            return -1;
        } finally {
            rw.writeLock().unlock();
        }
    }
    
    /** 
     * INSERT at the beginning 
     * Метод перенесен в Dictionary
     * */
    public int insertCardAtBeginning(FlashCard card) {
        Objects.requireNonNull(card, "card");
        Objects.requireNonNull(card.getId(), "card.id");

        rw.writeLock().lock();
        try {
            List<FlashCard> list = readJSONFile();
            list.add(0, card);
            writeJSONFile(list);
            return 0;
        } finally {
            rw.writeLock().unlock();
        }
    }
    
    /** 
     * INSERT at the end 
     * Метод перенесен в Dictionary
     * */
    public int insertCardAtEnd(FlashCard card) {
        Objects.requireNonNull(card, "card");
        Objects.requireNonNull(card.getId(), "card.id");
        rw.writeLock().lock();
        try {
            List<FlashCard> list = readJSONFile();
            list.add(card);
            writeJSONFile(list);
            return list.size() - 1;
        } finally {
        	rw.writeLock().unlock();
        }
    }
    
    /**
     * INSERT by ID [0..size]
     */
    public void insertAt(FlashCard card, int index) {
        Objects.requireNonNull(card, "card");
        Objects.requireNonNull(card.getId(), "card.id");
        rw.writeLock().lock();
        try {
            List<FlashCard> list = readJSONFile();
            if (index < 0 || index > list.size()) {
                throw new IndexOutOfBoundsException("index=" + index + ", size=" + list.size());
            }
            list.add(index, card);
            writeJSONFile(list);
        } finally {
            rw.writeLock().unlock();
        }
    }

    /**
     * Update FlashCard
     */
    public int updateCard(FlashCard replacement) {
        Objects.requireNonNull(replacement, "replacement");
        Objects.requireNonNull(replacement.getId(), "replacement.id");
        rw.writeLock().lock();
        try {
            List<FlashCard> list = readJSONFile();
            for (int index = 0; index < list.size(); index++) {
                if (replacement.getId().equals(list.get(index).getId())) {
                    list.set(index, replacement);
                    writeJSONFile(list);
                    return index;
                }
            }
            return -1;
        } finally {
            rw.writeLock().unlock();
        }
    }
    
    /** 
     * Read JSON file 
     * */
    private List<FlashCard> readJSONFile() {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try {
            return mapper.readValue(
                    filePath.toFile(),
                    mapper.getTypeFactory().constructCollectionType(List.class, FlashCard.class)
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to load: " + filePath, e);
        }
    }

    /** Записывает все карточки на диск (tmp → atomic move). Выполнять ТОЛЬКО под write lock. */
    private void writeJSONFile(List<FlashCard> cards) {
        Path parent = filePath.getParent();
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path dir = (parent != null) ? parent : Path.of(".");
            Path tmp = Files.createTempFile(dir, "dict-", ".tmp");

            mapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(), cards);

            try {
                Files.move(tmp, filePath, REPLACE_EXISTING, ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, filePath, REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save: " + filePath, e);
        }
    }
}
