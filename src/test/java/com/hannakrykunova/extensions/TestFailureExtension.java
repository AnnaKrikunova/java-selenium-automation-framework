package com.hannakrykunova.extensions;

import com.hannakrykunova.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.opentest4j.TestAbortedException;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.function.Supplier;

public final class TestFailureExtension
        implements TestExecutionExceptionHandler, LifecycleMethodExecutionExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(TestFailureExtension.class);

    private final Supplier<WebDriver> driverSupplier;

    public TestFailureExtension(Supplier<WebDriver> driverSupplier) {
        this.driverSupplier = driverSupplier;
    }

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable failure) throws Throwable {
        recordFailure(context, failure);
        throw failure;
    }

    @Override
    public void handleBeforeEachMethodExecutionException(ExtensionContext context, Throwable failure) throws Throwable {
        recordFailure(context, failure);
        throw failure;
    }

    @Override
    public void handleAfterEachMethodExecutionException(ExtensionContext context, Throwable failure) throws Throwable {
        recordFailure(context, failure);
        throw failure;
    }

    private void recordFailure(ExtensionContext context, Throwable failure) {
        if (failure instanceof TestAbortedException) {
            return;
        }

        String displayName = context.getDisplayName();
        LOGGER.error("{} failed ({})", displayName, failure.getClass().getSimpleName());
        attachEvidence(failure, "error details", () -> {
            var trace = new StringWriter();
            failure.printStackTrace(new PrintWriter(trace));
            Allure.addAttachment("Error details", trace.toString());
        });

        WebDriver driver = driverSupplier.get();
        if (driver != null) {
            attachEvidence(failure, "page URL",
                    () -> Allure.addAttachment("Current page URL", driver.getCurrentUrl()));
            attachEvidence(failure, "screenshot",
                    () -> ScreenshotUtils.capture(driver, displayName.split(" ", 2)[0]));
        }
    }

    private static void attachEvidence(Throwable failure, String name, EvidenceAction capture) {
        try {
            capture.run();
        } catch (Exception evidenceFailure) {
            failure.addSuppressed(evidenceFailure);
            LOGGER.warn("Could not collect {}", name, evidenceFailure);
        }
    }

    @FunctionalInterface
    private interface EvidenceAction {
        void run() throws Exception;
    }
}
