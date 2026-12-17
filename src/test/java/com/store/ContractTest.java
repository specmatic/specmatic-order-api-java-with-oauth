package com.store;

import com.store.model.DB;
import com.store.testsupport.MockTokenServer;
import io.specmatic.enterprise.SpecmaticContractTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

public class ContractTest implements SpecmaticContractTest {
    static {
        System.setProperty("filter", "PATH!=/health");
        System.setProperty("DEMO_SPECMATIC_LICENSE_FILE",
                java.nio.file.Path.of(System.getProperty("user.home"), ".specmatic", "specmatic-license.txt").toString());
    }

    private static ConfigurableApplicationContext context;
    private static final MockTokenServer tokenServer = new MockTokenServer();

    @BeforeAll
    public static void setUp() throws java.io.IOException {
        tokenServer.start();
        DB.INSTANCE.resetDB();
        System.setProperty("KEYCLOAK_BASE_URL", tokenServer.baseUrl());
        context = SpringApplication.run(Application.class);
    }

    @AfterAll
    public static void tearDown() {
        System.clearProperty("KEYCLOAK_BASE_URL");
        System.clearProperty("DEMO_SPECMATIC_LICENSE_FILE");
        System.clearProperty("filter");
        tokenServer.stop();
        if (context != null) {
            context.close();
        }
    }
}
