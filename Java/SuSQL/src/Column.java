import java.util.HashMap;
import java.util.Locale;

public class Column {

    private String name;
    private DataType type;

    private boolean required;
    private boolean unique;

    private final HashMap<String, Object> properties;

    //constructor
    public Column(String name, DataType type, boolean required, boolean unique) {
        this.name = name;
        this.type = type;
        this.required = required;
        this.unique = unique;
        properties = new HashMap<>();
    }

    //getter
    public String getName() {
        return name;
    }

    //setter
    public void setName(String name) {
        this.name = name;
    }

    public DataType getType() {
        return type;
    }

    public void setType(DataType type) {
        this.type = type;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public boolean isUnique() {
        return unique;
    }

    public void setUnique(boolean unique) {
        this.unique = unique;
    }

    public HashMap<String, Object> getProperties() {
        return new HashMap<>(properties);
    }

    public void setProperties(String key, Object value) {
        properties.put(key.toUpperCase(Locale.ROOT), value);
    }

    public Object getProperty(String key) {

        return properties.get(key.toUpperCase(Locale.ROOT));
    }

    public boolean hasProperty(String key) {
        return properties.containsKey(key.toUpperCase(Locale.ROOT));
    }

    public void removeProperty(String key) {
        properties.remove(key.toUpperCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return name + " " + type
                + (required ? " REQUIRED" : "")
                + (unique ? " UNIQUE" : "")
                + " " + properties;
    }
}
