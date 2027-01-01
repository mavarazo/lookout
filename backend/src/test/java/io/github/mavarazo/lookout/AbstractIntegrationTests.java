package io.github.mavarazo.lookout;

import io.github.mavarazo.lookout.tmdb.service.TmdbService;
import io.restassured.RestAssured;
import org.approvaltests.Approvals;
import org.approvaltests.core.Options;
import org.approvaltests.scrubbers.Scrubbers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import({IntegrationTestsConfig.class, TestDataManagerTestConfig.class})
public class AbstractIntegrationTests {

    @LocalServerPort
    protected int port;

    @Autowired
    protected Clock clock;

    @Autowired
    protected TestDataManager testDataManager;

    @MockitoBean
    protected TmdbService tmdbService;

    @BeforeEach
    protected void setUp() {
        RestAssured.port = port;
    }

    @AfterEach
    protected void tearDown() {
        testDataManager.truncateAll();
    }

    protected void verifyAsJson(final Object o, final String... parameters) {
        final JsonMapper jsonMapper = new JsonMapper();

        final Options options = new Options(Scrubbers::scrubGuid);
        Approvals.verify(
                jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(o),
                Approvals.NAMES.withParameters(options, parameters));
    }
}
