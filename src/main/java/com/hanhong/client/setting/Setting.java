package com.hanhong.client.setting;

import java.util.function.Consumer;

/**
 * Base class of every module option. Values are plain Java objects so the whole
 * config can be serialised generically by {@code ConfigManager}.
 */
public abstract class Setting<T> {

    private final String name;
    private final T defaultValue;
    protected T value;
    private Consumer<T> listener;

    protected Setting(String name, T defaultValue) {
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String getName() {
        return name;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T newValue) {
        if (newValue == null || newValue.equals(this.value)) {
            return;
        }
        this.value = newValue;
        if (listener != null) {
            listener.accept(newValue);
        }
    }

    public Setting<T> onChange(Consumer<T> listener) {
        this.listener = listener;
        return this;
    }

    public void reset() {
        setValue(defaultValue);
    }

    /** Value shown on the right side of the row inside the GUI. */
    public abstract String displayValue();
}
