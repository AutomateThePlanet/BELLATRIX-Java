/*
 * Copyright 2026 Automate The Planet Ltd.
 * Author: Anton Angelov
 * Licensed under the Apache License, Version 2.0 (the "License");
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package solutions.bellatrix.desktop.infrastructure;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import plugins.screenshots.ScreenshotPlugin;
import solutions.bellatrix.core.plugins.Plugin;
import solutions.bellatrix.core.plugins.PluginExecutionEngine;
import solutions.bellatrix.core.utilities.SingletonFactory;

import java.util.ArrayList;
import java.util.List;

public class PluginRegistrationOrderTests {
    private final List<String> calls = new ArrayList<>();

    @BeforeEach
    @AfterEach
    public void removeRegisteredPlugins() {
        for (var key : List.of(DownloadDemoAppsPlugin.class, AppLifecyclePlugin.class, ScreenshotPlugin.class, DesktopVideoPlugin.class)) {
            if (SingletonFactory.containsKey(key)) {
                PluginExecutionEngine.removePlugin((Plugin)SingletonFactory.getInstance(key));
            }
        }

        SingletonFactory.clear();
    }

    @Test
    public void junitBaseClassDownloadsTheDemoAppsBeforeStartingTheApp() {
        registerRecordingPlugins();

        new JUnitProbe().runConfigure();
        PluginExecutionEngine.preBeforeClass(PluginRegistrationOrderTests.class);

        Assertions.assertEquals(List.of("download demo apps", "start app"), calls);
    }

    @Test
    public void testNGBaseClassDownloadsTheDemoAppsBeforeStartingTheApp() {
        registerRecordingPlugins();

        new TestNGProbe().runConfigure();
        PluginExecutionEngine.preBeforeClass(PluginRegistrationOrderTests.class);

        Assertions.assertEquals(List.of("download demo apps", "start app"), calls);
    }

    // The base classes get their plugins from SingletonFactory, so these recording plugins stand in for the real ones.
    // A plugin adds itself to the engine when it is created; removing them leaves the order to configure().
    private void registerRecordingPlugins() {
        var download = new DownloadDemoAppsPlugin() {
            @Override
            public void preBeforeClass(Class type) {
                calls.add("download demo apps");
            }
        };
        var appLifecycle = new AppLifecyclePlugin() {
            @Override
            public void preBeforeClass(Class type) {
                calls.add("start app");
            }
        };

        PluginExecutionEngine.removePlugin(download);
        PluginExecutionEngine.removePlugin(appLifecycle);
        SingletonFactory.register(DownloadDemoAppsPlugin.class, download);
        SingletonFactory.register(AppLifecyclePlugin.class, appLifecycle);
    }

    static class JUnitProbe extends solutions.bellatrix.desktop.infrastructure.junit.DesktopTest {
        void runConfigure() {
            configure();
        }
    }

    static class TestNGProbe extends solutions.bellatrix.desktop.infrastructure.testng.DesktopTest {
        void runConfigure() {
            configure();
        }
    }
}
