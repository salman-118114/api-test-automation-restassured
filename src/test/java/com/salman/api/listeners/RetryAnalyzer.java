package com.salman.api.listeners;

import com.salman.api.config.ConfigManager;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Retries a failed test (default once) to absorb transient network blips on a shared public API. */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LoggerFactory.getLogger(RetryAnalyzer.class);
    private final AtomicInteger attempts = new AtomicInteger();

    @Override
    public boolean retry(ITestResult result) {
        int max = ConfigManager.getInt("max.retry.count");
        if (attempts.incrementAndGet() <= max) {
            LOG.warn("Retrying {} (attempt {}/{})", result.getName(), attempts.get(), max);
            return true;
        }
        return false;
    }
}
