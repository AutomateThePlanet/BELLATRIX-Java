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
import solutions.bellatrix.core.utilities.FileDownloader;
import solutions.bellatrix.core.utilities.PathNormalizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// src/test/resources/testFrameworkSettings.unittest.json sets downloadDemoApps to true.
public class DownloadDemoAppsPluginTests {
    private String originalUserHome;

    @BeforeEach
    public void resetDownloadedFlag() {
        DownloadDemoAppsPlugin.ARE_DEMO_APPS_DOWNLOADED.remove();
        originalUserHome = System.getProperty("user.home");
    }

    @AfterEach
    public void restoreUserHome() {
        System.setProperty("user.home", originalUserHome);
        DownloadDemoAppsPlugin.ARE_DEMO_APPS_DOWNLOADED.remove();
    }

    @Test
    public void demoAppsAreDownloadedWhenEnabled() {
        var requested = new ArrayList<String>();
        var plugin = new DownloadDemoAppsPlugin(url -> {
            requested.add(url);
            return url;
        });

        plugin.preBeforeClass(DownloadDemoAppsPluginTests.class);

        Assertions.assertEquals(DownloadDemoAppsPlugin.DEMO_APP_URLS, requested);
    }

    @Test
    public void demoAppLandsWhereDefaultAppPathPointsTo() throws IOException {
        // Existing files: FileDownloader returns their path without going to the network.
        var home = Files.createTempDirectory("bellatrix-home");
        System.setProperty("user.home", home.toString());
        for (var url : DownloadDemoAppsPlugin.DEMO_APP_URLS) {
            Files.createFile(home.resolve(url.substring(url.lastIndexOf('/') + 1)));
        }

        var paths = new ArrayList<String>();
        var plugin = new DownloadDemoAppsPlugin(url -> {
            var path = FileDownloader.downloadToUsersFolder(url);
            paths.add(path);
            return path;
        });

        plugin.preBeforeClass(DownloadDemoAppsPluginTests.class);

        // The path the sample settings use: "defaultAppPath": "${user.home}/WPFSampleApp.exe"
        var expected = Path.of(PathNormalizer.normalizePath("${user.home}/WPFSampleApp.exe")).toString();
        Assertions.assertTrue(paths.contains(expected), paths + " does not contain " + expected);
    }

    @Test
    public void failedDownloadIsLoggedAndRetriedForTheNextTestClass() {
        var attempts = new ArrayList<String>();
        var plugin = new DownloadDemoAppsPlugin(url -> {
            attempts.add(url);
            throw new IllegalStateException("network down");
        });

        Assertions.assertDoesNotThrow(() -> plugin.preBeforeClass(DownloadDemoAppsPluginTests.class));
        Assertions.assertDoesNotThrow(() -> plugin.preBeforeClass(DownloadDemoAppsPluginTests.class));

        Assertions.assertEquals(List.of(DownloadDemoAppsPlugin.DEMO_APP_URLS.get(0), DownloadDemoAppsPlugin.DEMO_APP_URLS.get(0)), attempts);
    }
}
