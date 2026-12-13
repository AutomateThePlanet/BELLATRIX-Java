/*
 * Copyright 2022 Automate The Planet Ltd.
 * Author: Teodor Nikolov
 * Licensed under the Apache License, Version 2.0 (the "License");
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package solutions.bellatrix.android.validations;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.NotFoundException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.FluentWait;
import solutions.bellatrix.android.components.AndroidComponent;
import solutions.bellatrix.android.components.ComponentActionEventArgs;
import solutions.bellatrix.android.configuration.AndroidSettings;
import solutions.bellatrix.android.infrastructure.DriverService;
import solutions.bellatrix.core.configuration.ConfigurationService;
import solutions.bellatrix.core.utilities.Log;

import java.time.Duration;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Validates component attributes by waiting until a condition is met. The Supplier/BooleanSupplier
 * overloads read the attribute again on every poll, so a validation sees the component change while it
 * waits. The overloads that take a value read it once and are kept only for compatibility.
 */
public class ComponentValidator {
    private final AndroidSettings androidSettings = ConfigurationService.get(AndroidSettings.class);

    public void defaultValidateAttributeIsNull(AndroidComponent component, Supplier<Object> supplier, String attributeName) {
        waitUntil(() -> supplier.get() == null, actual -> String.format("The %s's %s should be null but was '%s'.", component.getComponentName(), attributeName, actual), component, attributeName, "null", supplier, "be");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, null, String.format("validating %s's %s is null", component.getComponentName(), attributeName)));
    }

    public void defaultValidateAttributeNotNull(AndroidComponent component, Supplier<Object> supplier, String attributeName) {
        waitUntil(() -> supplier.get() != null, actual -> String.format("The %s's %s shouldn't be null but was.", component.getComponentName(), attributeName), component, attributeName, "not null", () -> "null", "not be");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, null, String.format("validating %s's %s is set", component.getComponentName(), attributeName)));
    }

    public void defaultValidateAttributeIsSet(AndroidComponent component, Supplier<String> supplier, String attributeName) {
        waitUntil(() -> !StringUtils.isEmpty(supplier.get()), actual -> String.format("The %s's %s shouldn't be empty but was.", component.getComponentName(), attributeName), component, attributeName, "set", () -> "not set", "be");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, null, String.format("validating %s's %s is set", component.getComponentName(), attributeName)));
    }

    public void defaultValidateAttributeNotSet(AndroidComponent component, Supplier<String> supplier, String attributeName) {
        waitUntil(() -> StringUtils.isEmpty(supplier.get()), actual -> String.format("The %s's %s should be null but was '%s'.", component.getComponentName(), attributeName, actual), component, attributeName, "not set", supplier, "be");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, null, String.format("validating %s's %s is null", component.getComponentName(), attributeName)));
    }

    public void defaultValidateAttributeIs(AndroidComponent component, Supplier<String> supplier, String value, String attributeName) {
        waitUntil(() -> supplier.get().strip().equals(value), actual -> String.format("The %s's %s should be '%s' but was '%s'.", component.getComponentName(), attributeName, value, actual), component, attributeName, value, supplier, "be");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, value, String.format("validating %s's %s is '%s'", component.getComponentName(), attributeName, value)));
    }

    public void defaultValidateAttributeIs(AndroidComponent component, Supplier<Number> supplier, Number value, String attributeName) {
        waitUntil(() -> supplier.get().equals(value), actual -> String.format("The %s's %s should be '%s' but was '%s'.", component.getComponentName(), attributeName, value, actual), component, attributeName, value.toString(), supplier, "be");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, value.toString(), String.format("validating %s's %s is '%s'", component.getComponentName(), attributeName, value)));
    }

    public void defaultValidateAttributeContains(AndroidComponent component, Supplier<String> supplier, String value, String attributeName) {
        waitUntil(() -> supplier.get().strip().contains(value), actual -> String.format("The %s's %s should contain '%s' but was '%s'.", component.getComponentName(), attributeName, value, actual), component, attributeName, value, supplier, "contain");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, value, String.format("validating %s's %s contains '%s'", component.getComponentName(), attributeName, value)));
    }

    public void defaultValidateAttributeNotContains(AndroidComponent component, Supplier<String> supplier, String value, String attributeName) {
        waitUntil(() -> !supplier.get().strip().contains(value), actual -> String.format("The %s's %s shouldn't contain '%s' but was '%s'.", component.getComponentName(), attributeName, value, actual), component, attributeName, value, supplier, "not contain");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, value, String.format("validating %s's %s doesn't contain '%s'", component.getComponentName(), attributeName, value)));
    }

    public void defaultValidateAttributeTrue(AndroidComponent component, BooleanSupplier supplier, String attributeName) {
        waitUntil(supplier, actual -> String.format("The %s should be '%s' but wasn't.", component.getComponentName(), attributeName), component, attributeName, "true", () -> "false", "be");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, null, String.format("validating %s is %s", component.getComponentName(), attributeName)));
    }

    public void defaultValidateAttributeFalse(AndroidComponent component, BooleanSupplier supplier, String attributeName) {
        waitUntil(() -> !supplier.getAsBoolean(), actual -> String.format("The %s should be '%s' but was.", component.getComponentName(), attributeName), component, attributeName, "false", () -> "true", "be");
        AndroidComponent.VALIDATED_ATTRIBUTE.broadcast(new ComponentActionEventArgs(component, null, String.format("validating %s is not %s", component.getComponentName(), attributeName)));
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link Supplier} overload. */
    @Deprecated
    public void defaultValidateAttributeIsNull(AndroidComponent component, Object property, String attributeName) {
        defaultValidateAttributeIsNull(component, (Supplier<Object>)() -> property, attributeName);
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link Supplier} overload. */
    @Deprecated
    public void defaultValidateAttributeNotNull(AndroidComponent component, Object property, String attributeName) {
        defaultValidateAttributeNotNull(component, (Supplier<Object>)() -> property, attributeName);
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link Supplier} overload. */
    @Deprecated
    public void defaultValidateAttributeIsSet(AndroidComponent component, String property, String attributeName) {
        defaultValidateAttributeIsSet(component, (Supplier<String>)() -> property, attributeName);
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link Supplier} overload. */
    @Deprecated
    public void defaultValidateAttributeNotSet(AndroidComponent component, String property, String attributeName) {
        defaultValidateAttributeNotSet(component, (Supplier<String>)() -> property, attributeName);
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link Supplier} overload. */
    @Deprecated
    public void defaultValidateAttributeIs(AndroidComponent component, String property, String value, String attributeName) {
        defaultValidateAttributeIs(component, (Supplier<String>)() -> property, value, attributeName);
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link Supplier} overload. */
    @Deprecated
    public void defaultValidateAttributeIs(AndroidComponent component, Number property, Number value, String attributeName) {
        defaultValidateAttributeIs(component, (Supplier<Number>)() -> property, value, attributeName);
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link Supplier} overload. */
    @Deprecated
    public void defaultValidateAttributeContains(AndroidComponent component, String property, String value, String attributeName) {
        defaultValidateAttributeContains(component, (Supplier<String>)() -> property, value, attributeName);
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link Supplier} overload. */
    @Deprecated
    public void defaultValidateAttributeNotContains(AndroidComponent component, String property, String value, String attributeName) {
        defaultValidateAttributeNotContains(component, (Supplier<String>)() -> property, value, attributeName);
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link BooleanSupplier} overload. */
    @Deprecated
    public void defaultValidateAttributeTrue(AndroidComponent component, boolean property, String attributeName) {
        defaultValidateAttributeTrue(component, (BooleanSupplier)() -> property, attributeName);
    }

    /** @deprecated Reads the value once, so the wait never sees it change. Use the {@link BooleanSupplier} overload. */
    @Deprecated
    public void defaultValidateAttributeFalse(AndroidComponent component, boolean property, String attributeName) {
        defaultValidateAttributeFalse(component, (BooleanSupplier)() -> property, attributeName);
    }

    private void waitUntil(BooleanSupplier condition, Function<String, String> exceptionMessage, AndroidComponent component, String attributeName, String value, Supplier<?> actual, String prefix) {
        var timeoutSettings = androidSettings.getTimeoutSettings();
        var wait = new FluentWait<>(component)
                .withTimeout(Duration.ofSeconds(timeoutSettings.getValidationsTimeout()))
                .pollingEvery(Duration.ofSeconds(timeoutSettings.getSleepInterval()))
                .ignoring(NotFoundException.class);
        try {
            wait.until(c -> condition.getAsBoolean());
        } catch (TimeoutException ex) {
            var actualValue = readActualValue(actual);
            Log.error("%n%nThe %s of \u001B[1m%s \u001B[2m(%s)\u001B[0m%n" +
                            "  Should %s: \"\u001B[1m%s\u001B[0m\"%n" +
                            "  %" + prefix.length() + "sBut was: \"\u001B[1m%s\u001B[0m\"%n" +
                            "Test failed on activity: \u001B[1m%s\u001B[0m%n%n",
                    attributeName, component.getComponentClass().getSimpleName(), component.getFindStrategy(),
                    prefix, value, "", actualValue.replaceAll("\n", "\n" + String.format("%" + (prefix.length() + 12) + "s", " ")),
                    DriverService.getWrappedAndroidDriver().currentActivity());
            var validationExceptionMessage = String.format("%s The test failed on activity: %s", exceptionMessage.apply(actualValue), component.getAppService().getCurrentActivity());
            throw new AssertionError(validationExceptionMessage, new TimeoutException(validationExceptionMessage, ex));
        }
    }

    private static String readActualValue(Supplier<?> actual) {
        try {
            return String.valueOf(actual.get());
        } catch (RuntimeException ex) {
            return String.format("<could not be read: %s>", ex.getMessage());
        }
    }
}
