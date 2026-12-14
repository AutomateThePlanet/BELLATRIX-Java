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

package solutions.bellatrix.web.infrastructure;

import lombok.experimental.UtilityClass;
import net.lightbody.bmp.client.ClientUtil;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import solutions.bellatrix.core.configuration.ConfigurationService;
import solutions.bellatrix.core.utilities.*;
import solutions.bellatrix.web.configuration.GridSettings;
import solutions.bellatrix.web.configuration.WebSettings;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

@UtilityClass
public class DriverService {
    // One driver manager and one set of custom options per thread, created on first use, so tests that run
    // on other threads (parallel execution) get their own instead of a null.
    private static final ThreadLocal<DriverManager> DRIVER_MANAGER = ThreadLocal.withInitial(DriverService::createDriverManager);
    private static final ThreadLocal<Map<String, String>> CUSTOM_DRIVER_OPTIONS = ThreadLocal.withInitial(HashMap::new);

    private static DriverManager createDriverManager() {
        var driverManager = new DriverManager();
        SingletonFactory.register(driverManager);
        ShutdownManager.register(driverManager::close);
        return driverManager;
    }

    public static Map<String, String> getCustomDriverOptions() {
        return CUSTOM_DRIVER_OPTIONS.get();
    }

    public static void addDriverOptions(String key, String value) {
        CUSTOM_DRIVER_OPTIONS.get().put(key, value);
    }

    static MutableCapabilities createRegularModeOptions(BrowserConfiguration configuration) {
        return createDriverManagerFor(configuration).createRegularModeOptions(null);
    }

    static MutableCapabilities createGridModeCapabilities(BrowserConfiguration configuration, GridSettings gridSettings) {
        return createDriverManagerFor(configuration).createGridModeCapabilities(gridSettings);
    }

    static MutableCapabilities createCloudGridModeCapabilities(BrowserConfiguration configuration, GridSettings gridSettings) {
        return createDriverManagerFor(configuration).createCloudGridModeCapabilities(gridSettings);
    }

    private static DriverManager createDriverManagerFor(BrowserConfiguration configuration) {
        var driverManager = new DriverManager();
        driverManager.browserConfiguration = configuration;
        return driverManager;
    }

    public static WebDriver getWrappedDriver() {
        return DRIVER_MANAGER.get().wrapppedDriver;
    }

    public static void setWrappedDriver(WebDriver driver) {
        DRIVER_MANAGER.get().wrapppedDriver = driver;
    }

    public static BrowserConfiguration getBrowserConfiguration() {
        return DRIVER_MANAGER.get().browserConfiguration;
    }

    public static WebDriver start(BrowserConfiguration configuration) {
        return DRIVER_MANAGER.get().start(configuration);
    }

    public static void close() {
        DRIVER_MANAGER.get().close();
    }

    // Reads a properties stream and closes it; null when there is no stream or it can't be read.
    static Properties readProperties(InputStream input) {
        if (input == null) {
            return null;
        }

        try (input) {
            var properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException e) {
            return null;
        }
    }

    private static class DriverManager {
        private DriverManager() {
        }

        private boolean disposed = true;
        private BrowserConfiguration browserConfiguration;
        private WebDriver wrapppedDriver;
        private boolean isBuildNameSet;
        private  String buildName;

        public WebDriver start(BrowserConfiguration configuration) {
            if (disposed) {
                browserConfiguration = configuration;
                disposed = false;
                WebDriver driver;
                var webSettings = ConfigurationService.get(WebSettings.class);
                var executionType = webSettings.getExecutionType();
                if (executionType.equals("regular")) {
                    driver = initializeDriverRegularMode();
                } else if (executionType.equals("grid") || executionType.equals("selenoid")) {
                    var gridSettings = webSettings.getGridSettings().stream().filter(g -> g.getProviderName().equals(executionType.toLowerCase())).findFirst();
                    assert gridSettings.isPresent() : String.format("The specified execution type '%s' is not declared in the configuration", executionType);
                    driver = initializeDriverGridMode(gridSettings.get());
                } else if (executionType.equals("healenium")) {
                    var gridSettings = webSettings.getGridSettings().stream().filter(g -> g.getProviderName().equals(executionType.toLowerCase())).findFirst();
                    assert gridSettings.isPresent() : String.format("The specified execution type '%s' is not declared in the configuration", executionType);
                    driver = initializeDriverGridMode(gridSettings.get());
                } else {
                    var gridSettings = webSettings.getGridSettings().stream().filter(g -> g.getProviderName().equals(executionType.toLowerCase())).findFirst();
                    assert gridSettings.isPresent() : String.format("The specified execution type '%s' is not declared in the configuration", executionType);
                    driver = initializeDriverCloudGridMode(gridSettings.get());
                }

                driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigurationService.get(WebSettings.class).getTimeoutSettings().getPageLoadTimeout()));
                driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(ConfigurationService.get(WebSettings.class).getTimeoutSettings().getScriptTimeout()));

                if(getBrowserConfiguration().getHeight() != 0 && getBrowserConfiguration().getWidth() != 0) {
                    changeWindowSize(driver);
                }
                else {
                    driver.manage().window().maximize();
                }

                Log.info(String.format("Window resized to dimensions: %s", driver.manage().window().getSize().toString()));
                wrapppedDriver = driver;

                return driver;
            } else
                return wrapppedDriver;
        }

        private WebDriver initializeDriverCloudGridMode(GridSettings gridSettings) {
            var caps = createCloudGridModeCapabilities(gridSettings);
            WebDriver driver = null;
            try {
                var url = getUrl(gridSettings.getUrl());
                driver = new RemoteWebDriver(new URI(url).toURL(), caps);
            } catch (Exception e) {
                DebugInformation.printStackTrace(e);
            }

            return driver;
        }

        private MutableCapabilities createCloudGridModeCapabilities(GridSettings gridSettings) {
            MutableCapabilities caps = new MutableCapabilities();

            switch (browserConfiguration.getBrowser()) {
                case CHROME_HEADLESS:
                case CHROME: {
                    var chromeOptions = new ChromeOptions();
                    caps.setCapability(ChromeOptions.CAPABILITY, chromeOptions);
                    break;
                }
                case FIREFOX_HEADLESS:
                case FIREFOX: {
                    var firefoxOptions = new FirefoxOptions();
                    caps.setCapability(ChromeOptions.CAPABILITY, firefoxOptions);
                    break;
                }
                case EDGE_HEADLESS:
                case EDGE: {
                    var edgeOptions = new EdgeOptions();
                    caps.setCapability(ChromeOptions.CAPABILITY, edgeOptions);
                    break;
                }
                case SAFARI: {
                    var safariOptions = new SafariOptions();
                    caps.setCapability(ChromeOptions.CAPABILITY, safariOptions);
                    break;
                }
            }

            HashMap<String, Object> options = new HashMap<String, Object>();

            // Anton: maybe this is something else for other clouds, should be tested.
            // If this is the case, we need to have branching per provider name.
            options.put("sessionName", browserConfiguration.getTestName());
            // if (gridSettings.getProviderName() == "browserstack") {
            // options.put("sessionName", getBrowserConfiguration().getTestName());
            // }

            addGridOptions(options, gridSettings);

            caps.setCapability(gridSettings.getOptionsName(), options);
            addDriverOptions(caps);
            return caps;
        }

        private WebDriver initializeDriverGridMode(GridSettings gridSettings) {
            var caps = createGridModeCapabilities(gridSettings);
            WebDriver driver = null;
            try {
                var gridUrl = gridSettings.getUrl();
                var url  = getUrl(gridUrl);

                driver = new RemoteWebDriver(new URI(url).toURL(), caps);
            } catch (MalformedURLException | URISyntaxException e) {
                DebugInformation.printStackTrace(e);
            }

            return driver;
        }

        private MutableCapabilities createGridModeCapabilities(GridSettings gridSettings) {
            var caps = new DesiredCapabilities();
            if (browserConfiguration.getPlatform() != Platform.ANY) {
                caps.setCapability("platform", browserConfiguration.getPlatform());
            }

            if (browserConfiguration.getVersion() != 0) {
                caps.setCapability("version", browserConfiguration.getVersion());
            } else {
                caps.setCapability("version", "latest");
            }

            switch (browserConfiguration.getBrowser()) {
                case CHROME_HEADLESS:
                case CHROME: {
                    var chromeOptions = new ChromeOptions();
                    addGridOptions(chromeOptions, gridSettings);
                    caps.setCapability(ChromeOptions.CAPABILITY, chromeOptions);
                    break;
                }
                case FIREFOX_HEADLESS:
                case FIREFOX: {
                    var firefoxOptions = new FirefoxOptions();
                    addGridOptions(firefoxOptions, gridSettings);
                    caps.setCapability(ChromeOptions.CAPABILITY, firefoxOptions);
                    break;
                }
                case EDGE_HEADLESS:
                case EDGE: {
                    var edgeOptions = new EdgeOptions();
                    addGridOptions(edgeOptions, gridSettings);
                    caps.setCapability(ChromeOptions.CAPABILITY, edgeOptions);
                    break;
                }
                case SAFARI: {
                    var safariOptions = new SafariOptions();
                    addGridOptions(safariOptions, gridSettings);
                    caps.setCapability(ChromeOptions.CAPABILITY, safariOptions);
                    break;
                }
                case INTERNET_EXPLORER: {
                    var ieOptions = new InternetExplorerOptions();
                    addGridOptions(ieOptions, gridSettings);
                    caps.setCapability(ChromeOptions.CAPABILITY, ieOptions);
                    break;
                }
            }

            addDriverOptions(caps);
            return caps;
        }

        private WebDriver initializeDriverRegularMode() {
            boolean shouldCaptureHttpTraffic = ConfigurationService.get(WebSettings.class).getShouldCaptureHttpTraffic();

            Proxy proxyConfig = null;
            if (shouldCaptureHttpTraffic) {
                ProxyServer.init();
                proxyConfig = ClientUtil.createSeleniumProxy(ProxyServer.get());
                ProxyServer.newHar();
            }

            var options = createRegularModeOptions(proxyConfig);
            return switch (browserConfiguration.getBrowser()) {
                case CHROME, CHROME_HEADLESS -> new ChromeDriver((ChromeOptions)options);
                case CHROME_MOBILE -> new TouchableWebDriver((ChromeOptions)options);
                case FIREFOX, FIREFOX_HEADLESS -> new FirefoxDriver((FirefoxOptions)options);
                case EDGE, EDGE_HEADLESS -> new EdgeDriver((EdgeOptions)options);
                case SAFARI -> new SafariDriver((SafariOptions)options);
                case INTERNET_EXPLORER -> new InternetExplorerDriver((InternetExplorerOptions)options);
                default -> null;
            };
        }

        // Options from the browser configuration and the ones added with app().addDriverOptions() go last,
        // so they override the framework defaults. proxyConfig is null when HTTP traffic is not captured.
        private MutableCapabilities createRegularModeOptions(Proxy proxyConfig) {
            boolean shouldCaptureHttpTraffic = proxyConfig != null;
            MutableCapabilities options = null;
            switch (browserConfiguration.getBrowser()) {
                case CHROME -> {
                    var chromeOptions = new ChromeOptions();
                    addDriverCapabilities(chromeOptions);
                    chromeOptions.addArguments("--log-level=3","--remote-allow-origins=*", "--disable-search-engine-choice-screen");
                    chromeOptions.setAcceptInsecureCerts(true);
                    chromeOptions.setCapability(CapabilityType.UNHANDLED_PROMPT_BEHAVIOUR, UnexpectedAlertBehaviour.ACCEPT);
                    System.setProperty("webdriver.chrome.silentOutput", "true");
                    if (shouldCaptureHttpTraffic) {
                        chromeOptions.setProxy(proxyConfig);
                    }

                    options = chromeOptions;
                }
                case CHROME_HEADLESS -> {
                    var chromeHeadlessOptions = new ChromeOptions();
                    chromeHeadlessOptions.setAcceptInsecureCerts(true);
                    chromeHeadlessOptions.addArguments("--log-level=3","--remote-allow-origins=*", "--disable-search-engine-choice-screen");
                    chromeHeadlessOptions.setCapability(CapabilityType.UNHANDLED_PROMPT_BEHAVIOUR, UnexpectedAlertBehaviour.ACCEPT);
                    chromeHeadlessOptions.addArguments("--headless=new");
                    System.setProperty("webdriver.chrome.silentOutput", "true");
                    if (shouldCaptureHttpTraffic) chromeHeadlessOptions.setProxy(proxyConfig);

                    options = chromeHeadlessOptions;
                }
                case CHROME_MOBILE -> {
                    var chromeHeadlessOptions = new ChromeOptions();
                    chromeHeadlessOptions.setAcceptInsecureCerts(true);
                    chromeHeadlessOptions.addArguments("--log-level=3","--remote-allow-origins=*", "--disable-search-engine-choice-screen");
                    chromeHeadlessOptions.setCapability(CapabilityType.UNHANDLED_PROMPT_BEHAVIOUR, UnexpectedAlertBehaviour.ACCEPT);

                    Map<String, Object> deviceMetrics = new HashMap<>();
                    deviceMetrics.put("width", browserConfiguration.getDeviceName().getWidth());
                    deviceMetrics.put("height", browserConfiguration.getDeviceName().getHeight());
                    deviceMetrics.put("pixelRatio", browserConfiguration.getDeviceName().getScaleFactor());

                    Map<String, Object> mobileEmulation = new HashMap<>();
                    mobileEmulation.put("deviceMetrics", deviceMetrics);
                    mobileEmulation.put("userAgent", "Mozilla/5.0 (Linux; Android 4.2.1; en-us; Nexus 5 Build/JOP40D) AppleWebKit/535.19 (KHTML, like Gecko) Chrome/18.0.1025.166 Mobile Safari/535.19");

                    chromeHeadlessOptions.setExperimentalOption("mobileEmulation", mobileEmulation);
                    System.setProperty("webdriver.chrome.silentOutput", "true");
                    if (shouldCaptureHttpTraffic) chromeHeadlessOptions.setProxy(proxyConfig);

                    options = chromeHeadlessOptions;
                }
                case FIREFOX -> {
                    var firefoxOptions = new FirefoxOptions();
                    firefoxOptions.setAcceptInsecureCerts(true);
                    if (shouldCaptureHttpTraffic) firefoxOptions.setProxy(proxyConfig);
                    options = firefoxOptions;
                }
                case FIREFOX_HEADLESS -> {
                    var firefoxHeadlessOptions = new FirefoxOptions();
                    firefoxHeadlessOptions.setAcceptInsecureCerts(true);
                    firefoxHeadlessOptions.addArguments("--headless");
                    if (shouldCaptureHttpTraffic) firefoxHeadlessOptions.setProxy(proxyConfig);
                    options = firefoxHeadlessOptions;
                }
                case EDGE -> {
                    var edgeOptions = new EdgeOptions();
                    if (shouldCaptureHttpTraffic) edgeOptions.setProxy(proxyConfig);
                    options = edgeOptions;
                }
                case EDGE_HEADLESS -> {
                    var edgeOptions = new EdgeOptions();
                    edgeOptions.addArguments("--headless");
                    edgeOptions.addArguments("--disable-gpu");
                    if (shouldCaptureHttpTraffic) edgeOptions.setProxy(proxyConfig);
                    options = edgeOptions;
                }
                case SAFARI -> {
                    System.setProperty("webdriver.safari.driver", "/usr/bin/safaridriver");
                    var safariOptions = new SafariOptions();
                    if (shouldCaptureHttpTraffic) safariOptions.setProxy(proxyConfig);
                    options = safariOptions;
                }
                case INTERNET_EXPLORER -> {
                    var internetExplorerOptions = new InternetExplorerOptions();
                    internetExplorerOptions.introduceFlakinessByIgnoringSecurityDomains().ignoreZoomSettings();
                    if (shouldCaptureHttpTraffic) internetExplorerOptions.setProxy(proxyConfig);
                    options = internetExplorerOptions;
                }
            }

            if (options != null) {
                addDriverOptions(options);
            }

            return options;
        }

        private DesiredCapabilities addDriverCapabilities(ChromeOptions chromeOptions) {
            DesiredCapabilities caps = new DesiredCapabilities();
            // INIT CHROME OPTIONS
            Map<String, Object> prefs = new HashMap<String, Object>();
            Map<String, Object> profile = new HashMap<String, Object>();
            Map<String, Object> contentSettings = new HashMap<String, Object>();

            // SET CHROME OPTIONS
            // 0 - Default, 1 - Allow, 2 - Block
            contentSettings.put("notifications", 1);
            profile.put("managed_default_content_settings", contentSettings);
            prefs.put("profile", profile);
            chromeOptions.setExperimentalOption("prefs", prefs);

            // SET CAPABILITY
            caps.setCapability(ChromeOptions.CAPABILITY, chromeOptions);
            return caps;
        }

        private <TOption extends MutableCapabilities> void addGridOptions(HashMap<String, Object> options, GridSettings gridSettings) {
            Log.info("Add WebDriver Options:");
            Log.info("");
            for (var entry : gridSettings.getArguments()) {
                for (var c : entry.entrySet()) {
                    if (c.getKey().toLowerCase().contains("build")) {
                        var buildName = getBuildName();
                        if (buildName == null) {
                            buildName = c.getValue().toString();
                        }

                        options.put(c.getKey(), buildName);
                        Log.info(c.getKey() + " = " + buildName);
                    } else {
                        if (c.getValue() instanceof String && c.getValue().toString().startsWith("{env_")) {
                            var envValue = SecretsResolver.getSecret(c.getValue().toString());
                            options.put(c.getKey(), envValue);
                            Log.info(c.getKey() + " = " + envValue);
                        } else {
                            options.put(c.getKey(), c.getValue());
                            Log.info(c.getKey() + " = " + c.getValue());
                        }
                    }
                }

                if ("lambdatest".equalsIgnoreCase(gridSettings.getProviderName())) {
                    options.put("lambdaMaskCommands", new String[]{"setValues", "setCookies", "getCookies"});

                    try {
                        var usernameSecret = gridSettings.getArguments().get(0).get("username").toString();
                        var accessKeySecret = gridSettings.getArguments().get(0).get("accessKey").toString();
                        var usernameValue = SecretsResolver.getSecret(usernameSecret);
                        var accessKeyValue = SecretsResolver.getSecret(accessKeySecret);

                        var res = given().auth().preemptive().basic(usernameValue, accessKeyValue)
                                .get("https://api.lambdatest.com/automation/api/v1/user-files");

                        options.put("lambda:userFiles", res.body().jsonPath().getList("data.key"));
                    } catch (Exception e) {
                        DebugInformation.printStackTrace(e);
                    }


                }

                Log.info("");
            }
        }

        private <TOption extends MutableCapabilities> void addGridOptions(TOption options, GridSettings gridSettings) {
            for (var entry : gridSettings.getArguments()) {
                for (var c : entry.entrySet()) {
                    if (c.getValue() instanceof String && c.getValue().toString().startsWith("{env_")) {
                        var envValue = SecretsResolver.getSecret(c.getValue().toString());
                        options.setCapability(c.getKey(), envValue);
                    } else {
                        options.setCapability(c.getKey(), c.getValue());
                    }
                }
            }

            if ("lambdatest".equalsIgnoreCase(gridSettings.getProviderName())) {
                options.setCapability("lambdaMaskCommands", new String[]{"setValues", "setCookies", "getCookies"});
            }
        }

        private <TOption extends MutableCapabilities> void addDriverOptions(TOption options) {
            for (var optionKey : browserConfiguration.driverOptions.keySet()) {
                options.setCapability(optionKey, browserConfiguration.driverOptions.get(optionKey));
            }

            for (var customOption : CUSTOM_DRIVER_OPTIONS.get().entrySet()) {
                options.setCapability(customOption.getKey(), customOption.getValue());
            }
        }

        private void changeWindowSize(WebDriver wrappedDriver) {
            try {
                if (getBrowserConfiguration().getHeight() != 0 && getBrowserConfiguration().getWidth() != 0) {
                    Log.info(String.format("Setting window size to %sx%s",getBrowserConfiguration().getWidth(), getBrowserConfiguration().getHeight()));
                    wrappedDriver.manage().window().setSize(new Dimension(getBrowserConfiguration().getWidth(), getBrowserConfiguration().getHeight()));
                }
            } catch (Exception ex) { System.out.println("Error while resizing browser window: " + ex.getMessage());}
        }

        private String getBuildName() {
            if (!isBuildNameSet) {
                buildName = System.getProperty("buildName");
            }

            if (buildName == null) {
                // No buildName system property or application.properties entry: return null, so the caller
                // falls back to the "build" value from the grid arguments.
                var p = readProperties(ConfigurationService.class.getResourceAsStream("/application.properties"));
                if (p == null) {
                    return null;
                }

                if (!isBuildNameSet) {
                    buildName = p.getProperty("buildName");
                }

                if ("{randomNumber}".equals(buildName) && !isBuildNameSet) {
                    buildName = TimestampBuilder.buildUniqueTextByPrefix("LE_");
                    isBuildNameSet = true;
                }
            }

            return buildName;
        }

        private String getUrl(String url) {
            String result = url;
            if (url.startsWith("{env_")) {
                result = SecretsResolver.getSecret(url);
            } else if (url.contains("{env_")) {
                String pattern = "\\{env_.*?\\}";
                Pattern compiledPattern = Pattern.compile(pattern);
                Matcher matcher = compiledPattern.matcher(url);
                List<String> allMatches = new ArrayList<String>();

                while (matcher.find()) {
                    allMatches.add(matcher.group());
                }

                for (String match : allMatches) {
                    result = result.replace(match, SecretsResolver.getSecret(match));
                }
            }

            return result;
        }

        public void close() {
            if (disposed) {
                return;
            }

            if (wrapppedDriver != null) {
                DebugInformation.debugInfo("SHUTTING DOWN WRAPPED_DRIVER");
                wrapppedDriver.quit();
            }

            boolean shouldCaptureHttpTraffic = ConfigurationService.get(WebSettings.class).getShouldCaptureHttpTraffic();
            if (shouldCaptureHttpTraffic) {
                ProxyServer.close();
            }

            disposed = true;
        }
    }
}