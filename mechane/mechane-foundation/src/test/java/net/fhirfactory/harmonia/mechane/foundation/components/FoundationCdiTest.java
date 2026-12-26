/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.components;

import static net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponentTest.*;
import static org.junit.jupiter.api.Assertions.*;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.model.configuration.SoftwareComponentConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.jboss.weld.environment.se.Weld;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Verifies a real CDI client proxy through the configuration capability only. */
@Timeout(15)
class FoundationCdiTest {
    /** Bootstrap settings distinct from the snapshots the test server supplies to its clients. */
    static final class Settings extends SoftwareComponentConfiguration {
        Settings() { super(ROLE); }
    }

    @Dependent
    static class Bootstrap implements ConfigurationServer<Settings> {
        public Settings resolve(Topic concept, Optional<Topic> name) {
            assertSame(CONCEPT, concept);
            assertTrue(name.isEmpty());
            return new Settings();
        }
    }

    @Dependent
    static class Membership extends Registry {
        static int created;
        static int destroyed;

        @Override
        public void withdraw(Topic instance) {
            super.withdraw(instance);
            destroyed++;
        }
    }

    @ApplicationScoped
    @Typed(ConfigurationServer.class)
    static class Server extends MechaneSoftwareComponent<Settings>
            implements ConfigurationServer<SoftwareComponentConfiguration> {
        private final Membership membership;
        private SoftwareComponentConfiguration published;

        @Inject
        Server(ConfigurationServer<Settings> bootstrap, Membership membership) {
            super(bootstrap, membership);
            this.membership = membership;
        }

        protected Topic specifyComponentConcept() { return CONCEPT; }
        protected Optional<Topic> specifyComponentName() { return Optional.empty(); }
        protected void applyConfiguration(Settings proposed) {}
        protected void initialiseComponent() {
            assertSame(getComponentInstance(), membership.instance);
            published = new SoftwareComponentConfiguration(getConfiguration().getComponentRole());
            Membership.created++;
        }
        protected void startComponent() {}
        protected void stopComponent() {}
        protected void shutdownComponent() {
            published = null;
            Membership.created--;
        }
        public SoftwareComponentConfiguration resolve(Topic concept, Optional<Topic> name) {
            if (getLifecycleState() != LifecycleStateEnum.INITIALISED) throw new IllegalStateException();
            return published;
        }
    }

    @Dependent
    static class Client {
        @Inject ConfigurationServer<SoftwareComponentConfiguration> server;
    }

    @Test
    void interfaceInjectionInitialisesOneContextualServerAndDestructionWithdrawsIt() {
        Membership.created = 0;
        Membership.destroyed = 0;
        try (var container = new Weld().disableDiscovery()
                .addBeanClasses(Bootstrap.class, Membership.class, Server.class, Client.class).initialize()) {
            assertTrue(container.select(Server.class).isUnsatisfied());
            var one = container.select(Client.class).get().server.resolve(CONCEPT, Optional.empty());
            var two = container.select(Client.class).get().server.resolve(CONCEPT, Optional.empty());
            assertSame(ROLE, one.getComponentRole());
            assertSame(one, two);
            assertEquals(1, Membership.created);
            assertEquals(0, Membership.destroyed);
        }
        assertEquals(0, Membership.created);
        assertEquals(1, Membership.destroyed);
    }
}
