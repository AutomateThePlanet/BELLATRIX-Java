/*
 * Copyright 2022 Automate The Planet Ltd.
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

package solutions.bellatrix.android.infrastructure;

import solutions.bellatrix.android.configuration.AndroidSettings;
import solutions.bellatrix.core.configuration.ConfigurationService;
import solutions.bellatrix.core.plugins.Plugin;
import solutions.bellatrix.core.utilities.FileDownloader;
import solutions.bellatrix.core.utilities.Log;

import java.util.List;
import java.util.function.UnaryOperator;

// Downloads the demo apps to the user's home folder (${user.home} in defaultAppPath) when downloadDemoApps is true.
public class DownloadDemoAppsPlugin extends Plugin {
    static final List<String> DEMO_APP_URLS = List.of(
            "https://github.com/AutomateThePlanet/BELLATRIX/releases/download/1.2/selendroid-test-app-0.10.0.apk",
            "https://github.com/AutomateThePlanet/BELLATRIX/releases/download/1.2/ApiDemos.apk");
    static final ThreadLocal<Boolean> ARE_DEMO_APPS_DOWNLOADED = ThreadLocal.withInitial(() -> false);

    private final UnaryOperator<String> downloader;

    public DownloadDemoAppsPlugin() {
        this(FileDownloader::downloadToUsersFolder);
    }

    DownloadDemoAppsPlugin(UnaryOperator<String> downloader) {
        this.downloader = downloader;
    }

    @Override
    public void preBeforeClass(Class type) {
        super.preBeforeClass(type);
        if (ARE_DEMO_APPS_DOWNLOADED.get())
            return;

        var shouldDownloadDemoApps = ConfigurationService.get(AndroidSettings.class).getDownloadDemoApps();
        if (!Boolean.TRUE.equals(shouldDownloadDemoApps))
            return;

        try {
            for (var url : DEMO_APP_URLS) {
                var path = downloader.apply(url);
                Log.info("Demo app available at %s", path);
            }

            ARE_DEMO_APPS_DOWNLOADED.set(true);
        } catch (Exception e) {
            // Logged rather than thrown: a failed download must not stop the other plugins; it is retried for the next test class.
            Log.error("Failed to download the demo apps to %s: %s", System.getProperty("user.home"), e);
        }
    }
}
