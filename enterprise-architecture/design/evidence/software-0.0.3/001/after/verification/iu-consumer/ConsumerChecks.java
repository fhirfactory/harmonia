/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/** Run only the lab representation tests against the current reactor's Calliope classes. */
public class ConsumerChecks {
    public static void main(String[] args) {
        var request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass("net.fhirfactory.harmonia.experiment.iu.RepresentationTest")).build();
        var listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        var result = listener.getSummary();
        result.printTo(new java.io.PrintWriter(System.out, true));
        if (result.getTestsSucceededCount() == 0 || result.getTestsSucceededCount() != result.getTestsFoundCount()
                || result.getTotalFailureCount() != 0) {
            throw new AssertionError("Representation test execution incomplete");
        }
    }
}
