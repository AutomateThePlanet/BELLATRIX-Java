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

package solutions.bellatrix.desktop.validations;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.desktop.components.DesktopComponent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The contracts/* interfaces find ComponentValidator methods by reflection, so a wrong parameter list
 * compiles and only fails when a test calls the validate method. This test resolves every lookup.
 */
public class ContractValidatorLookupTests {
    private static final Path CONTRACTS = Path.of("src/main/java/solutions/bellatrix/desktop/components/contracts");
    private static final Pattern LOOKUP = Pattern.compile("ComponentValidator\\.class\\.getDeclaredMethod\\(\\s*\"(\\w+)\"\\s*,([^)]*)\\)");
    private static final Map<String, Class<?>> TYPES = Map.of(
            "DesktopComponent", DesktopComponent.class,
            "Supplier", Supplier.class,
            "BooleanSupplier", BooleanSupplier.class,
            "String", String.class,
            "Number", Number.class,
            "Object", Object.class,
            "boolean", boolean.class);

    @Test
    public void everyContractValidatorLookupResolvesToANonDeprecatedMethod() throws IOException {
        var contractFiles = Files.list(CONTRACTS).filter(p -> p.toString().endsWith(".java")).sorted().collect(Collectors.toList());
        Assertions.assertFalse(contractFiles.isEmpty(), "no contracts found under " + CONTRACTS.toAbsolutePath());

        int lookups = 0;
        var problems = new ArrayList<String>();
        for (var contractFile : contractFiles) {
            var matcher = LOOKUP.matcher(Files.readString(contractFile));
            while (matcher.find()) {
                lookups++;
                var methodName = matcher.group(1);
                var where = contractFile.getFileName() + ": " + matcher.group(0).replaceAll("\\s+", " ");
                try {
                    var parameterTypes = new ArrayList<Class<?>>();
                    for (var token : matcher.group(2).split(",")) {
                        var typeName = token.trim().replace(".class", "");
                        var type = TYPES.get(typeName);
                        if (type == null) throw new IllegalArgumentException("unknown parameter type " + typeName);
                        parameterTypes.add(type);
                    }
                    var method = ComponentValidator.class.getDeclaredMethod(methodName, parameterTypes.toArray(Class<?>[]::new));
                    if (method.isAnnotationPresent(Deprecated.class)) problems.add(where + " uses a deprecated value-based overload");
                } catch (NoSuchMethodException | IllegalArgumentException e) {
                    problems.add(where + " does not resolve: " + e);
                }
            }
        }

        Assertions.assertEquals(17, lookups, "number of ComponentValidator lookups in contracts/*");
        Assertions.assertTrue(problems.isEmpty(), String.join(System.lineSeparator(), problems));
    }
}
