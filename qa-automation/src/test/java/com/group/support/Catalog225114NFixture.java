package com.group.support;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group.api.ApiClient;
import io.restassured.response.Response;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.opentest4j.TestAbortedException;

/** Owns only the records created for a single catalog scenario. */
public class Catalog225114NFixture implements AutoCloseable {
    private static final String PLANTS = "/api/admin/plants";
    private static final String CATEGORIES = "/api/admin/categories";

    private final TestContext ctx;
    private final String suffix = UUID.randomUUID().toString().substring(0, 8);
    private final Deque<String> created = new ArrayDeque<>();
    private final Map<String, Long> categoryIds = new HashMap<>();
    private FileChannel lockChannel;
    private FileLock lock;

    public Catalog225114NFixture(TestContext ctx) {
        this.ctx = ctx;
    }

    public void createFourPlants() throws IOException {
        requireEmptyCatalog();
        long outdoor = category("Outdoor", null);
        long indoor = category("Indoor", null);
        long roses = category("Roses", outdoor);
        long mosses = category("Mosses", indoor);
        long ferns = category("Ferns", indoor);
        // Insertion order differs from both worksheet sort orders.
        plant("Moss Gamma", mosses, "90.00", 4);
        plant("Fern Beta", ferns, "80.00", 1);
        plant("Rose Delta", roses, "150.00", 5);
        plant("Fern Alpha", ferns, "120.50", 0);
    }

    public void createThirteenPlants() throws IOException {
        requireEmptyCatalog();
        long ferns = category("Ferns", category("Indoor", null));
        for (int number = 13; number >= 1; number--) {
            plant(String.format(Locale.ROOT, "M1 Plant %02d", number), ferns, "50.00", 5);
        }
    }

    public String plantName(String workbookName) {
        return workbookName + " " + suffix;
    }

    public String categoryName(String workbookName) {
        return workbookName + suffix.substring(0, 3);
    }

    public long categoryId(String workbookName) {
        return categoryIds.get(workbookName);
    }

    private void requireEmptyCatalog() throws IOException {
        lockChannel = FileChannel.open(Path.of("target", "catalog-225114N.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            lock = lockChannel.tryLock();
        } catch (OverlappingFileLockException e) {
            throw new TestAbortedException("Another 225114N scenario is using this workspace's catalog.", e);
        }
        if (lock == null) {
            throw new TestAbortedException("Another 225114N test run is using this workspace's catalog.");
        }
        requireEmpty(PLANTS);
        requireEmpty(CATEGORIES);
    }

    private void requireEmpty(String path) {
        Response response;
        try {
            response = ApiClient.get(path, ctx.adminToken());
        } catch (RuntimeException | AssertionError e) {
            throw new TestAbortedException("Isolated catalog precondition: app or admin login unavailable.", e);
        }
        if (response.statusCode() != 200 || !Integer.valueOf(0).equals(response.path("data.totalElements"))) {
            throw new TestAbortedException("Isolated catalog precondition: " + path
                    + " must report zero records. Use a dedicated empty schema. HTTP "
                    + response.statusCode() + "; totalElements="
                    + (response.statusCode() == 200 ? response.path("data.totalElements") : "unavailable"));
        }
    }

    private long category(String name, Long parentId) {
        String fixtureName = categoryName(name);
        Map<String, ?> body = parentId == null ? Map.of("name", fixtureName)
                : Map.of("name", fixtureName, "parentId", parentId);
        long id = create(CATEGORIES, body);
        categoryIds.put(name, id);
        return id;
    }

    private void plant(String name, long categoryId, String price, int stock) {
        create(PLANTS, Map.of("name", plantName(name), "categoryId", categoryId,
                "price", new BigDecimal(price), "quantity", stock));
    }

    private long create(String path, Map<String, ?> body) {
        Response response = ApiClient.post(path, body, ctx.adminToken());
        if (response.statusCode() != 201) {
            throw new TestAbortedException("Isolated catalog fixture creation failed at " + path
                    + ". HTTP " + response.statusCode() + ": " + response.asString());
        }
        long id = response.jsonPath().getLong("data.id");
        created.push(path + "/" + id);
        return id;
    }

    @Override
    public void close() throws IOException {
        try {
            StringBuilder failures = new StringBuilder();
            for (String path : created) {
                try {
                    Response response = ApiClient.delete(path, ctx.adminToken());
                    if (response.statusCode() != 200 && response.statusCode() != 404) {
                        failures.append(path).append(": ").append(response.statusLine())
                                .append(' ').append(response.asString()).append(System.lineSeparator());
                    }
                } catch (RuntimeException e) {
                    failures.append(path).append(": ").append(e.getMessage()).append(System.lineSeparator());
                }
            }
            assertTrue(failures.isEmpty(), () -> "Catalog fixture cleanup failed:\n" + failures);
        } finally {
            try {
                if (lock != null) {
                    lock.release();
                }
            } finally {
                if (lockChannel != null) {
                    lockChannel.close();
                }
            }
        }
    }
}
